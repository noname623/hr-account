package com.company.hraccount.service.export;

import com.company.hraccount.entity.absence.Vacation;
import com.company.hraccount.entity.employee.Employee;
import com.company.hraccount.exception.CustomValidationException;
import com.company.hraccount.repository.VacationRepository;
import com.company.hraccount.security.FullAccessRole;
import com.company.hraccount.security.resourse.EmployeeResourceRole;
import com.company.hraccount.security.resourse.HrAdminResourceRole;
import com.company.hraccount.security.resourse.ManagerResourceRole;
import io.jmix.core.FetchPlan;
import io.jmix.core.FetchPlans;
import io.jmix.core.Messages;
import io.jmix.core.security.CurrentAuthentication;
import org.apache.poi.xwpf.usermodel.IBody;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class VacationDocumentExportService {
    public static final String DOCX_MEDIA_TYPE =
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    private static final String ORDER_FILE = "vacation_order.docx";
    private static final String ACKNOWLEDGMENT_FILE = "vacation_order_acknowledgment.docx";

    private static final Locale RUSSIAN = Locale.forLanguageTag("ru");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy", RUSSIAN);
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{([A-Za-z][A-Za-z0-9]*)}}");

    private final VacationRepository vacationRepository;
    private final CurrentAuthentication currentAuthentication;
    private final Messages messages;
    private final FetchPlan fetchPlan;

    public VacationDocumentExportService(VacationRepository vacationRepository, CurrentAuthentication currentAuthentication,
                                         Messages messages, FetchPlans fetchPlans) {
        this.vacationRepository = vacationRepository;
        this.currentAuthentication = currentAuthentication;
        this.messages = messages;
        this.fetchPlan = fetchPlans.builder(Vacation.class)
                .addFetchPlan(FetchPlan.LOCAL)
                .add("employee", employee -> employee.addAll("username", "lastName", "firstName")
                        .add("position", position -> position.add("name")
                                .add("department", department -> department.add("name")
                                        .add("organization", organization -> organization.add("name"))
                                        .add("manager", manager -> manager.addAll("lastName", "firstName", "username")))))
                .build();
    }

    public byte[] exportOrder(UUID vacationId) {
        return export(ORDER_FILE, vacationId);
    }

    public byte[] exportAcknowledgment(UUID vacationId) {
        return export(ACKNOWLEDGMENT_FILE, vacationId);
    }

    private byte[] export(String filename, UUID vacationId) {
        Vacation vacation = findAccessibleVacation(vacationId);
        if (vacation.getRejected()) {
            throw new CustomValidationException(HttpStatus.CONFLICT, "Отпуск отклонён");
        }
        if (vacation.getOrderNumber() == null || vacation.getOrderDate() == null) {
            throw new CustomValidationException(HttpStatus.CONFLICT, "Отдел кадров ещё не указал номер и дату приказа");
        }
        Employee employee = vacation.getEmployee();
        var position = employee.getPosition();
        var department = position.getDepartment();

        Map<String, String> fields = new HashMap<>();
        fields.put("organizationName", department.getOrganization().getName());
        fields.put("employeeFullName", fullName(employee));
        fields.put("positionName", position.getName());
        fields.put("departmentName", department.getName());
        fields.put("vacationType", vacation.getType() == null ? "" : messages.getMessage(vacation.getType(), RUSSIAN));
        fields.put("vacationStartDate", DATE.format(vacation.getStartDate()));
        fields.put("vacationEndDate", DATE.format(vacation.getEndDate()));
        fields.put("orderNumber", vacation.getOrderNumber());
        fields.put("orderDate", DATE.format(vacation.getOrderDate()));
        fields.put("hrSignerFullName", "");
        fields.put("hrSignedAt", "");
        fields.put("managerSignerFullName", department.getManager() == null ? "" : fullName(department.getManager()));
        fields.put("managerSignedAt", "");
        fields.put("employeeSignedAt", "");
        return render(filename, fields);
    }

    private Vacation findAccessibleVacation(UUID vacationId) {
        if (!currentAuthentication.isSet()) {
            throw new CustomValidationException(HttpStatus.UNAUTHORIZED, "Требуется вход в систему");
        }
        var authentication = currentAuthentication.getAuthentication();
        var authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
        boolean hr = authorities.contains("ROLE_" + HrAdminResourceRole.CODE)
                || authorities.contains("ROLE_" + FullAccessRole.CODE);
        boolean manager = authorities.contains("ROLE_" + ManagerResourceRole.CODE);
        if (!hr && !manager && !authorities.contains("ROLE_" + EmployeeResourceRole.CODE)) {
            throw new CustomValidationException(HttpStatus.FORBIDDEN, "Нет доступа к документам об отпуске");
        }

        return vacationRepository.findDocumentSourceById(vacationId, authentication.getName(), hr, manager, fetchPlan)
                .orElseThrow(() -> new CustomValidationException(HttpStatus.NOT_FOUND, "Отпуск не найден"));
    }

    private String fullName(Employee employee) {
        String name = (Objects.toString(employee.getLastName(), "") + " "
                + Objects.toString(employee.getFirstName(), "")).strip();
        return name.isEmpty() ? employee.getUsername() : name;
    }

    private byte[] render(String filename, Map<String, String> fields) {
        var template = new ClassPathResource("templates/" + filename);
        try (var input = template.getInputStream();
             var document = new XWPFDocument(input);
             var output = new ByteArrayOutputStream()) {
            fillBody(document, fields);
            document.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new UncheckedIOException("Не удалось сформировать документ " + filename, exception);
        }
    }

    private void fillBody(IBody body, Map<String, String> fields) {
        for (var paragraph : body.getParagraphs()) {
            for (var run : paragraph.getRuns()) {
                String text = run.getText(0);
                if (text == null) {
                    continue;
                }
                var placeholders = PLACEHOLDER.matcher(text);
                if (placeholders.find()) {
                    run.setText(placeholders.replaceAll(match -> {
                        String field = match.group(1);
                        if (!fields.containsKey(field)) {
                            throw new IllegalStateException("Неизвестное поле шаблона " + field);
                        }
                        return Matcher.quoteReplacement(fields.get(field));
                    }), 0);
                }
            }
        }
        for (var table : body.getTables()) {
            for (var row : table.getRows()) {
                for (var cell : row.getTableCells()) {
                    fillBody(cell, fields);
                }
            }
        }
    }
}
