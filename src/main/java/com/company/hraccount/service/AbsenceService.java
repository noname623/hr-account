package com.company.hraccount.service;

import com.company.hraccount.entity.absence.Absence;
import com.company.hraccount.repository.AbsenceRepository;
import com.company.hraccount.repository.EmployeeRepository;
import com.company.hraccount.security.PeriodWriteAccess;
import com.company.hraccount.service.notification.NotificationService;
import com.company.hraccount.service.validation.ValidationDateService;
import io.jmix.core.validation.CustomValidationException;
import io.jmix.rest.annotation.RestHttpMethod;
import io.jmix.rest.annotation.RestMethod;
import io.jmix.rest.annotation.RestParam;
import io.jmix.rest.annotation.RestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@RestService("absenceService")
@Transactional
public class AbsenceService {
    @Autowired
    private AbsenceRepository absenceRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private PeriodWriteAccess writeAccess;
    @Autowired
    private PeriodRejectionService rejectionService;
    @Autowired
    private ValidationDateService validationDateService;
    @Autowired
    private NotificationService notificationService;

    @RestMethod(httpMethods = RestHttpMethod.POST)
    public Absence create(
            @RestParam("employeeId") UUID employeeId,
            @RestParam("startDate") LocalDate startDate,
            @RestParam("endDate") LocalDate endDate,
            @RestParam("description") String description) {
        writeAccess.check(PeriodWriteAccess.ABSENCES);
        var saved = save(absenceRepository.create(), employeeId, startDate, endDate, description);
        notificationService.absenceRecorded(saved.getId(), saved.getEmployee(), saved.getStartDate(), false);
        return saved;
    }

    @RestMethod(httpMethods = RestHttpMethod.POST)
    public Absence update(
            @RestParam("id") UUID id,
            @RestParam("employeeId") UUID employeeId,
            @RestParam("startDate") LocalDate startDate,
            @RestParam("endDate") LocalDate endDate,
            @RestParam("description") String description) {
        writeAccess.check(PeriodWriteAccess.ABSENCES);
        if (id == null) {
            throw new CustomValidationException("Укажите идентификатор записи");
        }
        var absence = absenceRepository.findById(id)
                .orElseThrow(() -> new CustomValidationException("Отсутствие не найдено"));
        return save(absence, employeeId, startDate, endDate, description);
    }

    @RestMethod(httpMethods = RestHttpMethod.POST)
    public void reject(@RestParam("id") UUID id) {
        writeAccess.check(PeriodWriteAccess.ABSENCES);
        rejectionService.reject(absenceRepository, Absence.class, id);
    }

    private Absence save(Absence absence, UUID employeeId, LocalDate startDate, LocalDate endDate, String description) {
        validationDateService.validateDates(startDate, endDate);
        if (endDate == null) {
            throw new CustomValidationException("Укажите дату окончания");
        }
        if (employeeId == null) {
            throw new CustomValidationException("Укажите сотрудника");
        }
        var employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new CustomValidationException("Сотрудник не найден"));
        absence.setEmployee(employee);
        absence.setStartDate(startDate);
        absence.setEndDate(endDate);
        absence.setDescription(description);
        return absenceRepository.getDataManager().unconstrained().save(absence);
    }
}
