
package com.example.leave_management.controller;

import com.example.leave_management.entity.LeaveRequest;
import com.example.leave_management.service.LeaveHistoryService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/leave")
public class LeaveHistoryController {

    private final LeaveHistoryService leaveHistoryService;

    public LeaveHistoryController(LeaveHistoryService leaveHistoryService) {
        this.leaveHistoryService = leaveHistoryService;
    }

    @GetMapping("/history")
    public String showLeaveHistory(HttpSession session, Model model) {

        Long employeeId = (Long) session.getAttribute("employeeId");

        if (employeeId == null) {
            return "redirect:/login";
        }

        List<LeaveRequest> leaveRequests =
                leaveHistoryService.getEmployeeLeaveHistory(employeeId);

        model.addAttribute("leaveRequests", leaveRequests);

        return "leave-history";
    }
}
