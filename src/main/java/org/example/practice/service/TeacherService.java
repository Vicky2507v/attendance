package org.example.practice.service;

import org.example.practice.Entity.Teacher;

import java.util.List;
import java.util.Optional;

public interface TeacherService {

    boolean addTeacher(Teacher teacher);
    boolean deleteTeacher(long id);
    List<Teacher> getAllTeachers();
    boolean updateTeacher(int id, String email);
    List<Teacher> getTeacherByName(String name);
    List<Teacher> getTeacherBySubject(String subject);
    Optional<Teacher> getTeacherById(long id);
    Optional<Teacher> getTeacherByEmail(String email);
    Optional<Teacher> getTeacherByPhone(String phone);

}