package org.example.practice.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.example.practice.DTO.AttendanceRequest;
import org.example.practice.DTO.AttendanceUpdateRequest;
import org.example.practice.Entity.Attendance;
import org.example.practice.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@Validated
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @PostMapping("/mark")
    public ResponseEntity<String> markAttendance(@Valid @RequestBody AttendanceRequest request) {

        attendanceService.markAttendance(request);

        return ResponseEntity.ok("Attendance marked successfully");
    }

    // UPDATE ATTENDANCE
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @PutMapping("/update/{id}")
    public ResponseEntity<String> updateAttendance(
            @PathVariable @Positive(message = "Attendance ID must be positive") Long id,
            @Valid @RequestBody AttendanceUpdateRequest request) {

        attendanceService.updateAttendance(id, request.getStatus());

        return ResponseEntity.ok("Attendance updated successfully");
    }

    // GET ATTENDANCE BY ID
    @PreAuthorize("hasRole('ADMIN') or @accessControlService.canAccessAttendance(#id)")
    @GetMapping("/{id}")
    public ResponseEntity<Attendance> getAttendanceById(
            @PathVariable @Positive(message = "Attendance ID must be positive") Long id) {

        return ResponseEntity.ok(
                attendanceService.getAttendanceById(id));
    }

    // GET ALL ATTENDANCE
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<Attendance>> getAllAttendance() {

        return ResponseEntity.ok(
                attendanceService.getAllAttendance());
    }

    // GET ATTENDANCE BY STUDENT
    @PreAuthorize("hasRole('ADMIN') or @accessControlService.canAccessStudent(#studentId)")
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Attendance>> getAttendanceByStudent(
            @PathVariable @Positive(message = "Student ID must be positive") Long studentId) {

        return ResponseEntity.ok(
                attendanceService.getAttendanceByStudent(studentId));
    }

    // GET ATTENDANCE BY DATE
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @GetMapping("/date")
    public ResponseEntity<List<Attendance>> getAttendanceByDate(
            @RequestParam @NotNull(message = "Date is required") LocalDate date) {

        return ResponseEntity.ok(
                attendanceService.getAttendanceByDate(date));
    }

    // GET ATTENDANCE BY CLASS
    @PreAuthorize("hasRole('ADMIN') or @accessControlService.isTeacherAssignedToClass(#classRoomId)")
    @GetMapping("/class/{classRoomId}")
    public ResponseEntity<List<Attendance>> getAttendanceByClass(
            @PathVariable @Positive(message = "ClassRoom ID must be positive") int classRoomId) {

        return ResponseEntity.ok(
                attendanceService.getAttendanceByClass(classRoomId));
    }

    // DELETE ATTENDANCE
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAttendance(
            @PathVariable @Positive(message = "Attendance ID must be positive") Long id) {

        attendanceService.deleteAttendance(id);

        return ResponseEntity.ok("Attendance deleted successfully");
    }

}
