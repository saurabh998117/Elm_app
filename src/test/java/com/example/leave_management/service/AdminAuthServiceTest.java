package com.example.leave_management.service;

import com.example.leave_management.entity.Employee;
import com.example.leave_management.entity.Role;
import com.example.leave_management.entity.User;
import com.example.leave_management.repository.UserRepository;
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
class AdminAuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AdminAuthService adminAuthService;

    @Test
    void authenticatesAdminAndReturnsSessionDetails() {
        User admin = user(Role.ADMIN, "correct-password");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        AdminAuthService.AdminSession result =
                adminAuthService.authenticate("admin", "correct-password");

        assertEquals(7L, result.userId());
        assertEquals(12L, result.employeeId());
        assertEquals("Admin User", result.employeeName());
    }

    @Test
    void rejectsNonAdminEvenWhenPasswordIsCorrect() {
        when(userRepository.findByUsername("employee"))
                .thenReturn(Optional.of(user(Role.EMPLOYEE, "correct-password")));

        assertThrows(IllegalArgumentException.class,
                () -> adminAuthService.authenticate("employee", "correct-password"));
    }

    @Test
    void rejectsIncorrectPasswordForAdmin() {
        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(user(Role.ADMIN, "correct-password")));

        assertThrows(IllegalArgumentException.class,
                () -> adminAuthService.authenticate("admin", "wrong-password"));
    }

    private User user(Role role, String password) {
        Employee employee = new Employee();
        employee.setId(12L);
        employee.setFullName("Admin User");

        User user = new User();
        user.setId(7L);
        user.setEmployee(employee);
        user.setUsername("admin");
        user.setPasswordHash(password);
        user.setRole(role);
        return user;
    }
}
