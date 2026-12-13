package com.company.hraccount.service.notification;

import com.company.hraccount.entity.absence.Vacation;
import com.company.hraccount.entity.employee.Employee;
import com.company.hraccount.entity.notification.NotificationMessage;
import com.company.hraccount.exception.CustomValidationException;
import com.company.hraccount.repository.EmployeeRepository;
import com.company.hraccount.repository.NotificationMessageRepository;
import com.company.hraccount.repository.VacationRepository;
import com.company.hraccount.security.resourse.HrAdminResourceRole;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.jmix.core.FetchPlan;
import io.jmix.core.FetchPlans;
import io.jmix.core.security.CurrentAuthentication;
import io.jmix.email.EmailInfoBuilder;
import io.jmix.email.Emailer;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final int EMPLOYEE_NOTICE_DAYS = 7;
    private static final int HR_NOTICE_DAYS = 14;

    private final NotificationMessageRepository notifications;
    private final VacationRepository vacations;
    private final EmployeeRepository employees;
    private final Emailer emailer;
    private final CurrentAuthentication authentication;
    private final FetchPlan vacationReminderPlan;
    private final TransactionTemplate transactions;

    public NotificationService(NotificationMessageRepository notifications, VacationRepository vacations,
                               EmployeeRepository employees, Emailer emailer, CurrentAuthentication authentication,
                               FetchPlans fetchPlans, TransactionTemplate transactions) {
        this.notifications = notifications;
        this.vacations = vacations;
        this.employees = employees;
        this.emailer = emailer;
        this.authentication = authentication;
        this.transactions = transactions;
        this.vacationReminderPlan = fetchPlans.builder(Vacation.class)
                .addFetchPlan(FetchPlan.LOCAL)
                .add("employee", employee -> employee.addFetchPlan(FetchPlan.LOCAL)
                        .add("position", position -> position.add("department", department ->
                                department.add("organization", organization -> organization.add("name")))))
                .build();
    }

    public void remindAboutVacations(LocalDate today) {
        for (Vacation vacation : vacations.findByStartDateBetween(
                today.plusDays(1), today.plusDays(HR_NOTICE_DAYS), vacationReminderPlan)) {
            var employee = vacation.getEmployee();
            var start = vacation.getStartDate();
            if (!Boolean.TRUE.equals(employee.getActive())) {
                continue;
            }

            var organization = employee.getPosition().getDepartment().getOrganization();
            if (organization != null) {
                for (Employee hr : employees.findActiveByOrganizationAndResourceRole(
                        organization.getId(), HrAdminResourceRole.CODE)) {
                    notifyRecipient(hr, vacation.getId(), "HR_VACATION_REMINDER", start,
                            "Отпуск сотрудника по графику",
                            "%s: отпуск с %s. Подготовьте приказ.".formatted(fullName(employee), DATE.format(start)));
                }
            }

            if (!start.isAfter(today.plusDays(EMPLOYEE_NOTICE_DAYS))) {
                notifyRecipient(employee, vacation.getId(), "EMPLOYEE_VACATION_REMINDER", start,
                        "Напоминание о начале отпуска",
                        "Ваш отпуск начнётся %s и закончится %s.".formatted(
                                DATE.format(start), DATE.format(vacation.getEndDate())));
            }
        }
    }

    public void absenceRecorded(UUID absenceId, Employee employee, LocalDate start, boolean sickLeave) {
        periodRecorded(absenceId, employee, start, sickLeave ? "Больничный" : "Отсутствие");
    }

    public void periodRecorded(UUID id, Employee employee, LocalDate start, String kind) {
        String body = "%s: %s с %s.".formatted(fullName(employee), kind, DATE.format(start));
        String title = kind + ": запись оформлена";
        notifyRecipient(employee, id, "PERIOD_RECORDED", start, title, body);
        notifyManager(employee, id, "PERIOD_RECORDED", start, title, body);
    }

    public enum RequestEvent { MANAGER_REVIEW, HR_REVIEW, MANAGER_SUBMITTED, APPROVED, REJECTED }

    public void requestEvent(UUID id, UUID employeeId, UUID managerId, UUID organizationId,
                             LocalDate start, String kind, RequestEvent event) {
        var employee = internalEmployee(employeeId);
        String title = kind.equals("absence") ? "Заявка на отсутствие" : "Заявка на больничный";
        String status = switch (event) {
            case MANAGER_REVIEW -> "Требуется согласование руководителя";
            case HR_REVIEW -> "Требуется согласование отдела кадров";
            case MANAGER_SUBMITTED -> "Руководитель передал заявку в отдел кадров";
            case APPROVED -> "Отдел кадров согласовал заявку";
            case REJECTED -> "Заявка отклонена";
        };
        String body = "%s. Сотрудник: %s. Начало: %s.".formatted(status, fullName(employee), DATE.format(start));
        List<Employee> recipients = switch (event) {
            case MANAGER_REVIEW -> List.of(internalEmployee(managerId));
            case HR_REVIEW -> employees.findActiveByOrganizationAndResourceRole(organizationId, HrAdminResourceRole.CODE);
            default -> List.of(employee);
        };
        if (recipients.isEmpty()) throw new CustomValidationException(HttpStatus.CONFLICT,
                "В организации не назначен получатель из отдела кадров");
        for (var recipient : recipients) notifyRecipient(recipient, id, event.name(), start, title, body);
    }

    private Employee internalEmployee(UUID id) {
        return employees.getDataManager().unconstrained().load(Employee.class).id(id).fetchPlan(FetchPlan.LOCAL).one();
    }
    public void vacationOrderSignedByHr(Vacation vacation) {
        Employee employee = vacation.getEmployee();
        notifyManager(employee, vacation.getId(), "VACATION_ORDER_HR_SIGNED", vacation.getStartDate(),
                "Отдел кадров подписал приказ об отпуске",
                "Приказ об отпуске сотрудника %s с %s подписан отделом кадров и передан вам."
                        .formatted(fullName(employee), DATE.format(vacation.getStartDate())));
    }

    @Transactional(readOnly = true)
    public List<InboxMessage> listInbox() {
        return notifications.findByRecipient_UsernameOrderByCreatedAtDesc(
                        currentUsername(), PageRequest.of(0, 100))
                .stream().map(message -> new InboxMessage(message.getId(), message.getSubject(),
                        message.getBody(), message.getCreatedAt(), message.getReadAt())).toList();
    }

    public void markRead(UUID id) {
        var message = notifications.findByIdAndRecipient_Username(id, currentUsername())
                .flatMap(item -> notifications.findByIdForUpdate(item.getId()))
                .orElseThrow(() -> new CustomValidationException(HttpStatus.NOT_FOUND, "Уведомление не найдено"));
        if (message.getReadAt() == null) {
            message.setReadAt(OffsetDateTime.now());
            notifications.save(message);
        }
    }

    private String currentUsername() {
        if (!authentication.isSet()) {
            throw new CustomValidationException(HttpStatus.UNAUTHORIZED, "Требуется вход в систему");
        }
        return authentication.getUser().getUsername();
    }

    private void notifyManager(Employee employee, UUID sourceId, String type, LocalDate date, String subject, String body) {
        employees.findActiveDepartmentManagerByEmployeeId(employee.getId())
                .ifPresent(manager -> notifyRecipient(manager, sourceId, type, date, subject, body));
    }

    private void notifyRecipient(Employee recipient, UUID sourceId, String type, LocalDate date, String subject, String body) {
        if (notifications.existsByRecipient_IdAndSourceIdAndEventTypeAndEventDate(recipient.getId(), sourceId, type, date)) {
            return;
        }

        NotificationMessage message = notifications.create();
        message.setRecipient(recipient);
        message.setSourceId(sourceId);
        message.setEventType(type);
        message.setEventDate(date);
        message.setSubject(subject);
        message.setBody(body);
        message.setCreatedAt(OffsetDateTime.now());
        if (!isMailAddress(recipient.getEmail())) throw new CustomValidationException(HttpStatus.CONFLICT,
                "Укажите электронную почту получателя: " + fullName(recipient));
        message.setEmailAddress(recipient.getEmail().strip());
        notifications.save(message);
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void queuePendingEmails() {
        // Jmix stores each queued email in its own transaction. Only enqueue committed notifications.
        for (NotificationMessage message : notifications
                .findByEmailAddressIsNotNullAndEmailMessageIdIsNullOrderByCreatedAtAsc(PageRequest.of(0, 100))) {
            try {
                transactions.executeWithoutResult(status -> notifications.findByIdForUpdate(message.getId())
                        .filter(locked -> locked.getEmailMessageId() == null)
                        .ifPresent(locked -> {
                            var email = EmailInfoBuilder.create(locked.getEmailAddress(), locked.getSubject(), locked.getBody())
                                    .setBodyContentType("text/plain; charset=UTF-8").build();
                            locked.setEmailMessageId(emailer.sendEmailAsync(email).getId());
                            notifications.save(locked);
                        }));
            } catch (RuntimeException exception) {
                log.warn("Unable to enqueue email for HR notification {}", message.getId(), exception);
            }
        }
    }

    private boolean isMailAddress(String address) {
        if (address == null || address.isBlank()) {
            return false;
        }
        try {
            var mailbox = new InternetAddress(address.strip(), true);
            mailbox.validate();
            return mailbox.getPersonal() == null && !mailbox.isGroup()
                    && mailbox.getAddress().equals(address.strip());
        } catch (AddressException exception) {
            return false;
        }
    }

    private String fullName(Employee employee) {
        String name = (Objects.toString(employee.getLastName(), "") + " "
                + Objects.toString(employee.getFirstName(), "")).strip();
        return name.isBlank() ? employee.getUsername() : name;
    }

    public record InboxMessage(UUID id, String title, String body,
                               @JsonProperty("created_at") OffsetDateTime createdAt,
                               @JsonProperty("read_at") OffsetDateTime readAt) {}
}
