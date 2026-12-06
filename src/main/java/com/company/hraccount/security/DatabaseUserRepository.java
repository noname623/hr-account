package com.company.hraccount.security;

import com.company.hraccount.entity.employee.Employee;
import com.company.hraccount.security.resourse.AbsenceResourceRole;
import com.company.hraccount.security.resourse.EmployeeResourceRole;
import com.company.hraccount.security.resourse.HrAdminResourceRole;
import com.company.hraccount.security.resourse.ManagerResourceRole;
import io.jmix.securitydata.user.AbstractDatabaseUserRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;

@Primary
@Component("hr_UserRepository")
public class DatabaseUserRepository extends AbstractDatabaseUserRepository<Employee> {

    @Override
    protected Class<Employee> getUserClass() {
        return Employee.class;
    }

    @Override
    protected void initSystemUser(final Employee systemEmployee) {
        final Collection<GrantedAuthority> authorities = getGrantedAuthoritiesBuilder()
                .addResourceRole(FullAccessRole.CODE)
                .build();
        systemEmployee.setAuthorities(authorities);
    }

    @Override
    protected void initAnonymousUser(final Employee anonymousEmployee) {
    }

    @Override
    protected Collection<? extends GrantedAuthority> createAuthorities(String username) {
        var authorities = new ArrayList<GrantedAuthority>(super.createAuthorities(username));
        var codes = authorities.stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
        if (codes.contains("ROLE_" + FullAccessRole.CODE) || codes.contains("ROLE_" + HrAdminResourceRole.CODE)) {
            return authorities;
        }

        String rowRole = null;
        if (codes.contains("ROLE_" + AbsenceResourceRole.CODE)) {
            rowRole = OwnVacationsRole.CODE;
        } else if (codes.contains("ROLE_" + ManagerResourceRole.CODE)) {
            rowRole = DepartmentPeriodsRole.CODE;
        } else if (codes.contains("ROLE_" + EmployeeResourceRole.CODE)) {
            rowRole = OwnPeriodsRole.CODE;
        }
        if (rowRole != null) {
            authorities.addAll(getGrantedAuthoritiesBuilder().addRowLevelRole(rowRole).build());
        }
        return authorities;
    }
}
