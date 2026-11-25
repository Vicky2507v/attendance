package org.example.practice.controller;

import org.example.practice.Entity.Student;
import org.example.practice.Entity.Teacher;
import org.example.practice.repository.TeacherRepository;
import org.example.practice.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TeacherController {

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private TeacherService teacherService;

    @PostMapping("/api/addTeacher")
    public ResponseEntity<String> createTeacher(@RequestBody Teacher teacher) {

        boolean savedTeacher = teacherService.addTeacher(teacher);

        if(savedTeacher==true) {
            return new ResponseEntity<>("Teacher added successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Teacher not added", HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/api/deleteTeacher/{id}")
    public ResponseEntity<String> deleteTeacher(@PathVariable Long id) {

        if(teacherService.deleteTeacher(id)) {
            return new ResponseEntity<>("Teacher deleted successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Teacher not deleted", HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/api/getAllTeacher")
    public List<Teacher> getAllTeacher() {
        return teacherRepository.findAll();
    }

    @PutMapping("/api/updateTeacher/{id}")
    public boolean updateTeacher(@PathVariable Integer id, @Validated @RequestBody Teacher teacher) {

        boolean status = false;

        boolean result = teacherService.updateTeacher(id,teacher.getEmail());

        if(result==true) {
            System.out.println("Teacher updated successfully");
            return true;
        } else {
            System.out.println("Teacher not updated");
            return status;
        }
    }

    @GetMapping("/api/getTeacherById/{id}")
    public List<Teacher> getTeacherById(@PathVariable int id) {
        List<Teacher> list = teacherService.getTeacherById(id);
        return list;
    }

    @GetMapping("/api/getStudentByName/{name}")
    public List<Teacher> getTeacherByName(@PathVariable String name) {
        List<Teacher> list = teacherService.getTeacherByName(name);
        return list;
    }

    @GetMapping("/api/getTeacherByEmail/{email}")
    public List<Teacher> getTeacherByEmail(@PathVariable String email) {
        List<Teacher> list = teacherService.getTeacherByEmail(email);
        return list;
    }

}