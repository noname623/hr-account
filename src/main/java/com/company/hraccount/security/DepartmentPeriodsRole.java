package com.company.hraccount.security;

import com.company.hraccount.entity.absence.Vacation;
import com.company.hraccount.entity.absence.SickLeave;
import com.company.hraccount.entity.absence.BusinessTrip;
import com.company.hraccount.entity.absence.Absence;
import com.company.hraccount.entity.employee.Employee;
import io.jmix.security.role.annotation.JpqlRowLevelPolicy;
import io.jmix.security.role.annotation.RowLevelRole;

@RowLevelRole(name = "Department Periods", code = DepartmentPeriodsRole.CODE)
public interface DepartmentPeriodsRole {
    String CODE = "hr-department-periods";

    String EMPLOYEE = "({E}.employee.username = :current_user_username or hrPeriodManager.username = :current_user_username)";
    String JOIN_MANAGER = "left join {E}.employee.position.department.manager hrPeriodManager";

    @JpqlRowLevelPolicy(entityClass = Vacation.class, join = JOIN_MANAGER, where = EMPLOYEE)
    @JpqlRowLevelPolicy(entityClass = SickLeave.class, join = JOIN_MANAGER, where = EMPLOYEE)
    @JpqlRowLevelPolicy(entityClass = BusinessTrip.class, join = JOIN_MANAGER, where = EMPLOYEE)
    @JpqlRowLevelPolicy(entityClass = Absence.class, join = JOIN_MANAGER, where = EMPLOYEE)
    void periods();

    @JpqlRowLevelPolicy(entityClass = Employee.class,
            join = "left join {E}.position.department.manager hrEmployeeManager",
            where = "({E}.username = :current_user_username or hrEmployeeManager.username = :current_user_username)")
    void employees();
}
