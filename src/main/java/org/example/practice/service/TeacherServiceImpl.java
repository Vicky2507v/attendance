package org.example.practice.service;

import org.example.practice.Entity.Student;
import org.example.practice.Entity.Teacher;
import org.example.practice.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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

    public Optional<Teacher> getTeacherById(long id) {
        return teacherRepository.findById((int)id);
    }

    @Override
    public List<Teacher> getTeacherByName(String name) {
        List<Teacher> list = teacherRepository.findByName(name);
        return list;
    }

    @Override
    public Optional<Teacher> getTeacherByEmail(String email) {
        return teacherRepository.findByEmail(email);
    }

    @Override
    public Optional<Teacher> getTeacherByPhone(String phone) {
        return teacherRepository.findByPhone(phone);
    }

    public List<Teacher> getTeacherBySubject(String subject) {
        List<Teacher> list =  teacherRepository.findBySubject(subject);
        return list;
    }

}