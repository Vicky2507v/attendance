package org.example.practice.repository;

import org.example.practice.Entity.Student;
import org.example.practice.Entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeacherRepository extends JpaRepository<Teacher, Integer> {

    List<Teacher> findByName(String name);
    List<Teacher> findByEmail(String email);
    List<Teacher> findByPhone(String phone);
}