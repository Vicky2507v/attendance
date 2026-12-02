package org.example.practice.service;

import org.example.practice.DTO.ClassAttendanceSummary;
import org.example.practice.DTO.DailyAttendanceSummary;
import org.example.practice.DTO.MonthlyAttendanceSummary;
import org.example.practice.DTO.StudentAttendanceReport;

import java.time.LocalDate;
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

    DailyAttendanceSummary getDailyAttendanceSummary(LocalDate date);

    MonthlyAttendanceSummary getMonthlyAttendanceSummary(int year, int month);

    ClassAttendanceSummary getClassAttendanceSummary(int classRoomId, int year, int month);

    double getMyAttendancePercentage();

    StudentAttendanceReport getMyMonthlyAttendanceReport(int year, int month);
}
