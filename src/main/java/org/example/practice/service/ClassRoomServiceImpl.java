package org.example.practice.service;

import org.example.practice.Entity.AppUser;
import org.example.practice.Entity.ClassRoom;
import org.example.practice.Entity.Student;
import org.example.practice.Entity.Teacher;
import org.example.practice.exception.ResourceNotFoundException;
import org.example.practice.repository.ClassRoomRepository;
import org.example.practice.repository.StudentRepository;
import org.example.practice.repository.TeacherRepository;
import org.example.practice.security.AccessControlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ClassRoomServiceImpl implements ClassRoomService {

    @Autowired
    private ClassRoomRepository classRoomRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private AccessControlService accessControlService;

    @Override
    @Transactional
    public boolean createClassRoom(ClassRoom classRoom) {

        if (classRoom == null || classRoom.getClassName() == null || classRoom.getClassName().isBlank()
                || classRoom.getSectionName() == null || classRoom.getSectionName().isBlank()
                || classRoom.getTeacher() == null) {
            throw new IllegalArgumentException("Class name, section name, and teacher are required");
        }

        Teacher teacher = teacherRepository.findById(classRoom.getTeacher().getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Teacher not found with id: " + classRoom.getTeacher().getId()));

        classRoom.setClassName(classRoom.getClassName().trim());
        classRoom.setSectionName(classRoom.getSectionName().trim().toUpperCase());
        classRoom.setTeacher(teacher);
        classRoomRepository.save(classRoom);
        return true;
    }

    @Override
    @Transactional
    public boolean deleteClassRoom(int id) {

        if (!classRoomRepository.existsById(id)) {
            throw new ResourceNotFoundException("ClassRoom not found with id: " + id);
        }
        classRoomRepository.deleteById(id);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassRoom> getAllClassRoom() {
        return classRoomRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ClassRoom> getClassRoomById(int id) {
        return classRoomRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassRoom> getClassRoomByClassName(String className) {
        return classRoomRepository.getClassRoomByClassName(className);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassRoom> getClassRoomBySectionName(String sectionName) {
        return classRoomRepository.getClassRoomBySectionName(sectionName);
    }

    @Override
    @Transactional
    public void assignClassTeacher(int classId, int teacherId) {

        ClassRoom classRoom = classRoomRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("ClassRoom not found with id: " + classId));

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + teacherId));

        classRoom.setTeacher(teacher);
        classRoomRepository.save(classRoom);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> getStudentsByClass(int classRoomId) {

        if (!classRoomRepository.existsById(classRoomId)) {
            throw new ResourceNotFoundException("ClassRoom not found with id: " + classRoomId);
        }

        return studentRepository.findByClassRoom_Id(classRoomId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassRoom> getMyAssignedClassRooms() {
        AppUser user = accessControlService.getCurrentUser();
        if (user.getTeacher() == null) {
            throw new AccessDeniedException("Teacher profile is not linked to this account");
        }
        return classRoomRepository.findByTeacher_Id(user.getTeacher().getId());
    }

}
