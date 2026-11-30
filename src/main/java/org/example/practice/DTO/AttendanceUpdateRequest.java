package org.example.practice.DTO;

import org.example.practice.Entity.AttendanceStatus;

public class AttendanceUpdateRequest {

    private AttendanceStatus status;

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

}