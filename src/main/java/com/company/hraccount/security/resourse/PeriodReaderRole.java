package com.company.hraccount.security.resourse;

import io.jmix.security.model.EntityAttributePolicyAction;
import io.jmix.security.model.EntityPolicyAction;
import io.jmix.security.role.annotation.EntityAttributePolicy;
import io.jmix.security.role.annotation.EntityPolicy;
import io.jmix.security.role.annotation.SpecificPolicy;

public interface PeriodReaderRole {
    @SpecificPolicy(resources = "rest.enabled")
    void restAccess();

    @EntityPolicy(entityName = "hr_Vacation", actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityName = "hr_Vacation", attributes = {"employee", "startDate", "endDate", "rejected", "type", "hrSignedAt", "hrSignedBy", "orderNumber", "orderDate"},
            action = EntityAttributePolicyAction.VIEW)
    @EntityPolicy(entityName = "hr_SickLeave", actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityName = "hr_SickLeave", attributes = {"employee", "startDate", "endDate", "rejected"},
            action = EntityAttributePolicyAction.VIEW)
    @EntityPolicy(entityName = "hr_BusinessTrip", actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityName = "hr_BusinessTrip", attributes = {"employee", "startDate", "endDate", "rejected"},
            action = EntityAttributePolicyAction.VIEW)
    @EntityPolicy(entityName = "hr_Absence", actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityName = "hr_Absence", attributes = {"employee", "startDate", "endDate", "rejected", "description"},
            action = EntityAttributePolicyAction.VIEW)
    void periods();

    @EntityPolicy(entityName = "hr_Employee", actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityName = "hr_Employee",
            attributes = {"username", "lastName", "firstName", "position", "active"},
            action = EntityAttributePolicyAction.VIEW)
    @EntityPolicy(entityName = "hr_Position", actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityName = "hr_Position", attributes = {"name", "department"},
            action = EntityAttributePolicyAction.VIEW)
    @EntityPolicy(entityName = "hr_Department", actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityName = "hr_Department", attributes = "name", action = EntityAttributePolicyAction.VIEW)
    void employeeDetails();
}
