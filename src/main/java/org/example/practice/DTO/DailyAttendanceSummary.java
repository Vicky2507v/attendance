package org.example.practice.DTO;

import java.time.LocalDate;

public record DailyAttendanceSummary(
        LocalDate date,
        long totalRecords,
        long presentCount,
        long absentCount,
        double attendancePercentage
) {
}
