package org.example.practice.DTO;

public record MonthlyAttendanceSummary(
        int year,
        int month,
        long totalRecords,
        long presentCount,
        long absentCount,
        double attendancePercentage
) {
}
