package com.example.leave_management.controller;

import com.example.leave_management.service.AdminAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    public AdminAuthController(AdminAuthService adminAuthService) {
        this.adminAuthService = adminAuthService;
    }

    @GetMapping("/admin/login")
    public String showLogin() {
        return "admin/login";
    }

    @PostMapping("/admin/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            HttpServletRequest request,
            Model model) {
        try {
            AdminAuthService.AdminSession admin =
                    adminAuthService.authenticate(username.trim(), password);
            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute("userId", admin.userId());
            session.setAttribute("employeeId", admin.employeeId());
            session.setAttribute("employeeName", admin.employeeName());
            session.setAttribute("userRole", "ADMIN");
            return "redirect:/admin";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            model.addAttribute("username", username);
            return "admin/login";
        }
    }

    @PostMapping("/admin/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }
}
