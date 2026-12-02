package org.example.practice.service;

import org.example.practice.Entity.ClassRoom;
import org.example.practice.Entity.Student;
import org.example.practice.exception.DuplicateResourceException;
import org.example.practice.exception.ResourceNotFoundException;
import org.example.practice.repository.ClassRoomRepository;
import org.example.practice.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class StudentServiceImpl implements StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClassRoomRepository classRoomRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public boolean addStudent(Student student) {

        if (student == null || student.getEmail() == null || student.getPassword() == null || student.getName() == null) {
            throw new IllegalArgumentException("Student name, email, and password are required");
        }
        String normalizedEmail = student.getEmail().trim();
        if (studentRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Student email already exists: " + normalizedEmail);
        }
        if (student.getClassRoom() == null) {
            throw new IllegalArgumentException("ClassRoom is required");
        }
        int classId = student.getClassRoom().getId();
        ClassRoom classRoom = classRoomRepository.findById(classId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("ClassRoom not found with id: " + classId));

        student.setClassRoom(classRoom);
        student.setEmail(normalizedEmail);
        student.setName(student.getName().trim());
        student.setPassword(passwordEncoder.encode(student.getPassword()));

        studentRepository.save(student);
        return true;
    }

    @Override
    @Transactional
    public boolean deleteStudent(long id) {

        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> getAllStudent() {
        return studentRepository.findAll();
    }

    @Override
    @Transactional
    public boolean updateStudent(int id, String email) {
        Student student = studentRepository.findById((long) id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        String normalizedEmail = email.trim();
        studentRepository.findByEmail(normalizedEmail)
                .filter(existing -> !existing.getId().equals(student.getId()))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Student email already exists: " + normalizedEmail);
                });

        student.setEmail(normalizedEmail);
        studentRepository.save(student);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Student> getStudentById(long id) {
        return studentRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> getStudentByName(String name) {
        return studentRepository.findByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Student> getStudentByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> getStudentsByClass(int classId) {
        if (!classRoomRepository.existsById(classId)) {
            throw new ResourceNotFoundException("ClassRoom not found with id: " + classId);
        }
        return studentRepository.findByClassRoom_Id(classId);
    }

}
