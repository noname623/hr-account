package com.company.hraccount.repository;

import com.company.hraccount.entity.employee.Position;
import io.jmix.core.FetchPlan;
import io.jmix.core.repository.ApplyConstraints;
import io.jmix.core.repository.JmixDataRepository;

import java.util.List;
import java.util.UUID;

public interface PositionRepository extends JmixDataRepository<Position, UUID> {
}
