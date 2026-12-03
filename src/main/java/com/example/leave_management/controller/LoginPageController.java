
package com.example.leave_management.controller;

import com.example.leave_management.dto.LoginRequest;
import com.example.leave_management.entity.Employee;
import com.example.leave_management.service.EmployeeService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginPageController {

    private final EmployeeService employeeService;

    public LoginPageController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/login")
    public String showLoginPage(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        return "login";
    }

    @PostMapping("/login")
    public String loginEmployee(
            @Valid @ModelAttribute("loginRequest") LoginRequest request,
            BindingResult result,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "login";
        }

        try {
            Employee employee = employeeService.login(
                    request.getUsername(),
                    request.getPassword()
            );

            session.setAttribute("employeeId", employee.getId());
            session.setAttribute("employeeName", employee.getFullName());

            return "redirect:/dashboard";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage()
            );

            return "redirect:/login";
        }
    }
}
