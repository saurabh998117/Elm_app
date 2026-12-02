
package com.example.leave_management.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {

        Long employeeId = (Long) session.getAttribute("employeeId");

        if (employeeId == null) {
            return "redirect:/login";
        }

        String employeeName =
                (String) session.getAttribute("employeeName");

        model.addAttribute("employeeId", employeeId);
        model.addAttribute("employeeName", employeeName);

        return "dashboard";
    }
}
