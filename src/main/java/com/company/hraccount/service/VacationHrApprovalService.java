package com.company.hraccount.service;

import com.company.hraccount.entity.absence.Vacation;
import com.company.hraccount.exception.CustomValidationException;
import com.company.hraccount.repository.VacationRepository;
import com.company.hraccount.security.FullAccessRole;
import com.company.hraccount.security.resourse.HrAdminResourceRole;
import com.company.hraccount.service.notification.NotificationService;
import io.jmix.core.security.CurrentAuthentication;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@Transactional
public class VacationHrApprovalService {
    private final VacationRepository vacations;
    private final CurrentAuthentication authentication;
    private final NotificationService notifications;

    public VacationHrApprovalService(VacationRepository vacations, CurrentAuthentication authentication,
                                     NotificationService notifications) {
        this.vacations = vacations;
        this.authentication = authentication;
        this.notifications = notifications;
    }

    public void saveOrderDetails(UUID vacationId, String orderNumber, LocalDate orderDate) {
        requireHr();
        if (orderNumber == null || orderNumber.isBlank() || orderDate == null) {
            throw new CustomValidationException("Укажите номер и дату приказа");
        }
        String number = orderNumber.strip();
        if (number.length() > Vacation.ORDER_NUMBER_MAX_LENGTH) {
            throw new CustomValidationException("Номер приказа должен содержать не более "
                    + Vacation.ORDER_NUMBER_MAX_LENGTH + " символов");
        }
        Vacation vacation = findVacation(vacationId);
        vacation.setOrderNumber(number);
        vacation.setOrderDate(orderDate);
        vacations.saveHrApproval(vacation);
    }

    public void signOrder(UUID vacationId) {
        var user = requireHr();
        Vacation vacation = findVacation(vacationId);
        if (vacation.getRejected()) {
            throw new CustomValidationException(HttpStatus.CONFLICT, "Отпуск отклонён");
        }
        if (vacation.getHrSignedAt() != null) {
            return;
        }
        vacation.setHrSignedAt(OffsetDateTime.now());
        vacation.setHrSignedBy(user.getUsername());
        vacations.saveHrApproval(vacation);
        notifications.vacationOrderSignedByHr(vacation);
    }

    private Vacation findVacation(UUID vacationId) {
        return vacations.findForHrApprovalById(vacationId)
                .orElseThrow(() -> new CustomValidationException(HttpStatus.NOT_FOUND, "Отпуск не найден"));
    }

    private UserDetails requireHr() {
        if (!authentication.isSet()) {
            throw new CustomValidationException(HttpStatus.UNAUTHORIZED, "Требуется вход в систему");
        }
        var user = authentication.getUser();
        boolean authorized = user.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + HrAdminResourceRole.CODE)
                        || authority.getAuthority().equals("ROLE_" + FullAccessRole.CODE));
        if (!authorized) {
            throw new CustomValidationException(HttpStatus.FORBIDDEN, "Реквизиты и подпись приказа доступны отделу кадров");
        }
        return user;
    }
}
