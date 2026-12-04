package com.example.leave_management.controller;

import com.example.leave_management.dto.AdminEmployeeForm;
import com.example.leave_management.dto.DepartmentForm;
import com.example.leave_management.dto.LeaveTypeForm;
import com.example.leave_management.entity.*;
import com.example.leave_management.service.AdminManagementService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminManagementService adminService;

    public AdminController(AdminManagementService adminService) {
        this.adminService = adminService;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("stats", adminService.dashboardStats());
        return "admin/dashboard";
    }

    @GetMapping("/employees")
    public String employees(Model model) {
        model.addAttribute("employees", adminService.employeeAccounts());
        model.addAttribute("managers", adminService.managerAccounts());
        return "admin/employees";
    }

    @GetMapping("/employees/new")
    public String newEmployee(Model model) {
        model.addAttribute("employeeForm", new AdminEmployeeForm());
        model.addAttribute("formAction", "/admin/employees");
        addEmployeeFormOptions(model);
        return "admin/employee-form";
    }

    @PostMapping("/employees")
    public String createEmployee(
            @Valid @ModelAttribute("employeeForm") AdminEmployeeForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        model.addAttribute("formAction", "/admin/employees");
        if (result.hasErrors()) {
            addEmployeeFormOptions(model);
            return "admin/employee-form";
        }
        try {
            adminService.createEmployee(form);
            redirectAttributes.addFlashAttribute("successMessage", "Employee created.");
            return "redirect:/admin/employees";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            addEmployeeFormOptions(model);
            return "admin/employee-form";
        }
    }

    @GetMapping("/employees/{id}/edit")
    public String editEmployee(@PathVariable Long id, Model model) {
        User user = adminService.employeeAccount(id);
        AdminEmployeeForm form = new AdminEmployeeForm();
        form.setFullName(user.getEmployee().getFullName());
        form.setEmail(user.getEmployee().getEmail());
        form.setUsername(user.getUsername());
        form.setDepartment(user.getEmployee().getDepartment());
        form.setDesignation(user.getEmployee().getDesignation());
        form.setJoiningDate(user.getEmployee().getJoiningDate());
        if (user.getEmployee().getManager() != null) {
            form.setManagerId(user.getEmployee().getManager().getId());
        }
        model.addAttribute("employeeForm", form);
        model.addAttribute("employeeId", id);
        model.addAttribute("formAction", "/admin/employees/" + id);
        addEmployeeFormOptions(model);
        return "admin/employee-form";
    }

    @PostMapping("/employees/{id}")
    public String updateEmployee(
            @PathVariable Long id,
            @Valid @ModelAttribute("employeeForm") AdminEmployeeForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        model.addAttribute("formAction", "/admin/departments");
        if (result.hasErrors()) {
            model.addAttribute("employeeId", id);
            model.addAttribute("formAction", "/admin/employees/" + id);
            addEmployeeFormOptions(model);
            return "admin/employee-form";
        }
        try {
            adminService.updateEmployee(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Employee updated.");
            return "redirect:/admin/employees";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("employeeId", id);
            model.addAttribute("formAction", "/admin/employees/" + id);
            model.addAttribute("errorMessage", exception.getMessage());
            addEmployeeFormOptions(model);
            return "admin/employee-form";
        }
    }

    @PostMapping("/employees/{id}/delete")
    public String deleteEmployee(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        try {
            adminService.deleteEmployee(id);
            redirectAttributes.addFlashAttribute("successMessage", "Employee deleted.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/admin/employees";
    }

    @GetMapping("/departments")
    public String departments(Model model) {
        model.addAttribute("departments", adminService.departments());
        return "admin/departments";
    }

    @GetMapping("/departments/new")
    public String newDepartment(Model model) {
        model.addAttribute("departmentForm", new DepartmentForm());
        model.addAttribute("formAction", "/admin/departments");
        return "admin/department-form";
    }

    @PostMapping("/departments")
    public String createDepartment(
            @Valid @ModelAttribute("departmentForm") DepartmentForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        model.addAttribute("formAction", "/admin/leave-types");
        if (result.hasErrors()) {
            return "admin/department-form";
        }
        try {
            adminService.createDepartment(form);
            redirectAttributes.addFlashAttribute("successMessage", "Department created.");
            return "redirect:/admin/departments";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            return "admin/department-form";
        }
    }

    @GetMapping("/departments/{id}/edit")
    public String editDepartment(@PathVariable Long id, Model model) {
        Department department = adminService.department(id);
        DepartmentForm form = new DepartmentForm();
        form.setName(department.getName());
        form.setDescription(department.getDescription());
        model.addAttribute("departmentForm", form);
        model.addAttribute("departmentId", id);
        model.addAttribute("formAction", "/admin/departments/" + id);
        return "admin/department-form";
    }

    @PostMapping("/departments/{id}")
    public String updateDepartment(
            @PathVariable Long id,
            @Valid @ModelAttribute("departmentForm") DepartmentForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("departmentId", id);
            model.addAttribute("formAction", "/admin/departments/" + id);
            return "admin/department-form";
        }
        try {
            adminService.updateDepartment(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Department updated.");
            return "redirect:/admin/departments";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("departmentId", id);
            model.addAttribute("formAction", "/admin/departments/" + id);
            model.addAttribute("errorMessage", exception.getMessage());
            return "admin/department-form";
        }
    }

    @PostMapping("/departments/{id}/toggle")
    public String toggleDepartment(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        adminService.toggleDepartment(id);
        redirectAttributes.addFlashAttribute("successMessage", "Department status updated.");
        return "redirect:/admin/departments";
    }

    @PostMapping("/departments/{id}/delete")
    public String deleteDepartment(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        try {
            adminService.deleteDepartment(id);
            redirectAttributes.addFlashAttribute("successMessage", "Department deleted.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/admin/departments";
    }

    @GetMapping("/leave-types")
    public String leaveTypes(Model model) {
        model.addAttribute("leaveTypes", adminService.leaveTypes());
        return "admin/leave-types";
    }

    @GetMapping("/leave-types/new")
    public String newLeaveType(Model model) {
        model.addAttribute("leaveTypeForm", new LeaveTypeForm());
        model.addAttribute("formAction", "/admin/leave-types");
        return "admin/leave-type-form";
    }

    @PostMapping("/leave-types")
    public String createLeaveType(
            @Valid @ModelAttribute("leaveTypeForm") LeaveTypeForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/leave-type-form";
        }
        try {
            adminService.createLeaveType(form);
            redirectAttributes.addFlashAttribute("successMessage", "Leave type created.");
            return "redirect:/admin/leave-types";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            return "admin/leave-type-form";
        }
    }

    @GetMapping("/leave-types/{id}/edit")
    public String editLeaveType(@PathVariable Long id, Model model) {
        LeaveType leaveType = adminService.leaveType(id);
        LeaveTypeForm form = new LeaveTypeForm();
        form.setName(leaveType.getName());
        form.setDescription(leaveType.getDescription());
        form.setMaxDays(leaveType.getMaxDays());
        form.setActive(leaveType.isActive());
        model.addAttribute("leaveTypeForm", form);
        model.addAttribute("leaveTypeId", id);
        model.addAttribute("formAction", "/admin/leave-types/" + id);
        return "admin/leave-type-form";
    }

    @PostMapping("/leave-types/{id}")
    public String updateLeaveType(
            @PathVariable Long id,
            @Valid @ModelAttribute("leaveTypeForm") LeaveTypeForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("leaveTypeId", id);
            model.addAttribute("formAction", "/admin/leave-types/" + id);
            return "admin/leave-type-form";
        }
        try {
            adminService.updateLeaveType(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Leave type updated.");
            return "redirect:/admin/leave-types";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("leaveTypeId", id);
            model.addAttribute("formAction", "/admin/leave-types/" + id);
            model.addAttribute("errorMessage", exception.getMessage());
            return "admin/leave-type-form";
        }
    }

    @PostMapping("/leave-types/{id}/toggle")
    public String toggleLeaveType(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        adminService.toggleLeaveType(id);
        redirectAttributes.addFlashAttribute("successMessage", "Leave type status updated.");
        return "redirect:/admin/leave-types";
    }

    @GetMapping("/leave-applications")
    public String leaveApplications(
            @RequestParam(required = false) LeaveStatus status,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Long leaveTypeId,
            Model model) {
        model.addAttribute("leaveApplications",
                adminService.leaveRequests(status, employeeId, leaveTypeId));
        model.addAttribute("statuses", LeaveStatus.values());
        model.addAttribute("employees", adminService.employeeAccounts());
        model.addAttribute("leaveTypes", adminService.leaveTypes());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedEmployeeId", employeeId);
        model.addAttribute("selectedLeaveTypeId", leaveTypeId);
        return "admin/leave-applications";
    }

    @GetMapping("/leave-applications/{id}")
    public String leaveApplicationDetails(@PathVariable Long id, Model model) {
        model.addAttribute("leaveApplication", adminService.leaveRequest(id));
        return "admin/leave-application-detail";
    }

    @GetMapping("/managers")
    public String managers(Model model) {
        List<User> managers = adminService.managerAccounts();
        List<User> employees = adminService.employeeAccounts();
        Map<Long, List<User>> reportsByManager = new LinkedHashMap<>();
        for (User manager : managers) {
            Long managerId = manager.getEmployee().getId();
            reportsByManager.put(managerId, employees.stream()
                    .filter(employee -> employee.getEmployee().getManager() != null)
                    .filter(employee -> managerId.equals(
                            employee.getEmployee().getManager().getId()))
                    .toList());
        }
        model.addAttribute("managers", managers);
        model.addAttribute("employees", employees);
        model.addAttribute("reportsByManager", reportsByManager);
        return "admin/managers";
    }

    @PostMapping("/managers/assign")
    public String assignManager(
            @RequestParam Long employeeId,
            @RequestParam(required = false) Long managerId,
            @RequestParam(defaultValue = "/admin/managers") String redirectTo,
            RedirectAttributes redirectAttributes) {
        try {
            adminService.assignManager(employeeId, managerId);
            redirectAttributes.addFlashAttribute("successMessage",
                    managerId == null ? "Manager unassigned." : "Manager assigned.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        String target = "/admin/employees".equals(redirectTo) ? "/admin/employees" : "/admin/managers";
        return "redirect:" + target;
    }

    private void addEmployeeFormOptions(Model model) {
        model.addAttribute("managers", adminService.managerAccounts());
        model.addAttribute("departments", adminService.activeDepartments());
    }
}
