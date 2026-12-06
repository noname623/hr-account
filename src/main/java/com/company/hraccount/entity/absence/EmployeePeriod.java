package com.company.hraccount.entity.absence;

import com.company.hraccount.entity.base.BaseEntity;
import io.jmix.core.metamodel.annotation.JmixEntity;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

@JmixEntity
@MappedSuperclass
public abstract class EmployeePeriod extends BaseEntity {
    @Column(name = "REJECTED", nullable = false)
    private Boolean rejected = false;

    public Boolean getRejected() {
        return rejected;
    }

    public void setRejected(Boolean rejected) {
        this.rejected = rejected;
    }
}
