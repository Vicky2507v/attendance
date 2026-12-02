package org.example.practice.DTO;

import org.example.practice.Entity.Role;

public record UserProfileResponse(
        Long id,
        String email,
        Role role,
        Long studentId,
        Integer teacherId
) {
}
