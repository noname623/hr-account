package com.company.hraccount.entity.employee;

import com.company.hraccount.entity.base.BaseNamedEntity;
import io.jmix.core.metamodel.annotation.JmixEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@JmixEntity
@Table(name = "HR_ORGANIZATION")
@Entity(name = "hr_Organization")
public class Organization extends BaseNamedEntity {
    @Column(name = "CODE", nullable = false)
    @NotNull
    private String code;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

}
