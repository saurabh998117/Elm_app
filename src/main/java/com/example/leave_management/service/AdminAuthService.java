package com.example.leave_management.service;

import com.example.leave_management.entity.Role;
import com.example.leave_management.entity.User;
import com.example.leave_management.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminAuthService {

    private final UserRepository userRepository;

    public AdminAuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public AdminSession authenticate(String username, String password) {
        User user = userRepository.findByUsername(username)
                .filter(candidate -> candidate.getRole() == Role.ADMIN)
                .filter(candidate -> candidate.getPasswordHash().equals(password))
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        return new AdminSession(
                user.getId(),
                user.getEmployee().getId(),
                user.getEmployee().getFullName());
    }

    public record AdminSession(Long userId, Long employeeId, String employeeName) {
    }
}
