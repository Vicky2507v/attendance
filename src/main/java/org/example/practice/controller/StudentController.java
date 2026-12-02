package org.example.practice.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.example.practice.DTO.StudentRequest;
import org.example.practice.DTO.StudentUpdateRequest;
import org.example.practice.Entity.ClassRoom;
import org.example.practice.Entity.Student;
import org.example.practice.exception.ResourceNotFoundException;
import org.example.practice.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Validated
public class StudentController {

    @Autowired
    private StudentService studentService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/api/addStudent")
    public ResponseEntity<String> createStudent(@Valid @RequestBody StudentRequest request) {
        Integer classRoomId = request.resolveClassRoomId();
        if (classRoomId == null) {
            throw new IllegalArgumentException("ClassRoom ID is required");
        }

        Student student = new Student();
        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setPassword(request.getPassword());

        ClassRoom classRoom = new ClassRoom();
        classRoom.setId(classRoomId);
        student.setClassRoom(classRoom);

        studentService.addStudent(student);
        return new ResponseEntity<>("Student added successfully", HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/api/deleteStudent/{id}")
    public ResponseEntity<String> deleteStudent(
            @PathVariable @Positive(message = "Student ID must be positive") Long id) {
        studentService.deleteStudent(id);
        return new ResponseEntity<>("Student deleted successfully", HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/getAllStudent")
    public List<Student> getAllStudent() {
        return studentService.getAllStudent();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/api/updateStudent/{id}")
    public ResponseEntity<String> updateStudent(
            @PathVariable @Positive(message = "Student ID must be positive") Integer id,
            @Valid @RequestBody StudentUpdateRequest request) {
        studentService.updateStudent(id, request.getEmail());
        return ResponseEntity.ok("Student updated successfully");
    }

    @PreAuthorize("hasRole('ADMIN') or @accessControlService.canAccessStudent(#id)")
    @GetMapping("/api/getStudentById/{id}")
    public ResponseEntity<Student> getStudentById(
            @PathVariable @Positive(message = "Student ID must be positive") Long id) {
        Student student = studentService.getStudentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        return ResponseEntity.ok(student);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/getStudentByName/{name}")
    public List<Student> getStudentByName(
            @PathVariable @NotBlank(message = "Name is required") String name) {
        return studentService.getStudentByName(name);
    }

    @PreAuthorize("hasRole('ADMIN') or @accessControlService.canAccessStudentByEmail(#email)")
    @GetMapping("/api/getStudentByEmail/{email}")
    public ResponseEntity<Student> getStudentByEmail(
            @PathVariable @Email(message = "Email must be valid") String email) {
        Student student = studentService.getStudentByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with email: " + email));
        return ResponseEntity.ok(student);
    }

}
