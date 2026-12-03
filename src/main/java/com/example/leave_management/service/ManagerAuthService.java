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

@Service
public class ManagerAuthService {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    public ManagerAuthService(
            UserRepository userRepository,
            EmployeeRepository employeeRepository) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public String registerManager(RegistrationRequest request) {
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username is already taken");
        }

        Employee manager = new Employee();
        manager.setEmployeeCode(
                "MGR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
        );
        manager.setFullName(request.getFullName());
        manager.setEmail(request.getEmail());
        manager.setDepartment(request.getDepartment());
        manager.setDesignation(request.getDesignation());
        manager.setJoiningDate(LocalDate.now());

        Employee savedManager = employeeRepository.save(manager);

        User user = new User();
        user.setEmployee(savedManager);
        user.setUsername(request.getUsername());
        user.setPasswordHash(request.getPassword());
        user.setRole(Role.MANAGER);
        userRepository.save(user);

        return savedManager.getEmployeeCode();
    }

    @Transactional(readOnly = true)
    public Employee loginAsManager(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid username or password"));

        if (!user.getPasswordHash().equals(password)) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        if (user.getRole() != Role.MANAGER) {
            throw new IllegalArgumentException(
                    "Access denied. Only managers can sign in here.");
        }

        Employee manager = user.getEmployee();
        if (manager == null) {
            throw new IllegalArgumentException("Manager profile was not found");
        }

        return manager;
    }
}
