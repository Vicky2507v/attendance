package org.example.practice.repository;

import org.example.practice.Entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer> {
    List<Student> findByName(String name);
    Optional<Student> findByEmail(String email);
//    List<Student> findBySchoolClassId(int classId);
    List<Student> findByClassRoom_Id(int classRoomId);
//    List<Student> findByClassRoom_Id(int classRoomId);
}