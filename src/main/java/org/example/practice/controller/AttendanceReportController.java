package org.example.practice.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.example.practice.DTO.ClassAttendanceSummary;
import org.example.practice.DTO.DailyAttendanceSummary;
import org.example.practice.DTO.MonthlyAttendanceSummary;
import org.example.practice.DTO.StudentAttendanceReport;
import org.example.practice.service.AttendanceReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports/attendance")
@Validated
public class AttendanceReportController {

    @Autowired
    private AttendanceReportService attendanceReportService;

    // 1. TOTAL PRESENT DAYS
    @PreAuthorize("hasRole('ADMIN') or @accessControlService.canAccessStudent(#studentId)")
    @GetMapping("/student/{studentId}/present-days")
    public ResponseEntity<Long> getTotalPresentDays(
            @PathVariable @Positive(message = "Student ID must be positive") Long studentId) {

        return ResponseEntity.ok(
                attendanceReportService.getTotalPresentDaysByStudent(studentId)
        );
    }

    // 2. TOTAL ABSENT DAYS
    @PreAuthorize("hasRole('ADMIN') or @accessControlService.canAccessStudent(#studentId)")
    @GetMapping("/student/{studentId}/absent-days")
    public ResponseEntity<Long> getTotalAbsentDays(
            @PathVariable @Positive(message = "Student ID must be positive") Long studentId) {

        return ResponseEntity.ok(
                attendanceReportService.getTotalAbsentDaysByStudent(studentId)
        );
    }

    // 3. ATTENDANCE PERCENTAGE
    @PreAuthorize("hasRole('ADMIN') or @accessControlService.canAccessStudent(#studentId)")
    @GetMapping("/student/{studentId}/percentage")
    public ResponseEntity<Double> getAttendancePercentage(
            @PathVariable @Positive(message = "Student ID must be positive") Long studentId) {

        return ResponseEntity.ok(
                attendanceReportService.getAttendancePercentageByStudent(studentId)
        );
    }

    // 4. MONTHLY ATTENDANCE REPORT
    @PreAuthorize("hasRole('ADMIN') or @accessControlService.canAccessStudent(#studentId)")
    @GetMapping("/student/{studentId}/monthly")
    public ResponseEntity<StudentAttendanceReport> getMonthlyAttendanceReport(
            @PathVariable @Positive(message = "Student ID must be positive") Long studentId,
            @RequestParam @Min(value = 2000, message = "Year must be at least 2000") @Max(value = 2100, message = "Year must be at most 2100") int year,
            @RequestParam @Min(value = 1, message = "Month must be between 1 and 12") @Max(value = 12, message = "Month must be between 1 and 12") int month) {

        return ResponseEntity.ok(
                attendanceReportService.getMonthlyAttendanceReport(
                        studentId, year, month)
        );
    }

    // 5. CLASS ATTENDANCE REPORT
    @PreAuthorize("hasRole('ADMIN') or @accessControlService.isTeacherAssignedToClass(#classRoomId)")
    @GetMapping("/class/{classRoomId}")
    public ResponseEntity<List<StudentAttendanceReport>> getClassAttendanceReport(
            @PathVariable @Positive(message = "ClassRoom ID must be positive") int classRoomId,
            @RequestParam @Min(value = 2000, message = "Year must be at least 2000") @Max(value = 2100, message = "Year must be at most 2100") int year,
            @RequestParam @Min(value = 1, message = "Month must be between 1 and 12") @Max(value = 12, message = "Month must be between 1 and 12") int month) {

        return ResponseEntity.ok(
                attendanceReportService.getClassAttendanceReport(
                        classRoomId, year, month)
        );
    }

    // 6. DAILY ATTENDANCE SUMMARY (ADMIN: school-wide, TEACHER: assigned classrooms)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @GetMapping("/daily")
    public ResponseEntity<DailyAttendanceSummary> getDailyAttendanceSummary(
            @RequestParam @NotNull(message = "Date is required") LocalDate date) {
        return ResponseEntity.ok(attendanceReportService.getDailyAttendanceSummary(date));
    }

    // 7. MONTHLY ATTENDANCE SUMMARY (ADMIN: school-wide, TEACHER: assigned classrooms)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @GetMapping("/monthly")
    public ResponseEntity<MonthlyAttendanceSummary> getMonthlyAttendanceSummary(
            @RequestParam @Min(value = 2000, message = "Year must be at least 2000") @Max(value = 2100, message = "Year must be at most 2100") int year,
            @RequestParam @Min(value = 1, message = "Month must be between 1 and 12") @Max(value = 12, message = "Month must be between 1 and 12") int month) {
        return ResponseEntity.ok(attendanceReportService.getMonthlyAttendanceSummary(year, month));
    }

    // 8. CLASS-WISE MONTHLY SUMMARY WITH STATISTICS
    @PreAuthorize("hasRole('ADMIN') or @accessControlService.isTeacherAssignedToClass(#classRoomId)")
    @GetMapping("/class/{classRoomId}/summary")
    public ResponseEntity<ClassAttendanceSummary> getClassAttendanceSummary(
            @PathVariable @Positive(message = "ClassRoom ID must be positive") int classRoomId,
            @RequestParam @Min(value = 2000, message = "Year must be at least 2000") @Max(value = 2100, message = "Year must be at most 2100") int year,
            @RequestParam @Min(value = 1, message = "Month must be between 1 and 12") @Max(value = 12, message = "Month must be between 1 and 12") int month) {
        return ResponseEntity.ok(attendanceReportService.getClassAttendanceSummary(classRoomId, year, month));
    }

    // 9. STUDENT SELF-SERVICE REPORT ENDPOINTS
    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/me/percentage")
    public ResponseEntity<Double> getMyAttendancePercentage() {
        return ResponseEntity.ok(attendanceReportService.getMyAttendancePercentage());
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/me/monthly")
    public ResponseEntity<StudentAttendanceReport> getMyMonthlyAttendanceReport(
            @RequestParam @Min(value = 2000, message = "Year must be at least 2000") @Max(value = 2100, message = "Year must be at most 2100") int year,
            @RequestParam @Min(value = 1, message = "Month must be between 1 and 12") @Max(value = 12, message = "Month must be between 1 and 12") int month) {
        return ResponseEntity.ok(attendanceReportService.getMyMonthlyAttendanceReport(year, month));
    }
}
