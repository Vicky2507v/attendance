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

    List<Attendance> findPresentDay(AttendanceStatus status);

}