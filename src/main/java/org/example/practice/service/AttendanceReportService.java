package org.example.practice.service;

import org.example.practice.DTO.StudentAttendanceReport;

import java.util.List;

public interface AttendanceReportService {

    long getTotalPresentDaysByStudent(Long studentId);

    long getTotalAbsentDaysByStudent(Long studentId);

    double getAttendancePercentageByStudent(Long studentId);

    StudentAttendanceReport getMonthlyAttendanceReport(
            Long studentId,
            int year,
            int month
    );

    List<StudentAttendanceReport> getClassAttendanceReport(
            int classRoomId,
            int year,
            int month
    );


}