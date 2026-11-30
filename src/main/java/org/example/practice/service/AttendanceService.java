package org.example.practice.service;

import org.example.practice.DTO.AttendanceRequest;
import org.example.practice.Entity.Attendance;
import org.example.practice.Entity.AttendanceStatus;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {

    void markAttendance(AttendanceRequest request);
    void updateAttendance(Long id, AttendanceStatus status);
    Attendance getAttendanceById(Long id);
    List<Attendance> getAllAttendance();
    List<Attendance> getAttendanceByStudent(Long studentId);
    List<Attendance> getAttendanceByDate(LocalDate date);
    List<Attendance> getAttendanceByClass(int classRoomId);
    void deleteAttendance(Long id);
    List<Attendance> getTotalPresentDaysByStudent();
}