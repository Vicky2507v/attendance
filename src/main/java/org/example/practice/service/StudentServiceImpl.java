package org.example.practice.service;

import org.example.practice.Entity.Student;
import org.example.practice.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Service
public class StudentServiceImpl implements StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Override
    public boolean addStudent(Student student) {

        if(student.getEmail()==null || student.getPassword()==null || student.getName()==null) {
            return false;
        } else {
            studentRepository.save(student);
            return true;
        }
    }

    public boolean deleteStudent(@PathVariable long id) {

        if(studentRepository.existsById((int) id)) {
            studentRepository.deleteById((int) id);
            System.out.println("Student deleted successfully");
            return true;
        } else {
            System.out.println("Student not found");
            return false;
        }
    }

    public List<Student> getAllStudent() {
        return studentRepository.findAll();
    }

    public boolean updateStudent(int id, String email) {
        boolean status = studentRepository.findById(id).isPresent();

        if(status) {
            Student student = studentRepository.findById(id).get();
            student.setEmail(email);
            studentRepository.save(student);
            System.out.println("Student updated successfully");
            return true;
        }else {
            System.out.println("Student not found");
            return false;
        }

    }

    public List<Student> getStudentById(long id) {
        List<Student> list = studentRepository.findAll();
        return list;
    }

    public List<Student> getStudentByName(String name) {
        List<Student> list = studentRepository.findByName(name);
        return list;
    }

    public List<Student> getStudentByEmail(String email) {
        List<Student> list = studentRepository.findByEmail(email);
        return list;
    }

}