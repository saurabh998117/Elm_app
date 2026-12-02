package com.example.leave_management.service;

import com.example.leave_management.entity.Employee;
import com.example.leave_management.entity.LeaveRequest;
import com.example.leave_management.entity.LeaveStatus;
import com.example.leave_management.entity.LeaveType;
import com.example.leave_management.repository.EmployeeRepository;
import com.example.leave_management.repository.LeaveRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ManagerServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @InjectMocks
    private ManagerService managerService;

    private Employee manager;
    private Employee assignedEmployee;
    private Employee otherEmployee;
    private LeaveRequest pendingRequest;

    @BeforeEach
    void setUp() {
        manager = employee(1L, "Manager One");
        Employee otherManager = employee(2L, "Manager Two");

        assignedEmployee = employee(11L, "Assigned Emp");
        assignedEmployee.setManager(manager);

        otherEmployee = employee(22L, "Other Emp");
        otherEmployee.setManager(otherManager);

        pendingRequest = leaveRequest(100L, assignedEmployee, LeaveStatus.PENDING);
    }

    @Test
    void dashboardCountsUseAssignedEmployeesOnly() {
        when(employeeRepository.countByManager_Id(1L)).thenReturn(3L);
        when(leaveRequestRepository.countByEmployee_Manager_IdAndStatus(1L, LeaveStatus.PENDING))
                .thenReturn(4L);
        when(leaveRequestRepository.countByEmployee_Manager_IdAndStatus(1L, LeaveStatus.APPROVED))
                .thenReturn(2L);
        when(leaveRequestRepository.countByEmployee_Manager_IdAndStatus(1L, LeaveStatus.REJECTED))
                .thenReturn(1L);

        assertEquals(3L, managerService.countAssignedEmployees(1L));

        Map<LeaveStatus, Long> counts = managerService.countLeaveRequestsByStatus(1L);
        assertEquals(4L, counts.get(LeaveStatus.PENDING));
        assertEquals(2L, counts.get(LeaveStatus.APPROVED));
        assertEquals(1L, counts.get(LeaveStatus.REJECTED));
    }

    @Test
    void assignedEmployeesAreScopedToLoggedInManager() {
        when(employeeRepository.findByManager_Id(1L)).thenReturn(List.of(assignedEmployee));

        List<Employee> employees = managerService.getAssignedEmployees(1L);

        assertEquals(1, employees.size());
        assertEquals(11L, employees.get(0).getId());
        verify(employeeRepository).findByManager_Id(1L);
    }

    @Test
    void leaveRequestsAreScopedToLoggedInManager() {
        when(leaveRequestRepository.findAllForManager(1L)).thenReturn(List.of(pendingRequest));

        List<LeaveRequest> requests = managerService.getLeaveRequests(1L, null);

        assertEquals(1, requests.size());
        verify(leaveRequestRepository).findAllForManager(1L);
        verify(leaveRequestRepository, never()).findAllForManagerByStatus(any(), any());
    }

    @Test
    void pendingRequestCanBeApprovedWithRemarks() {
        when(leaveRequestRepository.findByIdWithEmployeeAndManager(100L))
                .thenReturn(Optional.of(pendingRequest));
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequest updated = managerService.decideLeaveRequest(
                1L, 100L, LeaveStatus.APPROVED, "Approved for planned leave");

        assertEquals(LeaveStatus.APPROVED, updated.getStatus());
        assertEquals("Approved for planned leave", updated.getManagerRemarks());
        verify(leaveRequestRepository).save(pendingRequest);
    }

    @Test
    void pendingRequestCanBeRejectedWithRemarks() {
        when(leaveRequestRepository.findByIdWithEmployeeAndManager(100L))
                .thenReturn(Optional.of(pendingRequest));
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequest updated = managerService.decideLeaveRequest(
                1L, 100L, LeaveStatus.REJECTED, "Team coverage needed");

        assertEquals(LeaveStatus.REJECTED, updated.getStatus());
        assertEquals("Team coverage needed", updated.getManagerRemarks());
    }

    @Test
    void alreadyProcessedRequestCannotBeDecidedAgain() {
        pendingRequest.setStatus(LeaveStatus.APPROVED);
        when(leaveRequestRepository.findByIdWithEmployeeAndManager(100L))
                .thenReturn(Optional.of(pendingRequest));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> managerService.decideLeaveRequest(
                        1L, 100L, LeaveStatus.REJECTED, "Too late")
        );

        assertEquals("This leave request has already been processed", ex.getMessage());
        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void anotherManagersEmployeeRequestCannotBeModified() {
        LeaveRequest foreignRequest = leaveRequest(200L, otherEmployee, LeaveStatus.PENDING);
        when(leaveRequestRepository.findByIdWithEmployeeAndManager(200L))
                .thenReturn(Optional.of(foreignRequest));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> managerService.decideLeaveRequest(
                        1L, 200L, LeaveStatus.APPROVED, "Should fail")
        );

        assertEquals("You are not authorized to process this leave request", ex.getMessage());
        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void approvalHistoryExcludesPendingRequests() {
        when(leaveRequestRepository.findHistoryForManager(
                eq(1L), eq(List.of(LeaveStatus.APPROVED, LeaveStatus.REJECTED))))
                .thenReturn(List.of(leaveRequest(101L, assignedEmployee, LeaveStatus.APPROVED)));

        List<LeaveRequest> history = managerService.getApprovalHistory(1L);

        assertEquals(1, history.size());
        assertEquals(LeaveStatus.APPROVED, history.get(0).getStatus());
    }

    private Employee employee(Long id, String name) {
        Employee employee = new Employee();
        employee.setId(id);
        employee.setFullName(name);
        employee.setEmployeeCode("EMP-" + id);
        employee.setDepartment("Engineering");
        employee.setDesignation("Staff");
        return employee;
    }

    private LeaveRequest leaveRequest(Long id, Employee employee, LeaveStatus status) {
        LeaveType type = new LeaveType();
        type.setId(1L);
        type.setName("Casual Leave");

        LeaveRequest request = new LeaveRequest();
        request.setId(id);
        request.setEmployee(employee);
        request.setLeaveType(type);
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setEndDate(LocalDate.now().plusDays(2));
        request.setReason("Personal");
        request.setStatus(status);
        return request;
    }
}
