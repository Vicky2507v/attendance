package org.example.practice.DTO;

import java.util.List;

public record TeacherProfileResponse(
        int id,
        String name,
        String email,
        String phone,
        String subject,
        Integer experience,
        List<AssignedClassSummary> assignedClassRooms
) {
    public record AssignedClassSummary(
            int id,
            String className,
            String sectionName
    ) {
    }
}
