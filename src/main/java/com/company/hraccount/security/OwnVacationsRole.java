package com.company.hraccount.security;

import com.company.hraccount.entity.absence.Vacation;
import io.jmix.security.role.annotation.JpqlRowLevelPolicy;
import io.jmix.security.role.annotation.RowLevelRole;

@RowLevelRole(name = "Own Vacations", code = OwnVacationsRole.CODE)
public interface OwnVacationsRole {
    String CODE = "hr-own-vacations";

    @JpqlRowLevelPolicy(entityClass = Vacation.class, where = "{E}.employee.username = :current_user_username")
    void vacations();
}
