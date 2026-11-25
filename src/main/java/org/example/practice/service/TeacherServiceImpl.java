package org.example.practice.service;

import org.example.practice.Entity.Student;
import org.example.practice.Entity.Teacher;
import org.example.practice.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeacherServiceImpl implements TeacherService {

    @Autowired
    private TeacherRepository teacherRepository;

    @Override
    public boolean addTeacher(Teacher teacher) {

        if(teacher.getEmail()==null || teacher.getName() == null || teacher.getPhone()==null){
            return false;
        } else {
            teacherRepository.save(teacher);
            return true;
        }
    }

    @Override
    public boolean deleteTeacher(long id) {
        if(teacherRepository.existsById((int) id)) {
            teacherRepository.deleteById((int) id);
            System.out.println("Teacher deleted successfully");
            return true;
        } else {
            System.out.println("Teacher not found");
            return false;
        }
    }

    @Override
    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    @Override
    public boolean updateTeacher(int id, String email) {
        boolean status = teacherRepository.findById(id).isPresent();

        if(status) {
            Teacher teacher = teacherRepository.findById(id).get();
            teacher.setEmail(email);
            teacherRepository.save(teacher);
            System.out.println("Teacher updated successfully");
            return true;
        }else {
            System.out.println("Teacher not found");
            return false;
        }
    }

    @Override
    public List<Teacher> getTeacherById(long id) {
        List<Teacher> list = teacherRepository.findAll();
        return list;
    }

    @Override
    public List<Teacher> getTeacherByName(String name) {
        List<Teacher> list = teacherRepository.findByName(name);
        return list;
    }

    @Override
    public List<Teacher> getTeacherByEmail(String email) {
        List<Teacher> list = teacherRepository.findByEmail(email);
        return list;
    }

    public List<Teacher> getTeacherByPhone(String phone) {
        List<Teacher> list =  teacherRepository.findByPhone(phone);
        return list;
    }
}