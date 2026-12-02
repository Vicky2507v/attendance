package org.example.practice.DTO;

public record StudentProfileResponse(
        Long id,
        String name,
        String email,
        Integer classRoomId,
        String className,
        String sectionName,
        String classTeacherName
) {
}
