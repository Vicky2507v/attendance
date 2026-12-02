package org.example.practice.repository;

import org.example.practice.Entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByName(String name);
    Optional<Student> findByEmail(String email);
    List<Student> findByClassRoom_Id(int classRoomId);
    List<Student> findByClassRoom_IdIn(List<Integer> classRoomIds);
    boolean existsByEmail(String email);
    boolean existsByIdAndClassRoom_Teacher_Id(Long studentId, int teacherId);
}