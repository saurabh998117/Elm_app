
package com.example.leave_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class LeaveApplicationRequest {

    @NotNull(message = "Please select a leave type")
    private Long leaveTypeId;

    @NotNull(message = "Please select a start date")
    private LocalDate startDate;

    @NotNull(message = "Please select an end date")
    private LocalDate endDate;

    @NotBlank(message = "Please enter a reason")
    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;

    public Long getLeaveTypeId() {
        return leaveTypeId;
    }

    public void setLeaveTypeId(Long leaveTypeId) {
        this.leaveTypeId = leaveTypeId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
