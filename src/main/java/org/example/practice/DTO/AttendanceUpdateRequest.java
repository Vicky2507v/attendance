package org.example.practice.DTO;

import jakarta.validation.constraints.NotNull;
import org.example.practice.Entity.AttendanceStatus;

public class AttendanceUpdateRequest {

    @NotNull(message = "Attendance status is required")
    private AttendanceStatus status;

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }
}
