package org.example.practice.service;

import org.example.practice.DTO.StudentAttendanceReport;
import org.example.practice.Entity.AttendanceStatus;
import org.example.practice.Entity.Student;
import org.example.practice.repository.AttendanceRepository;
import org.example.practice.repository.ClassRoomRepository;
import org.example.practice.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
public class AttendanceReportServiceImpl implements AttendanceReportService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClassRoomRepository classRoomRepository;

    @Override
    public long getTotalPresentDaysByStudent(Long studentId) {
        if (!studentRepository.existsById(Math.toIntExact(studentId))) {
            throw new RuntimeException("Student not found");
        }

        return attendanceRepository.countByStudent_IdAndStatus(
                studentId,
                AttendanceStatus.PRESENT
        );
    }

    @Override
    public long getTotalAbsentDaysByStudent(Long studentId) {
        if (!studentRepository.existsById(Math.toIntExact(studentId))) {
            throw new RuntimeException("Student not found");
        }

        return attendanceRepository.countByStudent_IdAndStatus(
                studentId,
                AttendanceStatus.ABSENT
        );
    }

    @Override
    public double getAttendancePercentageByStudent(Long studentId) {
        if (!studentRepository.existsById(Math.toIntExact(studentId))) {
            throw new RuntimeException("Student not found");
        }

        long presentDays =
                attendanceRepository.countByStudent_IdAndStatus(
                        studentId,
                        AttendanceStatus.PRESENT
                );

        long totalDays =
                attendanceRepository.countByStudent_Id(studentId);

        if (totalDays == 0) {
            return 0.0;
        }

        return Math.round(
                (presentDays * 10000.0) / totalDays
        ) / 100.0;
    }

    @Override
    public StudentAttendanceReport getMonthlyAttendanceReport(Long studentId, int year, int month) {
        Student student = studentRepository.findById(Math.toIntExact(studentId))
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        YearMonth yearMonth = YearMonth.of(year, month);

        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        long presentDays =
                attendanceRepository
                        .countByStudent_IdAndStatusAndAttendanceDateBetween(
                                studentId,
                                AttendanceStatus.PRESENT,
                                startDate,
                                endDate
                        );

        long absentDays =
                attendanceRepository
                        .countByStudent_IdAndStatusAndAttendanceDateBetween(
                                studentId,
                                AttendanceStatus.ABSENT,
                                startDate,
                                endDate
                        );

        long totalDays = presentDays + absentDays;

        double percentage = totalDays == 0
                ? 0.0
                : Math.round(
                (presentDays * 10000.0) / totalDays
        ) / 100.0;

        return new StudentAttendanceReport(
                student.getId(),
                student.getName(),
                presentDays,
                absentDays,
                totalDays,
                percentage
        );
    }

    @Override
    public List<StudentAttendanceReport> getClassAttendanceReport(int classRoomId, int year, int month) {
        if (!classRoomRepository.existsById(classRoomId)) {
            throw new RuntimeException("ClassRoom not found");
        }

        YearMonth yearMonth = YearMonth.of(year, month);

        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<Student> students =
                studentRepository.findByClassRoom_Id(classRoomId);

        List<StudentAttendanceReport> reports = new ArrayList<>();

        for (Student student : students) {

            Long studentId = student.getId();

            long presentDays =
                    attendanceRepository
                            .countByStudent_IdAndStatusAndAttendanceDateBetween(
                                    studentId,
                                    AttendanceStatus.PRESENT,
                                    startDate,
                                    endDate
                            );

            long absentDays =
                    attendanceRepository
                            .countByStudent_IdAndStatusAndAttendanceDateBetween(
                                    studentId,
                                    AttendanceStatus.ABSENT,
                                    startDate,
                                    endDate
                            );

            long totalDays = presentDays + absentDays;

            double percentage = totalDays == 0
                    ? 0.0
                    : Math.round(
                    (presentDays * 10000.0) / totalDays
            ) / 100.0;

            StudentAttendanceReport report =
                    new StudentAttendanceReport(
                            studentId,
                            student.getName(),
                            presentDays,
                            absentDays,
                            totalDays,
                            percentage
                    );

            reports.add(report);
        }

        return reports;
    }
}
