package org.example.practice.service;

import org.example.practice.Entity.Teacher;
import org.example.practice.exception.DuplicateResourceException;
import org.example.practice.exception.ResourceNotFoundException;
import org.example.practice.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TeacherServiceImpl implements TeacherService {

    @Autowired
    private TeacherRepository teacherRepository;

    @Override
    @Transactional
    public boolean addTeacher(Teacher teacher) {

        if (teacher == null || teacher.getEmail() == null || teacher.getName() == null || teacher.getPhone() == null) {
            throw new IllegalArgumentException("Teacher name, email, and phone are required");
        }
        String normalizedEmail = teacher.getEmail().trim();
        String normalizedPhone = teacher.getPhone().trim();
        if (teacherRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Teacher email already exists: " + normalizedEmail);
        }
        if (teacherRepository.findByPhone(normalizedPhone).isPresent()) {
            throw new DuplicateResourceException("Teacher phone already exists: " + normalizedPhone);
        }

        teacher.setEmail(normalizedEmail);
        teacher.setPhone(normalizedPhone);
        teacher.setName(teacher.getName().trim());
        teacherRepository.save(teacher);
        return true;
    }

    @Override
    @Transactional
    public boolean deleteTeacher(long id) {
        int teacherId = Math.toIntExact(id);
        if (!teacherRepository.existsById(teacherId)) {
            throw new ResourceNotFoundException("Teacher not found with id: " + id);
        }
        teacherRepository.deleteById(teacherId);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    @Override
    @Transactional
    public boolean updateTeacher(int id, String email) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + id));

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        String normalizedEmail = email.trim();
        teacherRepository.findByEmail(normalizedEmail)
                .filter(existing -> existing.getId() != teacher.getId())
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Teacher email already exists: " + normalizedEmail);
                });

        teacher.setEmail(normalizedEmail);
        teacherRepository.save(teacher);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Teacher> getTeacherById(long id) {
        return teacherRepository.findById(Math.toIntExact(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Teacher> getTeacherByName(String name) {
        return teacherRepository.findByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Teacher> getTeacherByEmail(String email) {
        return teacherRepository.findByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Teacher> getTeacherByPhone(String phone) {
        return teacherRepository.findByPhone(phone);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Teacher> getTeacherBySubject(String subject) {
        return teacherRepository.findBySubject(subject);
    }

}
