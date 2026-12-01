package org.example.practice.DTO;

public record StudentAttendanceReport(
        Long studentId,
        String studentName,
        long presentDays,
        long absentDays,
        long totalDays,
        double attendancePercentage
) {

}
