package com.company.hraccount.security.resourse;

import com.company.hraccount.security.PeriodWriteAccess;
import io.jmix.security.role.annotation.SpecificPolicy;
import io.jmix.security.model.SecurityScope;
import io.jmix.security.role.annotation.ResourceRole;

@ResourceRole(name = "Absence", code = AbsenceResourceRole.CODE, scope = SecurityScope.API)
public interface AbsenceResourceRole extends PeriodReaderRole {
    String CODE = "absence-resource-role";

    @SpecificPolicy(resources = PeriodWriteAccess.ABSENCES)
    void editAbsences();
}
