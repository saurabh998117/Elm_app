package com.example.leave_management.service;

import com.example.leave_management.entity.Employee;
import com.example.leave_management.entity.LeaveRequest;
import com.example.leave_management.entity.LeaveStatus;
import com.example.leave_management.repository.EmployeeRepository;
import com.example.leave_management.repository.LeaveRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class ManagerService {

    private static final List<LeaveStatus> HISTORY_STATUSES =
            List.of(LeaveStatus.APPROVED, LeaveStatus.REJECTED);

    private final EmployeeRepository employeeRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    public ManagerService(
            EmployeeRepository employeeRepository,
            LeaveRequestRepository leaveRequestRepository) {
        this.employeeRepository = employeeRepository;
        this.leaveRequestRepository = leaveRequestRepository;
    }

    @Transactional(readOnly = true)
    public long countAssignedEmployees(Long managerId) {
        return employeeRepository.countByManager_Id(managerId);
    }

    @Transactional(readOnly = true)
    public Map<LeaveStatus, Long> countLeaveRequestsByStatus(Long managerId) {
        Map<LeaveStatus, Long> counts = new EnumMap<>(LeaveStatus.class);
        for (LeaveStatus status : LeaveStatus.values()) {
            counts.put(
                    status,
                    leaveRequestRepository.countByEmployee_Manager_IdAndStatus(
                            managerId, status)
            );
        }
        return counts;
    }

    @Transactional(readOnly = true)
    public List<Employee> getAssignedEmployees(Long managerId) {
        return employeeRepository.findByManager_Id(managerId);
    }

    @Transactional(readOnly = true)
    public List<LeaveRequest> getLeaveRequests(Long managerId, LeaveStatus status) {
        if (status == null) {
            return leaveRequestRepository.findAllForManager(managerId);
        }
        return leaveRequestRepository.findAllForManagerByStatus(managerId, status);
    }

    @Transactional(readOnly = true)
    public List<LeaveRequest> getApprovalHistory(Long managerId) {
        return leaveRequestRepository.findHistoryForManager(managerId, HISTORY_STATUSES);
    }

    @Transactional
    public LeaveRequest decideLeaveRequest(
            Long managerId,
            Long leaveRequestId,
            LeaveStatus decision,
            String remarks) {

        if (decision != LeaveStatus.APPROVED && decision != LeaveStatus.REJECTED) {
            throw new IllegalArgumentException("Decision must be APPROVED or REJECTED");
        }

        if (remarks == null || remarks.isBlank()) {
            throw new IllegalArgumentException("Please enter remarks");
        }

        LeaveRequest leaveRequest = leaveRequestRepository
                .findByIdWithEmployeeAndManager(leaveRequestId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Leave request not found"));

        assertAssignedToManager(leaveRequest, managerId);

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalArgumentException(
                    "This leave request has already been processed");
        }

        leaveRequest.setStatus(decision);
        leaveRequest.setManagerRemarks(remarks.trim());

        return leaveRequestRepository.save(leaveRequest);
    }

    private void assertAssignedToManager(LeaveRequest leaveRequest, Long managerId) {
        Employee employee = leaveRequest.getEmployee();
        Employee assignedManager = employee != null ? employee.getManager() : null;

        if (assignedManager == null || assignedManager.getId() == null
                || !assignedManager.getId().equals(managerId)) {
            throw new IllegalArgumentException(
                    "You are not authorized to process this leave request");
        }
    }
}
