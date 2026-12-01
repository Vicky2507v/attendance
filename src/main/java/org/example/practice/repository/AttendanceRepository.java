package org.example.practice.repository;


import org.example.practice.Entity.Attendance;
import org.example.practice.Entity.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByStudent_Id(Long studentId);

    List<Attendance> findByAttendanceDate(LocalDate attendanceDate);

    List<Attendance> findByStudent_ClassRoom_Id(int classRoomId);

    boolean existsByStudent_IdAndAttendanceDate(Integer studentId, LocalDate attendanceDate);

    List<Attendance> findByStatus(AttendanceStatus status);

    // total present day
    long countByStudent_IdAndStatus(Long studentId, AttendanceStatus status);

    // total absent day
    long countByStudent(Long studentId);

    // Monthly present/absent counts
    long  countByStudent_IdAndStatusAndAttendanceDateBetween(
            Long studentId,
            AttendanceStatus status,
            LocalDate startDate,
            LocalDate endDate
    );

    // Monthly total records
    long countByStudent_IdAndAttendanceDateBetween(
            Long studentId,
            LocalDate startDate,
            LocalDate endDate
    );

    long countByStudent_Id(Long studentId);
}