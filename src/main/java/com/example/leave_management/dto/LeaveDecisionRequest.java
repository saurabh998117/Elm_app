package com.example.leave_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LeaveDecisionRequest {

    @NotBlank(message = "Please enter remarks")
    @Size(max = 500, message = "Remarks cannot exceed 500 characters")
    private String remarks;

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
