package com.company.hraccount.security.resourse;

import io.jmix.security.model.SecurityScope;
import io.jmix.security.role.annotation.ResourceRole;

@ResourceRole(name = "Employee", code = EmployeeResourceRole.CODE, scope = SecurityScope.API)
public interface EmployeeResourceRole extends PeriodReaderRole {
    String CODE = "employee-resource-role";
}
