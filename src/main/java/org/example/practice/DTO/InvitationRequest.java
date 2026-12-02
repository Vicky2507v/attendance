package org.example.practice.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.example.practice.Entity.Role;

public class InvitationRequest {

    @NotNull(message = "Role is required")
    private Role role;

    @Positive(message = "Student ID must be positive")
    private Long studentId;

    @Positive(message = "Teacher ID must be positive")
    private Integer teacherId;

    @Min(value = 1, message = "Expiration must be at least 1 hour")
    @Max(value = 720, message = "Expiration cannot exceed 720 hours")
    private Integer expiresInHours = 72;

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Integer getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Integer teacherId) {
        this.teacherId = teacherId;
    }

    public Integer getExpiresInHours() {
        return expiresInHours;
    }

    public void setExpiresInHours(Integer expiresInHours) {
        this.expiresInHours = expiresInHours;
    }
}
