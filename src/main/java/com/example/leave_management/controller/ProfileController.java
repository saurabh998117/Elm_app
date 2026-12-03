
package com.example.leave_management.controller;

import com.example.leave_management.entity.Employee;
import com.example.leave_management.repository.EmployeeRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProfileController {

    private final EmployeeRepository employeeRepository;

    public ProfileController(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @GetMapping("/profile")
    public String showProfile(HttpSession session, Model model) {

        Long employeeId = (Long) session.getAttribute("employeeId");

        if (employeeId == null) {
            return "redirect:/login";
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found"));

        model.addAttribute("employee", employee);

        return "profile";
    }
}
