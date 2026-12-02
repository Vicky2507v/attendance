package org.example.practice.repository;

import org.example.practice.Entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Integer> {

    List<Teacher> findByName(String name);
    Optional<Teacher> findByEmail(String email);
    Optional<Teacher> findByPhone(String phone);
    List<Teacher> findBySubject(String subject);
    boolean existsByEmail(String email);
}