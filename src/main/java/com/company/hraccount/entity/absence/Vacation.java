package com.company.hraccount.entity.absence;

import com.company.hraccount.entity.employee.Employee;
import io.jmix.core.metamodel.annotation.JmixEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@JmixEntity
@Table(name = "HR_VACATION", indexes = {
        @Index(name = "IDX_HR_VACATION_EMPLOYEE", columnList = "EMPLOYEE_ID")
})
@Entity(name = "hr_Vacation")
public class Vacation extends EmployeePeriod {
    public static final int ORDER_NUMBER_MAX_LENGTH = 100;

    @Column(name = "ORDER_NUMBER", length = ORDER_NUMBER_MAX_LENGTH)
    private String orderNumber;

    @Column(name = "ORDER_DATE")
    private LocalDate orderDate;

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    @Column(name = "TYPE_")
    private String type;

    @Column(name = "START_DATE", nullable = false)
    @NotNull
    private LocalDate startDate;

    @Column(name = "END_DATE", nullable = false)
    @NotNull
    private LocalDate endDate;

    @JoinColumn(name = "EMPLOYEE_ID", nullable = false)
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Employee employee;

    @Column(name = "HR_SIGNED_AT")
    private OffsetDateTime hrSignedAt;

    @Column(name = "HR_SIGNED_BY")
    private String hrSignedBy;

    public OffsetDateTime getHrSignedAt() {
        return hrSignedAt;
    }

    public void setHrSignedAt(OffsetDateTime hrSignedAt) {
        this.hrSignedAt = hrSignedAt;
    }

    public String getHrSignedBy() {
        return hrSignedBy;
    }

    public void setHrSignedBy(String hrSignedBy) {
        this.hrSignedBy = hrSignedBy;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public VacationType getType() {
        return type == null ? null : VacationType.fromId(type);
    }

    public void setType(VacationType type) {
        this.type = type == null ? null : type.getId();
    }

}
