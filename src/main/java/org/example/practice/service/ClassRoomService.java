package org.example.practice.service;

import org.example.practice.Entity.ClassRoom;
import org.example.practice.Entity.Student;

import java.util.List;
import java.util.Optional;

public interface ClassRoomService {

    boolean createClassRoom(ClassRoom classRoom);
    boolean deleteClassRoom(int id);
    List<ClassRoom> getAllClassRoom();
    Optional<ClassRoom> getClassRoomById(int id);
    List<ClassRoom> getClassRoomByClassName(String className);
    List<ClassRoom> getClassRoomBySectionName(String sectionName);
    void assignClassTeacher(int classId, int teacherId);
    List<Student> getStudentsByClass(int classRoomId);
    List<ClassRoom> getMyAssignedClassRooms();
}