package com.company.hraccount.service;

import com.company.hraccount.entity.absence.Vacation;
import com.company.hraccount.entity.absence.VacationType;
import com.company.hraccount.repository.EmployeeRepository;
import com.company.hraccount.security.PeriodWriteAccess;
import com.company.hraccount.repository.VacationRepository;
import com.company.hraccount.service.validation.ValidationDateService;
import io.jmix.core.validation.CustomValidationException;
import io.jmix.rest.annotation.RestHttpMethod;
import io.jmix.rest.annotation.RestMethod;
import io.jmix.rest.annotation.RestParam;
import io.jmix.rest.annotation.RestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.company.hraccount.service.notification.NotificationService;
import java.time.LocalDate;
import java.util.UUID;

@RestService("vacationService")
@Transactional
public class VacationService {
    @Autowired
    private NotificationService notifications;
    @Autowired
    private VacationRepository vacationRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private PeriodWriteAccess writeAccess;
    @Autowired
    private PeriodRejectionService rejectionService;
    @Autowired
    private ValidationDateService validationDateService;

    @RestMethod(httpMethods = RestHttpMethod.POST)
    public Vacation create(
            @RestParam("employeeId") UUID employeeId,
            @RestParam("startDate") LocalDate startDate,
            @RestParam("endDate") LocalDate endDate,
            @RestParam("type") VacationType type) {
        writeAccess.check(PeriodWriteAccess.VACATIONS);
        var saved = save(vacationRepository.create(), employeeId, startDate, endDate, type);
        notifications.periodRecorded(saved.getId(), saved.getEmployee(), saved.getStartDate(), "Отпуск");
        return saved;
    }

    @RestMethod(httpMethods = RestHttpMethod.POST)
    public Vacation update(
            @RestParam("id") UUID id,
            @RestParam("employeeId") UUID employeeId,
            @RestParam("startDate") LocalDate startDate,
            @RestParam("endDate") LocalDate endDate,
            @RestParam("type") VacationType type) {
        writeAccess.check(PeriodWriteAccess.VACATIONS);
        if (id == null) {
            throw new CustomValidationException("Укажите идентификатор записи");
        }
        var vacation = vacationRepository.findById(id)
                .orElseThrow(() -> new CustomValidationException("Отпуск не найден"));
        return save(vacation, employeeId, startDate, endDate, type);
    }

    @RestMethod(httpMethods = RestHttpMethod.POST)
    public void reject(@RestParam("id") UUID id) {
        writeAccess.check(PeriodWriteAccess.VACATIONS);
        rejectionService.reject(vacationRepository, Vacation.class, id);
    }

    private Vacation save(Vacation vacation, UUID employeeId, LocalDate startDate, LocalDate endDate, VacationType type) {
        validationDateService.validateDates(startDate, endDate);
        if (endDate == null) {
            throw new CustomValidationException("Укажите дату окончания");
        }
        if (employeeId == null) {
            throw new CustomValidationException("Укажите сотрудника");
        }
        var employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new CustomValidationException("Сотрудник не найден"));
        vacation.setEmployee(employee);
        vacation.setStartDate(startDate);
        vacation.setEndDate(endDate);
        vacation.setType(type);
        return vacationRepository.getDataManager().unconstrained().save(vacation);
    }
}
