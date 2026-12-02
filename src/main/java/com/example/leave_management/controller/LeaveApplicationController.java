
package com.example.leave_management.controller;

import com.example.leave_management.dto.LeaveApplicationRequest;
import com.example.leave_management.entity.LeaveType;
import com.example.leave_management.service.LeaveApplicationService;
import com.example.leave_management.repository.LeaveTypeRepository;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/leave")
public class LeaveApplicationController {

    private final LeaveApplicationService leaveApplicationService;
    private final LeaveTypeRepository leaveTypeRepository;

    public LeaveApplicationController(
            LeaveApplicationService leaveApplicationService,
            LeaveTypeRepository leaveTypeRepository) {

        this.leaveApplicationService = leaveApplicationService;
        this.leaveTypeRepository = leaveTypeRepository;
    }

    @GetMapping("/apply")
    public String showLeaveForm(HttpSession session, Model model) {

        if (session.getAttribute("employeeId") == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "leaveApplicationRequest",
                new LeaveApplicationRequest()
        );

        List<LeaveType> leaveTypes =
                leaveTypeRepository.findByActiveTrue();

        model.addAttribute("leaveTypes", leaveTypes);

        return "apply-leave";
    }

    @PostMapping("/apply")
    public String submitLeaveApplication(
            @Valid @ModelAttribute("leaveApplicationRequest")
            LeaveApplicationRequest request,
            BindingResult result,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long employeeId =
                (Long) session.getAttribute("employeeId");

        if (employeeId == null) {
            return "redirect:/login";
        }

        if (result.hasErrors()) {
            model.addAttribute(
                    "leaveTypes",
                    leaveTypeRepository.findByActiveTrue()
            );
            return "apply-leave";
        }

        try {
            leaveApplicationService.applyForLeave(
                    employeeId,
                    request.getLeaveTypeId(),
                    request.getStartDate(),
                    request.getEndDate(),
                    request.getReason()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Leave application submitted successfully!"
            );

            return "redirect:/leave/apply";

        } catch (IllegalArgumentException e) {

            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute(
                    "leaveTypes",
                    leaveTypeRepository.findByActiveTrue()
            );

            return "apply-leave";
        }
    }
}
