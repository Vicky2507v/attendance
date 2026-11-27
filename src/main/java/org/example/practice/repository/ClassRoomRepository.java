package org.example.practice.repository;

import org.example.practice.Entity.ClassRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClassRoomRepository extends JpaRepository<ClassRoom, Integer> {
    List<ClassRoom> getClassRoomByClassName(String className);
    List<ClassRoom> getClassRoomBySectionName(String sectionName);

}