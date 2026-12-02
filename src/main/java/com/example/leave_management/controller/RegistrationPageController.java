
package com.example.leave_management.controller;

import com.example.leave_management.dto.RegistrationRequest;
import com.example.leave_management.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationPageController {

    private final EmployeeService employeeService;

    public RegistrationPageController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/register")
    public String showRegistrationPage(Model model) {
        model.addAttribute("registrationRequest", new RegistrationRequest());
        return "register";
    }

    @PostMapping("/register")
    public String registerEmployee(
            @Valid @ModelAttribute("registrationRequest") RegistrationRequest request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "register";
        }

        try {
            String employeeCode = employeeService.registerEmployee(request);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Registration successful! Your Employee ID is: " + employeeCode
            );

            return "redirect:/register";

        } catch (IllegalArgumentException e) {
            modelErrorRedirect(redirectAttributes, e.getMessage());
            return "redirect:/register";
        }
    }

    private void modelErrorRedirect(
            RedirectAttributes redirectAttributes, String message) {
        redirectAttributes.addFlashAttribute("errorMessage", message);
    }
}
