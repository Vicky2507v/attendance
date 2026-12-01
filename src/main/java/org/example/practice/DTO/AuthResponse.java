
package org.example.practice.DTO;

import org.example.practice.Entity.Role;

public record AuthResponse(
        String message,
        String email,
        Role role,
        String token
) {
}
