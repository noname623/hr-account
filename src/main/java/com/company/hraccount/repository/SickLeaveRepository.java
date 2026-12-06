package com.company.hraccount.repository;

import com.company.hraccount.entity.absence.SickLeave;
import io.jmix.core.repository.JmixDataRepository;

import java.util.UUID;

public interface SickLeaveRepository extends JmixDataRepository<SickLeave, UUID> {
}
