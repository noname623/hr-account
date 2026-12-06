package com.company.hraccount.repository;

import com.company.hraccount.entity.absence.BusinessTrip;
import io.jmix.core.repository.JmixDataRepository;

import java.util.UUID;

public interface BusinessTripRepository extends JmixDataRepository<BusinessTrip, UUID> {
}
