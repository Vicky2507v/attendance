package org.example.practice.controller;

import org.example.practice.DTO.AttendanceRequest;
import org.example.practice.DTO.AttendanceUpdateRequest;
import org.example.practice.Entity.Attendance;
import org.example.practice.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @PostMapping("/mark")
    public ResponseEntity<String> markAttendance(@RequestBody AttendanceRequest request) {

        attendanceService.markAttendance(request);

        return ResponseEntity.ok("Attendance marked successfully");
    }

    // UPDATE ATTENDANCE
    @PutMapping("/update/{id}")
    public ResponseEntity<String> updateAttendance(
            @PathVariable Long id,
            @RequestBody AttendanceUpdateRequest request) {

        attendanceService.updateAttendance(id, request.getStatus());

        return ResponseEntity.ok("Attendance updated successfully");
    }

    // GET ATTENDANCE BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Attendance> getAttendanceById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                attendanceService.getAttendanceById(id));
    }

    // GET ALL ATTENDANCE
    @GetMapping("/all")
    public ResponseEntity<List<Attendance>> getAllAttendance() {

        return ResponseEntity.ok(
                attendanceService.getAllAttendance());
    }

    // GET ATTENDANCE BY STUDENT
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Attendance>> getAttendanceByStudent(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                attendanceService.getAttendanceByStudent(studentId));
    }

    // GET ATTENDANCE BY DATE
    @GetMapping("/date")
    public ResponseEntity<List<Attendance>> getAttendanceByDate(
            @RequestParam LocalDate date) {

        return ResponseEntity.ok(
                attendanceService.getAttendanceByDate(date));
    }

    // GET ATTENDANCE BY CLASS
    @GetMapping("/class/{classRoomId}")
    public ResponseEntity<List<Attendance>> getAttendanceByClass(
            @PathVariable int classRoomId) {

        return ResponseEntity.ok(
                attendanceService.getAttendanceByClass(classRoomId));
    }

    // DELETE ATTENDANCE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAttendance(
            @PathVariable Long id) {

        attendanceService.deleteAttendance(id);

        return ResponseEntity.ok("Attendance deleted successfully");
    }



}