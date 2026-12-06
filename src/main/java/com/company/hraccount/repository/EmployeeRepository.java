package com.company.hraccount.repository;

import com.company.hraccount.entity.employee.Employee;
import io.jmix.core.repository.ApplyConstraints;
import io.jmix.core.repository.JmixDataRepository;
import io.jmix.core.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JmixDataRepository<Employee, UUID> {
    @ApplyConstraints(false)
    @Query("""
            select manager from hr_Employee e
            join e.position.department.manager manager
            where e.id = :employeeId and manager.active = true
            """)
    Optional<Employee> findActiveDepartmentManagerByEmployeeId(@Param("employeeId") UUID employeeId);

    @ApplyConstraints(false)
    @Query("""
            select e from hr_Employee e
            where e.active = true and e.position.department.organization.id = :organizationId
              and exists (select r.id from sec_RoleAssignmentEntity r
                          where r.username = e.username and r.roleCode = :roleCode
                            and r.roleType = 'resource' and r.deleteTs is null)
            """)
    List<Employee> findActiveByOrganizationAndResourceRole(@Param("organizationId") UUID organizationId,
                                                          @Param("roleCode") String roleCode);
}
