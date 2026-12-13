package com.company.hraccount.service;

import com.company.hraccount.entity.absence.BusinessTrip;
import com.company.hraccount.repository.BusinessTripRepository;
import com.company.hraccount.repository.EmployeeRepository;
import com.company.hraccount.security.PeriodWriteAccess;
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

@RestService("businessTripService")
@Transactional
public class BusinessTripService {
    @Autowired
    private NotificationService notifications;
    @Autowired
    private BusinessTripRepository businessTripRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private PeriodWriteAccess writeAccess;
    @Autowired
    private PeriodRejectionService rejectionService;
    @Autowired
    private ValidationDateService validationDateService;

    @RestMethod(httpMethods = RestHttpMethod.POST)
    public BusinessTrip create(
            @RestParam("employeeId") UUID employeeId,
            @RestParam("startDate") LocalDate startDate,
            @RestParam("endDate") LocalDate endDate) {
        writeAccess.checkNonVacationCreate();
        var saved = save(businessTripRepository.create(), employeeId, startDate, endDate);
        notifications.periodRecorded(saved.getId(), saved.getEmployee(), saved.getStartDate(), "Командировка");
        return saved;
    }

    @RestMethod(httpMethods = RestHttpMethod.POST)
    public BusinessTrip update(
            @RestParam("id") UUID id,
            @RestParam("employeeId") UUID employeeId,
            @RestParam("startDate") LocalDate startDate,
            @RestParam("endDate") LocalDate endDate) {
        writeAccess.check(PeriodWriteAccess.ABSENCES);
        if (id == null) {
            throw new CustomValidationException("Укажите идентификатор записи");
        }
        var businessTrip = businessTripRepository.findById(id)
                .orElseThrow(() -> new CustomValidationException("Командировка не найдена"));
        return save(businessTrip, employeeId, startDate, endDate);
    }

    @RestMethod(httpMethods = RestHttpMethod.POST)
    public void reject(@RestParam("id") UUID id) {
        writeAccess.check(PeriodWriteAccess.ABSENCES);
        rejectionService.reject(businessTripRepository, BusinessTrip.class, id);
    }

    private BusinessTrip save(BusinessTrip businessTrip, UUID employeeId, LocalDate startDate, LocalDate endDate) {
        validationDateService.validateDates(startDate, endDate);
        if (endDate == null) {
            throw new CustomValidationException("Укажите дату окончания");
        }
        if (employeeId == null) {
            throw new CustomValidationException("Укажите сотрудника");
        }
        var employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new CustomValidationException("Сотрудник не найден"));
        businessTrip.setEmployee(employee);
        businessTrip.setStartDate(startDate);
        businessTrip.setEndDate(endDate);
        return businessTripRepository.getDataManager().unconstrained().save(businessTrip);
    }
}
