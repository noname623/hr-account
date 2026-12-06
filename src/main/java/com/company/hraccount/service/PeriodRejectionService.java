package com.company.hraccount.service;

import com.company.hraccount.entity.absence.EmployeePeriod;
import io.jmix.core.repository.JmixDataRepository;
import io.jmix.core.validation.CustomValidationException;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PeriodRejectionService {
    @Transactional(propagation = Propagation.MANDATORY)
    public <T extends EmployeePeriod> void reject(JmixDataRepository<T, UUID> repository, Class<T> entityType, UUID id) {
        if (id == null) {
            throw new CustomValidationException("Укажите идентификатор записи");
        }
        var dataManager = repository.getDataManager().unconstrained();
        var period = dataManager.load(entityType).id(id).lockMode(LockModeType.PESSIMISTIC_WRITE).optional()
                .orElseThrow(() -> new CustomValidationException("Запись не найдена"));
        if (!period.getRejected()) {
            period.setRejected(true);
            dataManager.save(period);
        }
    }
}
