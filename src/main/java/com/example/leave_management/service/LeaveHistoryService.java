
package com.example.leave_management.service;

import com.example.leave_management.entity.LeaveRequest;
import com.example.leave_management.repository.LeaveRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LeaveHistoryService {

    private final LeaveRequestRepository leaveRequestRepository;

    public LeaveHistoryService(LeaveRequestRepository leaveRequestRepository) {
        this.leaveRequestRepository = leaveRequestRepository;
    }

    @Transactional(readOnly = true)
    public List<LeaveRequest> getEmployeeLeaveHistory(Long employeeId) {
        return leaveRequestRepository
                .findByEmployee_IdOrderByAppliedAtDesc(employeeId);
    }
}
