package com.example.leave_management.service;

import com.example.leave_management.entity.Employee;
import com.example.leave_management.entity.Role;
import com.example.leave_management.entity.User;
import com.example.leave_management.repository.EmployeeRepository;
import com.example.leave_management.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ManagerAuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private ManagerAuthService managerAuthService;

    private Employee managerEmployee;
    private User managerUser;

    @BeforeEach
    void setUp() {
        managerEmployee = new Employee();
        managerEmployee.setId(10L);
        managerEmployee.setFullName("Priya Manager");

        managerUser = new User();
        managerUser.setUsername("manager1");
        managerUser.setPasswordHash("password123");
        managerUser.setRole(Role.MANAGER);
        managerUser.setEmployee(managerEmployee);
    }

    @Test
    void managerLoginSucceedsForManagerRole() {
        when(userRepository.findByUsername("manager1")).thenReturn(Optional.of(managerUser));

        Employee result = managerAuthService.loginAsManager("manager1", "password123");

        assertEquals(10L, result.getId());
        assertEquals("Priya Manager", result.getFullName());
    }

    @Test
    void employeeCannotLoginAsManager() {
        managerUser.setRole(Role.EMPLOYEE);
        when(userRepository.findByUsername("emp1")).thenReturn(Optional.of(managerUser));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> managerAuthService.loginAsManager("emp1", "password123")
        );

        assertEquals("Access denied. Only managers can sign in here.", ex.getMessage());
    }

    @Test
    void adminCannotLoginAsManager() {
        managerUser.setRole(Role.ADMIN);
        when(userRepository.findByUsername("admin1")).thenReturn(Optional.of(managerUser));

        assertThrows(
                IllegalArgumentException.class,
                () -> managerAuthService.loginAsManager("admin1", "password123")
        );
    }

    @Test
    void invalidPasswordIsRejected() {
        when(userRepository.findByUsername("manager1")).thenReturn(Optional.of(managerUser));

        assertThrows(
                IllegalArgumentException.class,
                () -> managerAuthService.loginAsManager("manager1", "wrong")
        );
    }
}
