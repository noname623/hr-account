package com.company.hraccount.service;

import com.company.hraccount.entity.absence.SickLeave;
import com.company.hraccount.repository.EmployeeRepository;
import com.company.hraccount.security.PeriodWriteAccess;
import com.company.hraccount.repository.SickLeaveRepository;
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

@RestService("sickLeaveService")
@Transactional
public class SickLeaveService {
    @Autowired
    private SickLeaveRepository sickLeaveRepository;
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
    public SickLeave create(
            @RestParam("employeeId") UUID employeeId,
            @RestParam("startDate") LocalDate startDate,
            @RestParam("endDate") LocalDate endDate) {
        writeAccess.check(PeriodWriteAccess.ABSENCES);
        var saved = save(sickLeaveRepository.create(), employeeId, startDate, endDate);
        notificationService.absenceRecorded(saved.getId(), saved.getEmployee(), saved.getStartDate(), true);
        return saved;
    }

    @RestMethod(httpMethods = RestHttpMethod.POST)
    public SickLeave update(
            @RestParam("id") UUID id,
            @RestParam("employeeId") UUID employeeId,
            @RestParam("startDate") LocalDate startDate,
            @RestParam("endDate") LocalDate endDate) {
        writeAccess.check(PeriodWriteAccess.ABSENCES);
        if (id == null) {
            throw new CustomValidationException("Укажите идентификатор записи");
        }
        var sickLeave = sickLeaveRepository.findById(id)
                .orElseThrow(() -> new CustomValidationException("Больничный не найден"));
        return save(sickLeave, employeeId, startDate, endDate);
    }

    @RestMethod(httpMethods = RestHttpMethod.POST)
    public void reject(@RestParam("id") UUID id) {
        writeAccess.check(PeriodWriteAccess.ABSENCES);
        rejectionService.reject(sickLeaveRepository, SickLeave.class, id);
    }

    private SickLeave save(SickLeave sickLeave, UUID employeeId, LocalDate startDate, LocalDate endDate) {
        validationDateService.validateDates(startDate, endDate);
        if (employeeId == null) {
            throw new CustomValidationException("Укажите сотрудника");
        }
        var employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new CustomValidationException("Сотрудник не найден"));
        sickLeave.setEmployee(employee);
        sickLeave.setStartDate(startDate);
        sickLeave.setEndDate(endDate);
        return sickLeaveRepository.getDataManager().unconstrained().save(sickLeave);
    }
}
