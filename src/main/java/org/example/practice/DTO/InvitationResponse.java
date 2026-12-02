package org.example.practice.DTO;

import org.example.practice.Entity.Role;

import java.time.LocalDateTime;

public record InvitationResponse(
        String invitationCode,
        Role role,
        String email,
        Long studentId,
        Integer teacherId,
        LocalDateTime expiresAt
) {
}
