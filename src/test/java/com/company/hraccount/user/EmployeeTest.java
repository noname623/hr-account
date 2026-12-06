package com.company.hraccount.user;

import com.company.hraccount.entity.employee.Employee;
import com.company.hraccount.test_support.AuthenticatedAsAdmin;
import io.jmix.core.DataManager;
import io.jmix.core.security.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Sample integration test for the User entity.
 */
@SpringBootTest
@ExtendWith(AuthenticatedAsAdmin.class)
@ActiveProfiles("test")
public class EmployeeTest {

    @Autowired
    DataManager dataManager;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    UserRepository userRepository;

    Employee savedEmployee;

    @Test
    void test_saveAndLoad() {
        Employee employee = dataManager.create(Employee.class);
        employee.setUsername("test-user-" + System.currentTimeMillis());
        employee.setPassword(passwordEncoder.encode("test-passwd"));
        savedEmployee = dataManager.save(employee);

        Employee loadedEmployee = dataManager.load(Employee.class).id(employee.getId()).one();
        assertThat(loadedEmployee).isEqualTo(employee);

        UserDetails userDetails = userRepository.loadUserByUsername(employee.getUsername());
        assertThat(userDetails).isEqualTo(employee);
    }

    @AfterEach
    void tearDown() {
        if (savedEmployee != null)
            dataManager.remove(savedEmployee);
    }
}
