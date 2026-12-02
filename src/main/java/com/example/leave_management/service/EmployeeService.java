
package com.example.leave_management.service;

import com.example.leave_management.dto.RegistrationRequest;
import com.example.leave_management.entity.Employee;
import com.example.leave_management.entity.Role;
import com.example.leave_management.entity.User;
import com.example.leave_management.repository.EmployeeRepository;
import com.example.leave_management.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;
import com.example.leave_management.entity.User;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    // Constructor injection
    public EmployeeService(
            EmployeeRepository employeeRepository,
            UserRepository userRepository) {

        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;

    }
    public Employee login(String username, String password) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid username or password"));

        if (!user.getPasswordHash().equals(password)) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        return user.getEmployee();
    }

    // Employee registration
    @Transactional
    public String registerEmployee(RegistrationRequest request) {

        // Check whether email already exists
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        // Check whether username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException(
                    "Username is already taken"
            );
        }

        // Create Employee object
        Employee employee = new Employee();

        employee.setEmployeeCode(
                "EMP-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase()
        );

        employee.setFullName(request.getFullName());
        employee.setEmail(request.getEmail());
        employee.setDepartment(request.getDepartment());
        employee.setDesignation(request.getDesignation());
        employee.setJoiningDate(LocalDate.now());

        // Save employee details
        Employee savedEmployee = employeeRepository.save(employee);

        // Create User object
        User user = new User();

        user.setEmployee(savedEmployee);
        user.setUsername(request.getUsername());

        // Plain-text password for temporary assignment testing
        user.setPasswordHash(request.getPassword());

        // Every self-registered account gets EMPLOYEE role
        user.setRole(Role.EMPLOYEE);

        // Save login details
        userRepository.save(user);

        return savedEmployee.getEmployeeCode();
    }
}
