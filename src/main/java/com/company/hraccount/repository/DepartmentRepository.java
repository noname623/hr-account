package com.company.hraccount.repository;

import com.company.hraccount.entity.employee.Department;
import io.jmix.core.FetchPlan;
import io.jmix.core.repository.ApplyConstraints;
import io.jmix.core.repository.JmixDataRepository;

import java.util.List;
import java.util.UUID;

public interface DepartmentRepository extends JmixDataRepository<Department, UUID> {
}
