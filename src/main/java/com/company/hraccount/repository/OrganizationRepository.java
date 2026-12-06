package com.company.hraccount.repository;

import com.company.hraccount.entity.employee.Organization;
import io.jmix.core.repository.ApplyConstraints;
import io.jmix.core.repository.JmixDataRepository;

import java.util.List;
import java.util.UUID;

public interface OrganizationRepository extends JmixDataRepository<Organization, UUID> {
}
