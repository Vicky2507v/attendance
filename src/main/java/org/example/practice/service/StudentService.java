package org.example.practice.service;

import org.example.practice.Entity.Student;

import java.util.List;
import java.util.Optional;

public interface StudentService {

    boolean addStudent(Student student, int classId);
    boolean deleteStudent(long id);
    List<Student> getAllStudent();
    boolean updateStudent(int id, String email);
    Optional<Student> getStudentById(long id);
    List<Student> getStudentByName(String name);
    Optional<Student> getStudentByEmail(String email);
    List<Student> getStudentsByClass(int classRoomId);

}