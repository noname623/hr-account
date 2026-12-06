package com.company.hraccount.service.validation;

import io.jmix.core.validation.CustomValidationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class ValidationDateService {
    public void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new CustomValidationException("Дата окончания не может быть раньше даты начала");
        }
    }
}
