package com.company.hraccount.entity.employee;

import com.company.hraccount.entity.base.BaseNamedEntity;
import io.jmix.core.metamodel.annotation.JmixEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@JmixEntity
@Table(name = "HR_DEPARTMENT", indexes = {
        @Index(name = "IDX_HR_DEPARTMENT_ORGANIZATION", columnList = "ORGANIZATION_ID"),
        @Index(name = "IDX_HR_DEPARTMENT_MAIN_DEPARTMENT", columnList = "MAIN_DEPARTMENT_ID"),
        @Index(name = "IDX_HR_DEPARTMENT_MANAGER", columnList = "MANAGER_ID")
})
@Entity(name = "hr_Department")
public class Department extends BaseNamedEntity {

    @Column(name = "CODE", nullable = false)
    @NotNull
    private String code;

    @JoinColumn(name = "ORGANIZATION_ID", nullable = false)
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Organization organization;

    @JoinColumn(name = "MAIN_DEPARTMENT_ID")
    @OneToOne(fetch = FetchType.LAZY)
    private Department mainDepartment;

    @JoinColumn(name = "MANAGER_ID")
    @OneToOne(fetch = FetchType.LAZY)
    private Employee manager;

    public Employee getManager() {
        return manager;
    }

    public void setManager(Employee manager) {
        this.manager = manager;
    }

    public Department getMainDepartment() {
        return mainDepartment;
    }

    public void setMainDepartment(Department mainDepartment) {
        this.mainDepartment = mainDepartment;
    }

    public Organization getOrganization() {
        return organization;
    }

    public void setOrganization(Organization organization) {
        this.organization = organization;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

}
