package com.company.hraccount.entity.employee;

import com.company.hraccount.entity.base.BaseNamedEntity;
import io.jmix.core.metamodel.annotation.JmixEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@JmixEntity
@Table(name = "HR_POSITION", indexes = {
        @Index(name = "IDX_HR_POSITION_DEPARTMENT", columnList = "DEPARTMENT_ID")
})
@Entity(name = "hr_Position")
public class Position extends BaseNamedEntity {
    @Column(name = "CODE", nullable = false)
    @NotNull
    private String code;

    @JoinColumn(name = "DEPARTMENT_ID", nullable = false)
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Department department;

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

}
