package com.example.leave_management.controller;

import com.example.leave_management.dto.LoginRequest;
import com.example.leave_management.dto.RegistrationRequest;
import com.example.leave_management.entity.Employee;
import com.example.leave_management.entity.Role;
import com.example.leave_management.service.ManagerAuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/manager")
public class ManagerAuthController {

    private final ManagerAuthService managerAuthService;

    public ManagerAuthController(ManagerAuthService managerAuthService) {
        this.managerAuthService = managerAuthService;
    }

    @GetMapping("/register")
    public String showRegistrationPage(Model model) {
        if (!model.containsAttribute("registrationRequest")) {
            model.addAttribute("registrationRequest", new RegistrationRequest());
        }
        return "manager/register";
    }

    @PostMapping("/register")
    public String registerManager(
            @Valid @ModelAttribute("registrationRequest") RegistrationRequest request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "manager/register";
        }

        try {
            String managerCode = managerAuthService.registerManager(request);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Registration successful. Your Manager ID is: " + managerCode
            );
            return "redirect:/manager/login";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("registrationRequest", request);
            return "redirect:/manager/register";
        }
    }

    @GetMapping("/login")
    public String showLoginPage(Model model) {
        if (!model.containsAttribute("loginRequest")) {
            model.addAttribute("loginRequest", new LoginRequest());
        }
        return "manager/login";
    }

    @PostMapping("/login")
    public String loginManager(
            @Valid @ModelAttribute("loginRequest") LoginRequest request,
            BindingResult result,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "manager/login";
        }

        try {
            Employee manager = managerAuthService.loginAsManager(
                    request.getUsername(),
                    request.getPassword()
            );

            session.setAttribute("managerId", manager.getId());
            session.setAttribute("managerName", manager.getFullName());
            session.setAttribute("userRole", Role.MANAGER.name());

            return "redirect:/manager/dashboard";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("loginRequest", request);
            return "redirect:/manager/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "You have been signed out."
        );
        return "redirect:/manager/login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "manager/access-denied";
    }
}
