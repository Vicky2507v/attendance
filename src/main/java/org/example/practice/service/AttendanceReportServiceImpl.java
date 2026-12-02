package org.example.practice.service;

import org.example.practice.DTO.ClassAttendanceSummary;
import org.example.practice.DTO.DailyAttendanceSummary;
import org.example.practice.DTO.MonthlyAttendanceSummary;
import org.example.practice.DTO.StudentAttendanceReport;
import org.example.practice.Entity.AppUser;
import org.example.practice.Entity.Attendance;
import org.example.practice.Entity.AttendanceStatus;
import org.example.practice.Entity.ClassRoom;
import org.example.practice.Entity.Role;
import org.example.practice.Entity.Student;
import org.example.practice.exception.ResourceNotFoundException;
import org.example.practice.repository.AttendanceRepository;
import org.example.practice.repository.ClassRoomRepository;
import org.example.practice.repository.StudentRepository;
import org.example.practice.security.AccessControlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class AttendanceReportServiceImpl implements AttendanceReportService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClassRoomRepository classRoomRepository;

    @Autowired
    private AccessControlService accessControlService;

    @Override
    public long getTotalPresentDaysByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with id: " + studentId);
        }

        return attendanceRepository.countByStudent_IdAndStatus(
                studentId,
                AttendanceStatus.PRESENT
        );
    }

    @Override
    public long getTotalAbsentDaysByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with id: " + studentId);
        }

        return attendanceRepository.countByStudent_IdAndStatus(
                studentId,
                AttendanceStatus.ABSENT
        );
    }

    @Override
    public double getAttendancePercentageByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with id: " + studentId);
        }

        long presentDays = attendanceRepository.countByStudent_IdAndStatus(
                studentId,
                AttendanceStatus.PRESENT
        );

        long totalDays = attendanceRepository.countByStudent_Id(studentId);
        return calculatePercentage(presentDays, totalDays);
    }

    @Override
    public StudentAttendanceReport getMonthlyAttendanceReport(Long studentId, int year, int month) {
        YearMonth yearMonth = parseYearMonth(year, month);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found with id: " + studentId));

        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        long presentDays = attendanceRepository
                .countByStudent_IdAndStatusAndAttendanceDateBetween(
                        studentId,
                        AttendanceStatus.PRESENT,
                        startDate,
                        endDate
                );

        long absentDays = attendanceRepository
                .countByStudent_IdAndStatusAndAttendanceDateBetween(
                        studentId,
                        AttendanceStatus.ABSENT,
                        startDate,
                        endDate
                );

        long totalDays = presentDays + absentDays;
        double percentage = calculatePercentage(presentDays, totalDays);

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
        YearMonth yearMonth = parseYearMonth(year, month);

        if (!classRoomRepository.existsById(classRoomId)) {
            throw new ResourceNotFoundException("ClassRoom not found with id: " + classRoomId);
        }

        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<Student> students = studentRepository.findByClassRoom_Id(classRoomId);
        List<Object[]> counts = attendanceRepository.countStatusByClassRoomAndDateRange(
                classRoomId,
                startDate,
                endDate
        );

        Map<Long, long[]> countsByStudent = new HashMap<>();
        for (Object[] row : counts) {
            Long studentId = (Long) row[0];
            AttendanceStatus status = (AttendanceStatus) row[1];
            long count = ((Number) row[2]).longValue();
            long[] pair = countsByStudent.computeIfAbsent(studentId, k -> new long[2]);
            if (status == AttendanceStatus.PRESENT) {
                pair[0] += count;
            } else if (status == AttendanceStatus.ABSENT) {
                pair[1] += count;
            }
        }

        List<StudentAttendanceReport> reports = new ArrayList<>(students.size());
        for (Student student : students) {
            long[] pair = countsByStudent.getOrDefault(student.getId(), new long[]{0L, 0L});
            long presentDays = pair[0];
            long absentDays = pair[1];
            long totalDays = presentDays + absentDays;
            reports.add(new StudentAttendanceReport(
                    student.getId(),
                    student.getName(),
                    presentDays,
                    absentDays,
                    totalDays,
                    calculatePercentage(presentDays, totalDays)
            ));
        }

        return reports;
    }

    @Override
    public DailyAttendanceSummary getDailyAttendanceSummary(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date is required");
        }
        AppUser currentUser = accessControlService.getCurrentUser();
        List<Attendance> records = getScopedAttendanceForDate(currentUser, date);

        long presentCount = records.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                .count();
        long absentCount = records.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.ABSENT)
                .count();
        long totalRecords = presentCount + absentCount;

        return new DailyAttendanceSummary(
                date,
                totalRecords,
                presentCount,
                absentCount,
                calculatePercentage(presentCount, totalRecords)
        );
    }

    @Override
    public MonthlyAttendanceSummary getMonthlyAttendanceSummary(int year, int month) {
        YearMonth yearMonth = parseYearMonth(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        AppUser currentUser = accessControlService.getCurrentUser();
        List<Attendance> records = getScopedAttendanceForRange(currentUser, startDate, endDate);

        long presentCount = records.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                .count();
        long absentCount = records.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.ABSENT)
                .count();
        long totalRecords = presentCount + absentCount;

        return new MonthlyAttendanceSummary(
                year,
                month,
                totalRecords,
                presentCount,
                absentCount,
                calculatePercentage(presentCount, totalRecords)
        );
    }

    @Override
    public ClassAttendanceSummary getClassAttendanceSummary(int classRoomId, int year, int month) {
        YearMonth yearMonth = parseYearMonth(year, month);
        ClassRoom classRoom = classRoomRepository.findById(classRoomId)
                .orElseThrow(() -> new ResourceNotFoundException("ClassRoom not found with id: " + classRoomId));

        List<StudentAttendanceReport> studentReports = getClassAttendanceReport(
                classRoomId,
                yearMonth.getYear(),
                yearMonth.getMonthValue()
        );

        long presentCount = studentReports.stream().mapToLong(StudentAttendanceReport::presentDays).sum();
        long absentCount = studentReports.stream().mapToLong(StudentAttendanceReport::absentDays).sum();
        long totalRecords = presentCount + absentCount;

        return new ClassAttendanceSummary(
                classRoom.getId(),
                classRoom.getClassName(),
                classRoom.getSectionName(),
                year,
                month,
                studentReports.size(),
                totalRecords,
                presentCount,
                absentCount,
                calculatePercentage(presentCount, totalRecords),
                studentReports
        );
    }

    @Override
    public double getMyAttendancePercentage() {
        Long studentId = requireLinkedStudentId();
        return getAttendancePercentageByStudent(studentId);
    }

    @Override
    public StudentAttendanceReport getMyMonthlyAttendanceReport(int year, int month) {
        Long studentId = requireLinkedStudentId();
        return getMonthlyAttendanceReport(studentId, year, month);
    }

    private Long requireLinkedStudentId() {
        AppUser user = accessControlService.getCurrentUser();
        if (user.getStudent() == null) {
            throw new ResourceNotFoundException("No student profile is linked to the current user");
        }
        return user.getStudent().getId();
    }

    private List<Attendance> getScopedAttendanceForDate(AppUser user, LocalDate date) {
        if (user.getRole() == Role.ADMIN) {
            return attendanceRepository.findByAttendanceDate(date);
        }
        if (user.getRole() == Role.TEACHER) {
            if (user.getTeacher() == null) {
                throw new AccessDeniedException("Teacher profile is not linked to this account");
            }
            return attendanceRepository.findByAttendanceDateAndStudent_ClassRoom_Teacher_Id(
                    date,
                    user.getTeacher().getId()
            );
        }
        throw new AccessDeniedException("Access denied");
    }

    private List<Attendance> getScopedAttendanceForRange(AppUser user, LocalDate startDate, LocalDate endDate) {
        if (user.getRole() == Role.ADMIN) {
            return attendanceRepository.findByAttendanceDateBetween(startDate, endDate);
        }
        if (user.getRole() == Role.TEACHER) {
            if (user.getTeacher() == null) {
                throw new AccessDeniedException("Teacher profile is not linked to this account");
            }
            return attendanceRepository.findByStudent_ClassRoom_Teacher_IdAndAttendanceDateBetween(
                    user.getTeacher().getId(),
                    startDate,
                    endDate
            );
        }
        throw new AccessDeniedException("Access denied");
    }

    private YearMonth parseYearMonth(int year, int month) {
        if (year < 2000 || year > 2100) {
            throw new IllegalArgumentException("Year must be between 2000 and 2100");
        }
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }
        return YearMonth.of(year, month);
    }

    private double calculatePercentage(long presentDays, long totalDays) {
        if (totalDays <= 0) {
            return 0.0;
        }
        return Math.round((presentDays * 10000.0) / totalDays) / 100.0;
    }
}
