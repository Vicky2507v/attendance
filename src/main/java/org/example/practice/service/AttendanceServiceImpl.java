package org.example.practice.service;

import org.example.practice.DTO.AttendanceRequest;
import org.example.practice.Entity.AppUser;
import org.example.practice.Entity.Attendance;
import org.example.practice.Entity.AttendanceStatus;
import org.example.practice.Entity.Role;
import org.example.practice.Entity.Student;
import org.example.practice.Entity.Teacher;
import org.example.practice.exception.DuplicateResourceException;
import org.example.practice.exception.ResourceNotFoundException;
import org.example.practice.repository.AttendanceRepository;
import org.example.practice.repository.ClassRoomRepository;
import org.example.practice.repository.StudentRepository;
import org.example.practice.repository.TeacherRepository;
import org.example.practice.security.AccessControlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClassRoomRepository claasClassRoomRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private AccessControlService accessControlService;

    @Value("${app.attendance.max-backdate-days:7}")
    private int maxBackdateDays;

    @Override
    @Transactional
    public void markAttendance(AttendanceRequest request) {

        if (request == null || request.getStudentId() == null) {
            throw new IllegalArgumentException("Student ID is required");
        }
        if (request.getStatus() == null) {
            throw new IllegalArgumentException("Attendance status is required");
        }

        AppUser currentUser = accessControlService.getCurrentUser();
        validateAttendanceDate(request.getAttendanceDate(), currentUser.getRole());

        Long studentId = request.getStudentId().longValue();
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found with id: " + studentId));

        Teacher teacher = null;

        if (currentUser.getRole() == Role.TEACHER) {
            teacher = currentUser.getTeacher();
            if (teacher == null) {
                throw new AccessDeniedException("Teacher profile is not linked to this account");
            }
            if (request.getTeacherId() != null && request.getTeacherId() != teacher.getId()) {
                throw new AccessDeniedException("Cannot mark attendance on behalf of another teacher");
            }
            if (student.getClassRoom() == null
                    || student.getClassRoom().getTeacher() == null
                    || student.getClassRoom().getTeacher().getId() != teacher.getId()) {
                throw new AccessDeniedException("You can only mark attendance for students in your assigned classrooms");
            }
        } else if (currentUser.getRole() == Role.ADMIN) {
            if (request.getTeacherId() != null) {
                teacher = teacherRepository.findById(request.getTeacherId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Teacher not found with id: " + request.getTeacherId()));
            }
        } else {
            throw new AccessDeniedException("Only ADMIN or TEACHER can mark attendance");
        }

        if (attendanceRepository.existsByStudent_IdAndAttendanceDate(studentId, request.getAttendanceDate())) {
            throw new DuplicateResourceException(
                    "Attendance already marked for this student on date: " + request.getAttendanceDate()
            );
        }

        Attendance attendance = new Attendance();
        attendance.setStudent(student);
        attendance.setMarkedBy(teacher);
        attendance.setAttendanceDate(request.getAttendanceDate());
        attendance.setStatus(request.getStatus());

        try {
            attendanceRepository.saveAndFlush(attendance);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException(
                    "Attendance already marked for this student on date: " + request.getAttendanceDate()
            );
        }
    }

    @Override
    @Transactional
    public void updateAttendance(Long id, AttendanceStatus status) {

        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Attendance not found with id: " + id));

        if (attendance.getStudent() == null || !studentRepository.existsById(attendance.getStudent().getId())) {
            throw new ResourceNotFoundException("Associated student record not found");
        }

        AppUser currentUser = accessControlService.getCurrentUser();
        if (currentUser.getRole() == Role.TEACHER) {
            Teacher teacher = currentUser.getTeacher();
            if (teacher == null
                    || attendance.getStudent().getClassRoom() == null
                    || attendance.getStudent().getClassRoom().getTeacher() == null
                    || attendance.getStudent().getClassRoom().getTeacher().getId() != teacher.getId()) {
                throw new AccessDeniedException("You can only update attendance for students in your assigned classrooms");
            }
        } else if (currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only ADMIN or TEACHER can update attendance");
        }

        validateAttendanceDate(attendance.getAttendanceDate(), currentUser.getRole());

        if (status == null) {
            throw new IllegalArgumentException("Attendance status is required");
        }

        attendance.setStatus(status);
        attendanceRepository.save(attendance);
    }

    @Override
    @Transactional(readOnly = true)
    public Attendance getAttendanceById(Long id) {

        return attendanceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Attendance not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Attendance> getAllAttendance() {

        return attendanceRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Attendance> getAttendanceByStudent(Long studentId) {

        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with id: " + studentId);
        }

        return attendanceRepository.findByStudent_Id(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Attendance> getAttendanceByDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date is required");
        }
        AppUser currentUser = accessControlService.getCurrentUser();
        if (currentUser.getRole() == Role.ADMIN) {
            return attendanceRepository.findByAttendanceDate(date);
        }
        if (currentUser.getRole() == Role.TEACHER) {
            if (currentUser.getTeacher() == null) {
                throw new AccessDeniedException("Teacher profile is not linked to this account");
            }
            return attendanceRepository.findByAttendanceDateAndStudent_ClassRoom_Teacher_Id(
                    date,
                    currentUser.getTeacher().getId()
            );
        }
        throw new AccessDeniedException("Access denied");
    }

    @Override
    @Transactional(readOnly = true)
    public List<Attendance> getAttendanceByClass(int classRoomId) {

        if (!claasClassRoomRepository.existsById(classRoomId)) {
            throw new ResourceNotFoundException("ClassRoom not found with id: " + classRoomId);
        }

        return attendanceRepository.findByStudent_ClassRoom_Id(classRoomId);
    }

    @Override
    @Transactional
    public void deleteAttendance(Long id) {

        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Attendance not found with id: " + id));

        attendanceRepository.delete(attendance);
    }

    private void validateAttendanceDate(LocalDate attendanceDate, Role role) {
        if (attendanceDate == null) {
            throw new IllegalArgumentException("Attendance date is required");
        }
        LocalDate today = LocalDate.now();
        if (attendanceDate.isAfter(today)) {
            throw new IllegalArgumentException("Attendance date cannot be in the future");
        }
        if (role == Role.TEACHER && attendanceDate.isBefore(today.minusDays(maxBackdateDays))) {
            throw new AccessDeniedException(
                    "Teachers cannot mark or modify attendance older than " + maxBackdateDays + " days"
            );
        }
    }
}
