package org.example.practice.service;

import org.example.practice.DTO.AttendanceRequest;
import org.example.practice.Entity.Attendance;
import org.example.practice.Entity.Student;
import org.example.practice.Entity.Teacher;
import org.example.practice.repository.AttendanceRepository;
import org.example.practice.repository.ClassRoomRepository;
import org.example.practice.repository.StudentRepository;
import org.example.practice.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    @Override
    public void markAttendance(AttendanceRequest request) {

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        // Check whether teacher exists
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() ->
                        new RuntimeException("Teacher not found"));

        // Check duplicate attendance
        boolean exists = attendanceRepository
                .existsByStudent_IdAndAttendanceDate(request.getStudentId(), request.getAttendanceDate());

        if (exists) {
            throw new RuntimeException(
                    "Attendance already marked for this student on this date"
            );
        }

        // Create attendance record
        Attendance attendance = new Attendance();

        attendance.setStudent(student);
        attendance.setMarkedBy(teacher);
        attendance.setAttendanceDate(request.getAttendanceDate());
        attendance.setStatus(request.getStatus());

        attendanceRepository.save(attendance);

    }

}