package com.company.hraccount.security.resourse;

import com.company.hraccount.security.PeriodWriteAccess;
import io.jmix.security.model.EntityAttributePolicyAction;
import io.jmix.security.model.EntityPolicyAction;
import io.jmix.security.role.annotation.EntityAttributePolicy;
import io.jmix.security.role.annotation.EntityPolicy;
import io.jmix.security.role.annotation.SpecificPolicy;
import io.jmix.security.model.SecurityScope;
import io.jmix.security.role.annotation.ResourceRole;

@ResourceRole(name = "HrAdmin", code = HrAdminResourceRole.CODE, scope = SecurityScope.API)
public interface HrAdminResourceRole extends PeriodReaderRole {
    String CODE = "hr-admin-resource-role";

    @SpecificPolicy(resources = PeriodWriteAccess.VACATIONS)
    void editVacations();

    @EntityPolicy(entityName = "hr_Employee", actions = EntityPolicyAction.UPDATE)
    @EntityAttributePolicy(entityName = "hr_Employee",
            attributes = {"lastName", "firstName", "email", "position", "active"},
            action = EntityAttributePolicyAction.MODIFY)
    void editEmployees();
}
