package com.example.leave_management.controller;

import com.example.leave_management.dto.LeaveDecisionRequest;
import com.example.leave_management.entity.LeaveStatus;
import com.example.leave_management.service.ManagerService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/manager")
public class ManagerController {

    private final ManagerService managerService;

    public ManagerController(ManagerService managerService) {
        this.managerService = managerService;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Long managerId = requireManagerId(session);

        Map<LeaveStatus, Long> statusCounts =
                managerService.countLeaveRequestsByStatus(managerId);

        model.addAttribute("managerName", session.getAttribute("managerName"));
        model.addAttribute("totalEmployees", managerService.countAssignedEmployees(managerId));
        model.addAttribute("pendingCount", statusCounts.getOrDefault(LeaveStatus.PENDING, 0L));
        model.addAttribute("approvedCount", statusCounts.getOrDefault(LeaveStatus.APPROVED, 0L));
        model.addAttribute("rejectedCount", statusCounts.getOrDefault(LeaveStatus.REJECTED, 0L));

        return "manager/dashboard";
    }

    @GetMapping("/employees")
    public String assignedEmployees(HttpSession session, Model model) {
        Long managerId = requireManagerId(session);
        model.addAttribute("managerName", session.getAttribute("managerName"));
        model.addAttribute("employees", managerService.getAssignedEmployees(managerId));
        return "manager/employees";
    }

    @GetMapping("/leave-requests")
    public String leaveRequests(
            HttpSession session,
            @RequestParam(name = "status", required = false, defaultValue = "ALL") String status,
            Model model) {

        Long managerId = requireManagerId(session);
        LeaveStatus filter = parseStatusFilter(status);

        model.addAttribute("managerName", session.getAttribute("managerName"));
        model.addAttribute("leaveRequests", managerService.getLeaveRequests(managerId, filter));
        model.addAttribute("selectedStatus", filter == null ? "ALL" : filter.name());
        model.addAttribute("decisionRequest", new LeaveDecisionRequest());

        return "manager/leave-requests";
    }

    @PostMapping("/leave-requests/{id}/approve")
    public String approve(
            @PathVariable("id") Long leaveRequestId,
            @Valid @ModelAttribute("decisionRequest") LeaveDecisionRequest request,
            BindingResult result,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return processDecision(
                leaveRequestId,
                request,
                result,
                session,
                redirectAttributes,
                LeaveStatus.APPROVED,
                "Leave request approved."
        );
    }

    @PostMapping("/leave-requests/{id}/reject")
    public String reject(
            @PathVariable("id") Long leaveRequestId,
            @Valid @ModelAttribute("decisionRequest") LeaveDecisionRequest request,
            BindingResult result,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return processDecision(
                leaveRequestId,
                request,
                result,
                session,
                redirectAttributes,
                LeaveStatus.REJECTED,
                "Leave request rejected."
        );
    }

    @GetMapping("/approval-history")
    public String approvalHistory(HttpSession session, Model model) {
        Long managerId = requireManagerId(session);
        model.addAttribute("managerName", session.getAttribute("managerName"));
        model.addAttribute("leaveRequests", managerService.getApprovalHistory(managerId));
        return "manager/approval-history";
    }

    private String processDecision(
            Long leaveRequestId,
            LeaveDecisionRequest request,
            BindingResult result,
            HttpSession session,
            RedirectAttributes redirectAttributes,
            LeaveStatus decision,
            String successMessage) {

        Long managerId = requireManagerId(session);

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    result.getFieldError() != null
                            ? result.getFieldError().getDefaultMessage()
                            : "Please enter remarks"
            );
            return "redirect:/manager/leave-requests";
        }

        try {
            managerService.decideLeaveRequest(
                    managerId,
                    leaveRequestId,
                    decision,
                    request.getRemarks()
            );
            redirectAttributes.addFlashAttribute("successMessage", successMessage);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/manager/leave-requests";
    }

    private Long requireManagerId(HttpSession session) {
        Object managerId = session.getAttribute("managerId");
        if (!(managerId instanceof Long id)) {
            throw new IllegalStateException("Manager session is missing");
        }
        return id;
    }

    private LeaveStatus parseStatusFilter(String status) {
        if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)) {
            return null;
        }
        try {
            return LeaveStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
