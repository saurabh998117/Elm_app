package com.example.leave_management.service;

import com.example.leave_management.dto.AdminEmployeeForm;
import com.example.leave_management.dto.DepartmentForm;
import com.example.leave_management.dto.LeaveTypeForm;
import com.example.leave_management.entity.*;
import com.example.leave_management.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class AdminManagementService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final DepartmentRepository departmentRepository;

    public AdminManagementService(
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            LeaveRequestRepository leaveRequestRepository,
            LeaveTypeRepository leaveTypeRepository,
            DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.leaveTypeRepository = leaveTypeRepository;
        this.departmentRepository = departmentRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStats dashboardStats() {
        return new DashboardStats(
                userRepository.countByRole(Role.EMPLOYEE),
                userRepository.countByRole(Role.MANAGER),
                leaveRequestRepository.count(),
                leaveRequestRepository.countByStatus(LeaveStatus.PENDING),
                leaveRequestRepository.countByStatus(LeaveStatus.APPROVED),
                leaveRequestRepository.countByStatus(LeaveStatus.REJECTED));
    }

    @Transactional(readOnly = true)
    public List<User> employeeAccounts() {
        return sortedAccounts(Role.EMPLOYEE);
    }

    @Transactional(readOnly = true)
    public List<User> managerAccounts() {
        return sortedAccounts(Role.MANAGER);
    }

    @Transactional(readOnly = true)
    public User employeeAccount(Long employeeId) {
        return userRepository.findByEmployee_Id(employeeId)
                .filter(user -> user.getRole() == Role.EMPLOYEE)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
    }

    @Transactional
    public void createEmployee(AdminEmployeeForm form) {
        if (form.getPassword() == null || form.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required for a new employee");
        }
        if (employeeRepository.existsByEmail(form.getEmail().trim())) {
            throw new IllegalArgumentException("Email is already registered");
        }
        if (userRepository.existsByUsername(form.getUsername().trim())) {
            throw new IllegalArgumentException("Username is already taken");
        }

        Employee employee = new Employee();
        employee.setEmployeeCode("EMP-" + java.util.UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase());
        updateEmployeeDetails(employee, form, null);
        Employee savedEmployee = employeeRepository.save(employee);

        User user = new User();
        user.setEmployee(savedEmployee);
        user.setUsername(form.getUsername().trim());
        user.setPasswordHash(form.getPassword());
        user.setRole(Role.EMPLOYEE);
        userRepository.save(user);
    }

    @Transactional
    public void updateEmployee(Long employeeId, AdminEmployeeForm form) {
        User user = employeeAccount(employeeId);
        Employee employee = user.getEmployee();

        employeeRepository.findByEmail(form.getEmail().trim())
                .filter(existing -> !existing.getId().equals(employeeId))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Email is already registered");
                });
        userRepository.findByUsername(form.getUsername().trim())
                .filter(existing -> !existing.getId().equals(user.getId()))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Username is already taken");
                });

        updateEmployeeDetails(employee, form, employeeId);
        user.setUsername(form.getUsername().trim());
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            user.setPasswordHash(form.getPassword());
        }
        employeeRepository.save(employee);
        userRepository.save(user);
    }

    @Transactional
    public void assignManager(Long employeeId, Long managerId) {
        User user = employeeAccount(employeeId);
        Employee employee = user.getEmployee();
        employee.setManager(resolveManager(managerId, employeeId));
        employeeRepository.save(employee);
    }

    @Transactional
    public void deleteEmployee(Long employeeId) {
        User user = employeeAccount(employeeId);
        if (leaveRequestRepository.existsByEmployee_Id(employeeId)) {
            throw new IllegalArgumentException("Employee has leave history and cannot be deleted");
        }
        if (employeeRepository.existsByManager_Id(employeeId)) {
            throw new IllegalArgumentException("Reassign this employee's reports before deleting");
        }
        userRepository.delete(user);
        employeeRepository.delete(user.getEmployee());
    }

    @Transactional(readOnly = true)
    public List<Department> departments() {
        return departmentRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Department> activeDepartments() {
        return departmentRepository.findByActiveTrueOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Department department(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found"));
    }

    @Transactional
    public void createDepartment(DepartmentForm form) {
        String name = form.getName().trim();
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Department name already exists");
        }
        Department department = new Department();
        department.setName(name);
        department.setDescription(trimToNull(form.getDescription()));
        department.setActive(true);
        departmentRepository.save(department);
    }

    @Transactional
    public void updateDepartment(Long id, DepartmentForm form) {
        Department department = department(id);
        String oldName = department.getName();
        String newName = form.getName().trim();
        departmentRepository.findByNameIgnoreCase(newName)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Department name already exists");
                });

        if (!oldName.equals(newName)) {
            employeeRepository.renameDepartment(oldName, newName);
        }
        department.setName(newName);
        department.setDescription(trimToNull(form.getDescription()));
        departmentRepository.save(department);
    }

    @Transactional
    public void toggleDepartment(Long id) {
        Department department = department(id);
        department.setActive(!department.isActive());
        departmentRepository.save(department);
    }

    @Transactional
    public void deleteDepartment(Long id) {
        Department department = department(id);
        if (employeeRepository.existsByDepartmentIgnoreCase(department.getName())) {
            throw new IllegalArgumentException("Reassign employees before deleting this department");
        }
        departmentRepository.delete(department);
    }

    @Transactional(readOnly = true)
    public List<LeaveType> leaveTypes() {
        return leaveTypeRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public LeaveType leaveType(Long id) {
        return leaveTypeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Leave type not found"));
    }

    @Transactional
    public void createLeaveType(LeaveTypeForm form) {
        String name = form.getName().trim();
        if (leaveTypeRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Leave type name already exists");
        }
        LeaveType leaveType = new LeaveType();
        applyLeaveTypeForm(leaveType, form);
        leaveTypeRepository.save(leaveType);
    }

    @Transactional
    public void updateLeaveType(Long id, LeaveTypeForm form) {
        LeaveType leaveType = leaveType(id);
        String name = form.getName().trim();
        leaveTypeRepository.findByNameIgnoreCase(name)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Leave type name already exists");
                });
        applyLeaveTypeForm(leaveType, form);
        leaveTypeRepository.save(leaveType);
    }

    @Transactional
    public void toggleLeaveType(Long id) {
        LeaveType leaveType = leaveType(id);
        leaveType.setActive(!leaveType.isActive());
        leaveTypeRepository.save(leaveType);
    }

    @Transactional(readOnly = true)
    public List<LeaveRequest> leaveRequests(LeaveStatus status, Long employeeId, Long leaveTypeId) {
        return leaveRequestRepository.search(status, employeeId, leaveTypeId);
    }

    @Transactional(readOnly = true)
    public LeaveRequest leaveRequest(Long id) {
        return leaveRequestRepository.findDetailedById(id)
                .orElseThrow(() -> new IllegalArgumentException("Leave application not found"));
    }

    private List<User> sortedAccounts(Role role) {
        return userRepository.findByRole(role).stream()
                .sorted(Comparator.comparing(
                        user -> user.getEmployee().getFullName(),
                        String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private void updateEmployeeDetails(Employee employee, AdminEmployeeForm form, Long currentEmployeeId) {
        employee.setFullName(form.getFullName().trim());
        employee.setEmail(form.getEmail().trim());
        employee.setDepartment(resolveDepartment(form.getDepartment()));
        employee.setDesignation(trimToNull(form.getDesignation()));
        employee.setJoiningDate(form.getJoiningDate());
        employee.setManager(resolveManager(form.getManagerId(), currentEmployeeId));
    }

    private String resolveDepartment(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        return departmentRepository.findByNameIgnoreCase(name.trim())
                .filter(Department::isActive)
                .map(Department::getName)
                .orElseThrow(() -> new IllegalArgumentException("Select an active department"));
    }

    private Employee resolveManager(Long managerId, Long employeeId) {
        if (managerId == null) {
            return null;
        }
        if (managerId.equals(employeeId)) {
            throw new IllegalArgumentException("An employee cannot be their own manager");
        }
        User manager = userRepository.findByEmployee_Id(managerId)
                .filter(user -> user.getRole() == Role.MANAGER)
                .orElseThrow(() -> new IllegalArgumentException("Select a valid manager"));
        return manager.getEmployee();
    }

    private void applyLeaveTypeForm(LeaveType leaveType, LeaveTypeForm form) {
        leaveType.setName(form.getName().trim());
        leaveType.setDescription(trimToNull(form.getDescription()));
        leaveType.setMaxDays(form.getMaxDays());
        leaveType.setActive(form.isActive());
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public record DashboardStats(
            long employees,
            long managers,
            long leaveApplications,
            long pendingLeaves,
            long approvedLeaves,
            long rejectedLeaves) {
    }
}
