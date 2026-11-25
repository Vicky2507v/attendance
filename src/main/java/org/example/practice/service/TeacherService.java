package org.example.practice.service;

import org.example.practice.Entity.Teacher;

import java.util.List;

public interface TeacherService {

    boolean addTeacher(Teacher teacher);
    boolean deleteTeacher(long id);
    List<Teacher> getAllTeachers();
    boolean updateTeacher(int id, String email);
    List<Teacher> getTeacherById(long id);
    List<Teacher> getTeacherByName(String name);
    List<Teacher> getTeacherByEmail(String email);

}