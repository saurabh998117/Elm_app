package com.example.leave_management.controller;

import com.example.leave_management.entity.*;
import com.example.leave_management.repository.*;
import com.example.leave_management.dto.AdminEmployeeForm;
import com.example.leave_management.dto.DepartmentForm;
import com.example.leave_management.dto.LeaveTypeForm;
import com.example.leave_management.service.AdminManagementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class AdminControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    @Autowired
    private LeaveTypeRepository leaveTypeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private AdminManagementService adminManagementService;

    @BeforeEach
    void clearDatabase() {
        leaveRequestRepository.deleteAll();
        employeeRepository.findAll().forEach(employee -> {
            employee.setManager(null);
            employeeRepository.save(employee);
        });
        userRepository.deleteAll();
        employeeRepository.deleteAll();
        leaveTypeRepository.deleteAll();
        departmentRepository.deleteAll();
    }

    @Test
    void adminCanSignInAndRenderManagementPages() throws Exception {
        User admin = saveUser(Role.ADMIN, "admin", "secret", "Administrator");
        User manager = saveUser(Role.MANAGER, "manager", "secret", "Manager One");
        User employee = saveUser(Role.EMPLOYEE, "employee", "secret", "Employee One");
        employee.getEmployee().setManager(manager.getEmployee());
        employeeRepository.save(employee.getEmployee());

        Department department = new Department();
        department.setName("Engineering");
        department.setDescription("Product engineering");
        departmentRepository.save(department);

        LeaveType leaveType = new LeaveType();
        leaveType.setName("Casual");
        leaveType.setDescription("Casual leave");
        leaveType.setMaxDays(10);
        leaveTypeRepository.save(leaveType);

        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setEmployee(employee.getEmployee());
        leaveRequest.setLeaveType(leaveType);
        leaveRequest.setStartDate(LocalDate.now().plusDays(1));
        leaveRequest.setEndDate(LocalDate.now().plusDays(2));
        leaveRequest.setReason("Personal");
        leaveRequest.setStatus(LeaveStatus.PENDING);
        leaveRequestRepository.save(leaveRequest);

        MvcResult login = mockMvc.perform(post("/admin/login")
                        .param("username", admin.getUsername())
                        .param("password", "secret"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"))
                .andExpect(request().sessionAttribute("userRole", "ADMIN"))
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

        mockMvc.perform(get("/admin").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Dashboard")))
                .andExpect(content().string(containsString("1")));
        mockMvc.perform(get("/admin/employees").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Employee One")));
        mockMvc.perform(get("/admin/employees/new").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Add employee")));
        mockMvc.perform(get("/admin/departments").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Engineering")));
        mockMvc.perform(get("/admin/departments/new").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Add department")));
        mockMvc.perform(get("/admin/leave-types").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Casual")));
        mockMvc.perform(get("/admin/leave-types/new").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Add leave type")));
        mockMvc.perform(get("/admin/leave-applications").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Employee One")));
        mockMvc.perform(get("/admin/leave-applications")
                        .param("status", "PENDING")
                        .param("employeeId", employee.getEmployee().getId().toString())
                        .param("leaveTypeId", leaveType.getId().toString())
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Employee One")));
        mockMvc.perform(get("/admin/leave-applications/{id}", leaveRequest.getId()).session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Personal")));
        mockMvc.perform(get("/admin/managers").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Manager One")))
                .andExpect(content().string(containsString("Employee One")));
    }

    @Test
    void createsEmployeeWithManagerAndDepartmentAndPreventsDeletingLeaveHistory() {
        User manager = saveUser(Role.MANAGER, "manager", "secret", "Manager One");

        DepartmentForm departmentForm = new DepartmentForm();
        departmentForm.setName("Engineering");
        departmentForm.setDescription("Product engineering");
        adminManagementService.createDepartment(departmentForm);

        LeaveTypeForm leaveTypeForm = new LeaveTypeForm();
        leaveTypeForm.setName("Casual");
        leaveTypeForm.setDescription("Casual leave");
        leaveTypeForm.setMaxDays(10);
        adminManagementService.createLeaveType(leaveTypeForm);

        AdminEmployeeForm employeeForm = new AdminEmployeeForm();
        employeeForm.setFullName("New Employee");
        employeeForm.setEmail("new.employee@example.test");
        employeeForm.setUsername("new-employee");
        employeeForm.setPassword("secret");
        employeeForm.setDepartment("Engineering");
        employeeForm.setDesignation("Developer");
        employeeForm.setJoiningDate(LocalDate.now());
        employeeForm.setManagerId(manager.getEmployee().getId());
        adminManagementService.createEmployee(employeeForm);

        User employeeAccount = userRepository.findByUsername("new-employee").orElseThrow();
        User savedEmployee = userRepository.findByEmployee_Id(
                employeeAccount.getEmployee().getId()).orElseThrow();
        assertEquals(Role.EMPLOYEE, savedEmployee.getRole());
        assertEquals("Engineering", savedEmployee.getEmployee().getDepartment());
        assertEquals(manager.getEmployee().getId(), savedEmployee.getEmployee().getManager().getId());

        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setEmployee(savedEmployee.getEmployee());
        leaveRequest.setLeaveType(leaveTypeRepository.findByNameIgnoreCase("Casual").orElseThrow());
        leaveRequest.setStartDate(LocalDate.now().plusDays(1));
        leaveRequest.setEndDate(LocalDate.now().plusDays(1));
        leaveRequest.setReason("Personal");
        leaveRequestRepository.save(leaveRequest);

        assertThrows(IllegalArgumentException.class,
                () -> adminManagementService.deleteEmployee(savedEmployee.getEmployee().getId()));
        assertTrue(userRepository.findByUsername("new-employee").isPresent());
    }

    @Test
    void rejectsNonAdminAndRedirectsUnauthenticatedRequests() throws Exception {
        saveUser(Role.EMPLOYEE, "employee", "secret", "Employee One");

        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));

        mockMvc.perform(post("/admin/login")
                        .param("username", "employee")
                        .param("password", "secret"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Invalid username or password")));
    }

    private User saveUser(Role role, String username, String password, String fullName) {
        Employee employee = new Employee();
        employee.setEmployeeCode("EMP-" + username.toUpperCase());
        employee.setFullName(fullName);
        employee.setEmail(username + "@example.test");
        employee.setJoiningDate(LocalDate.now());
        Employee savedEmployee = employeeRepository.save(employee);

        User user = new User();
        user.setEmployee(savedEmployee);
        user.setUsername(username);
        user.setPasswordHash(password);
        user.setRole(role);
        return userRepository.save(user);
    }
}
