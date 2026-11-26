package org.example.practice.service;

import org.example.practice.Entity.ClassRoom;
import org.example.practice.Entity.Teacher;
import org.example.practice.repository.ClassRoomRepository;
import org.example.practice.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClassRoomServiceImpl implements ClassRoomService {

    @Autowired
    private ClassRoomRepository classRoomRepository;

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

}