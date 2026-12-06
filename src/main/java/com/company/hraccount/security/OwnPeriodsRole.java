package com.company.hraccount.security;

import com.company.hraccount.entity.absence.Vacation;
import com.company.hraccount.entity.absence.SickLeave;
import com.company.hraccount.entity.absence.BusinessTrip;
import com.company.hraccount.entity.absence.Absence;
import com.company.hraccount.entity.employee.Employee;
import io.jmix.security.role.annotation.JpqlRowLevelPolicy;
import io.jmix.security.role.annotation.RowLevelRole;

@RowLevelRole(name = "Own Periods", code = OwnPeriodsRole.CODE)
public interface OwnPeriodsRole {
    String CODE = "hr-own-periods";

    String EMPLOYEE = "{E}.employee.username = :current_user_username";

    @JpqlRowLevelPolicy(entityClass = Vacation.class, where = EMPLOYEE)
    @JpqlRowLevelPolicy(entityClass = SickLeave.class, where = EMPLOYEE)
    @JpqlRowLevelPolicy(entityClass = BusinessTrip.class, where = EMPLOYEE)
    @JpqlRowLevelPolicy(entityClass = Absence.class, where = EMPLOYEE)
    void periods();

    @JpqlRowLevelPolicy(entityClass = Employee.class, where = "{E}.username = :current_user_username")
    void employees();
}
