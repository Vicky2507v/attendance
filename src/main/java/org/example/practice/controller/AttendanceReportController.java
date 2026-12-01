package org.example.practice.controller;

import org.example.practice.DTO.StudentAttendanceReport;
import org.example.practice.service.AttendanceReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports/attendance")
public class AttendanceReportController {

    @Autowired
    private AttendanceReportService attendanceReportService;

    // 1. TOTAL PRESENT DAYS
    @GetMapping("/student/{studentId}/present-days")
    public ResponseEntity<Long> getTotalPresentDays(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                attendanceReportService.getTotalPresentDaysByStudent(studentId)
        );
    }


    // 2. TOTAL ABSENT DAYS
    @GetMapping("/student/{studentId}/absent-days")
    public ResponseEntity<Long> getTotalAbsentDays(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                attendanceReportService.getTotalAbsentDaysByStudent(studentId)
        );
    }

    // 3. ATTENDANCE PERCENTAGE
    @GetMapping("/student/{studentId}/percentage")
    public ResponseEntity<Double> getAttendancePercentage(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                attendanceReportService.getAttendancePercentageByStudent(studentId)
        );
    }

    // 4. MONTHLY ATTENDANCE REPORT
    @GetMapping("/student/{studentId}/monthly")
    public ResponseEntity<StudentAttendanceReport> getMonthlyAttendanceReport(
            @PathVariable Long studentId,
            @RequestParam int year,
            @RequestParam int month) {

        return ResponseEntity.ok(
                attendanceReportService.getMonthlyAttendanceReport(
                        studentId, year, month)
        );
    }


    // 5. CLASS ATTENDANCE REPORT
    @GetMapping("/class/{classRoomId}")
    public ResponseEntity<List<StudentAttendanceReport>> getClassAttendanceReport(
            @PathVariable int classRoomId,
            @RequestParam int year,
            @RequestParam int month) {

        return ResponseEntity.ok(
                attendanceReportService.getClassAttendanceReport(
                        classRoomId, year, month)
        );
    }

}