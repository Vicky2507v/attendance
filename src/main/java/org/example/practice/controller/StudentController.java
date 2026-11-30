package org.example.practice.controller;

import org.example.practice.Entity.ClassRoom;
import org.example.practice.Entity.Student;
import org.example.practice.repository.StudentRepository;
import org.example.practice.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StudentService studentService;

    @PostMapping("/api/addStudent")
    public ResponseEntity<String> createStudent(@RequestBody Student student) {

//        ClassRoom classRoom = new ClassRoom();
//        int classId = classRoom.getId();

        boolean savedStudent = studentService.addStudent(student);

        if(savedStudent) {
            return new ResponseEntity<>("Student added successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Student not added", HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/api/deleteStudent/{id}")
    public ResponseEntity<String> deleteStudent(@PathVariable Long id) {

        if(studentService.deleteStudent(id)) {
            return new ResponseEntity<>("Student deleted successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Student not deleted", HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/api/getAllStudent")
    public List<Student> getAllStudent() {
        return studentRepository.findAll();
    }

    @PutMapping("/api/updateStudent/{id}")
    public boolean updateStudent(@PathVariable Integer id, @Validated @RequestBody Student student) {

        boolean status = false;

        boolean result = studentService.updateStudent(id,student.getEmail());

        if(result==true) {
            System.out.println("Student updated successfully");
            return true;
        } else {
            System.out.println("Student not updated");
            return status;
        }
    }

    @GetMapping("/api/getStudentById/{id}")
    public Optional<Student> getStudentById(@PathVariable int id) {
        return studentService.getStudentById(id);
    }

    @GetMapping("/api/getStudentByName/{name}")
    public List<Student> getStudentByName(@PathVariable String name) {
        List<Student> list = studentService.getStudentByName(name);
        return list;
    }

    @GetMapping("/api/getStudentByEmail/{email}")
    public Optional<Student> getStudentByEmail(@PathVariable String email) {
        return studentService.getStudentByEmail(email);
    }

}