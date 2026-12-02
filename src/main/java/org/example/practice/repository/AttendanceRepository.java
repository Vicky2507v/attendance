package org.example.practice.repository;


import org.example.practice.Entity.Attendance;
import org.example.practice.Entity.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByStudent_Id(Long studentId);

    List<Attendance> findByAttendanceDate(LocalDate attendanceDate);

    List<Attendance> findByAttendanceDateAndStudent_ClassRoom_Teacher_Id(LocalDate attendanceDate, int teacherId);

    List<Attendance> findByStudent_ClassRoom_Id(int classRoomId);

    boolean existsByStudent_IdAndAttendanceDate(Long studentId, LocalDate attendanceDate);

    List<Attendance> findByStatus(AttendanceStatus status);

    // total present/absent day
    long countByStudent_IdAndStatus(Long studentId, AttendanceStatus status);

    // Monthly present/absent counts
    long countByStudent_IdAndStatusAndAttendanceDateBetween(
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

    List<Attendance> findByAttendanceDateBetween(LocalDate startDate, LocalDate endDate);

    List<Attendance> findByStudent_ClassRoom_Teacher_IdAndAttendanceDateBetween(
            int teacherId,
            LocalDate startDate,
            LocalDate endDate
    );

    @Query("""
            SELECT a.student.id, a.status, COUNT(a)
            FROM Attendance a
            WHERE a.student.classRoom.id = :classRoomId
              AND a.attendanceDate BETWEEN :startDate AND :endDate
            GROUP BY a.student.id, a.status
            """)
    List<Object[]> countStatusByClassRoomAndDateRange(
            @Param("classRoomId") int classRoomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}