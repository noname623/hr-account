package com.company.hraccount.security.resourse;

import io.jmix.security.model.SecurityScope;
import io.jmix.security.role.annotation.ResourceRole;

@ResourceRole(name = "Manager", code = ManagerResourceRole.CODE, scope = SecurityScope.API)
public interface ManagerResourceRole extends PeriodReaderRole {
    String CODE = "manager-resource-role";
}
