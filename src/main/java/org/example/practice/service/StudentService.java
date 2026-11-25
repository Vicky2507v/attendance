package org.example.practice.service;

import org.example.practice.Entity.Student;

import java.util.List;

public interface StudentService {

    boolean addStudent(Student student);
    boolean deleteStudent(long id);
    List<Student> getAllStudent();
    boolean updateStudent(int id, String email);
    List<Student> getStudentById(long id);
    List<Student> getStudentByName(String name);
    List<Student> getStudentByEmail(String email);

}