package org.example.practice.service;

import org.example.practice.Entity.ClassRoom;
import org.example.practice.Entity.Student;
import org.example.practice.Entity.Teacher;
import org.example.practice.repository.ClassRoomRepository;
import org.example.practice.repository.StudentRepository;
import org.example.practice.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    public boolean createClassRoom(ClassRoom classRoom) {

        if(classRoom.getClassName()==null || classRoom.getSectionName()==null || classRoom.getTeacher()==null) {
            if(classRoom.getSectionName()!="A" || classRoom.getSectionName()!="B" || classRoom.getSectionName()!="C") {
                return false;
            }
            return false;
        }

        // check whether teacher exists or not ?
        Teacher teacher= teacherRepository.findById(classRoom.getTeacher().getId()).orElse(null);

        if(teacher==null) {
            return false;
        }

        classRoom.setTeacher(teacher);
        classRoomRepository.save(classRoom);
        return true;

    }

    public boolean deleteClassRoom(int id) {

        if(classRoomRepository.existsById((int)id)) {
            classRoomRepository.deleteById((int)id);
            System.out.println("ClassRoom deleted successfully");
            return true;
        } else {
            System.out.println("ClassRoom not found");
            return false;
        }
    }

    public List<ClassRoom> getAllClassRoom() {
        return classRoomRepository.findAll();
    }

    public Optional<ClassRoom> getClassRoomById(int id) {
        return classRoomRepository.findById(id);
    }

    public List<ClassRoom> getClassRoomByClassName(String className) {
        List<ClassRoom> list =  classRoomRepository.getClassRoomByClassName(className);
        return list;
    }

    public List<ClassRoom> getClassRoomBySectionName(String sectionName) {
        return classRoomRepository.getClassRoomBySectionName(sectionName);
    }

    public void assignClassTeacher(int classId, int teacherId) {

        ClassRoom classRoom = classRoomRepository.findById(classId).orElseThrow(() -> {
           new IllegalArgumentException("ClassRoom not found");
            return null;
        });

        Teacher teacher = teacherRepository.findById(teacherId).orElseThrow(() -> {
            new IllegalArgumentException("Teacher not found");
            return null;
        });

        classRoom.setTeacher(teacher);
        classRoomRepository.save(classRoom);
        
    }

    @Override
    public List<Student> getStudentsByClass(int classRoomId) {

        if (!classRoomRepository.existsById(classRoomId)) {
            throw new RuntimeException("ClassRoom not found");
        }

        return studentRepository.findByClassRoom_Id(classRoomId);
    }

}