package com.company.hraccount.repository;

import com.company.hraccount.entity.absence.Absence;
import io.jmix.core.repository.JmixDataRepository;

import java.util.UUID;

public interface AbsenceRepository extends JmixDataRepository<Absence, UUID> {
}
