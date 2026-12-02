package org.example.practice.DTO;

import java.util.List;

public record ClassAttendanceSummary(
        int classRoomId,
        String className,
        String sectionName,
        int year,
        int month,
        int totalStudents,
        long totalRecords,
        long presentCount,
        long absentCount,
        double attendancePercentage,
        List<StudentAttendanceReport> studentReports
) {
}
