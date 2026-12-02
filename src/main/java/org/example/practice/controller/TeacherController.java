package org.example.practice.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.example.practice.DTO.TeacherRequest;
import org.example.practice.DTO.TeacherUpdateRequest;
import org.example.practice.Entity.Teacher;
import org.example.practice.exception.ResourceNotFoundException;
import org.example.practice.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Validated
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/api/addTeacher")
    public ResponseEntity<String> createTeacher(@Valid @RequestBody TeacherRequest request) {
        Teacher teacher = new Teacher();
        teacher.setName(request.getName());
        teacher.setEmail(request.getEmail());
        teacher.setPhone(request.getPhone());
        teacher.setSubject(request.getSubject());
        teacher.setExperience(request.getExperience());

        teacherService.addTeacher(teacher);
        return new ResponseEntity<>("Teacher added successfully", HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/api/deleteTeacher/{id}")
    public ResponseEntity<String> deleteTeacher(
            @PathVariable @Positive(message = "Teacher ID must be positive") Long id) {
        teacherService.deleteTeacher(id);
        return new ResponseEntity<>("Teacher deleted successfully", HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/getAllTeacher")
    public List<Teacher> getAllTeacher() {
        return teacherService.getAllTeachers();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/api/updateTeacher/{id}")
    public ResponseEntity<String> updateTeacher(
            @PathVariable @Positive(message = "Teacher ID must be positive") Integer id,
            @Valid @RequestBody TeacherUpdateRequest request) {
        teacherService.updateTeacher(id, request.getEmail());
        return ResponseEntity.ok("Teacher updated successfully");
    }

    @PreAuthorize("hasRole('ADMIN') or @accessControlService.canAccessTeacher(#id)")
    @GetMapping("/api/getTeacherById/{id}")
    public ResponseEntity<Teacher> getTeacherById(
            @PathVariable @Positive(message = "Teacher ID must be positive") Integer id) {
        Teacher teacher = teacherService.getTeacherById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + id));
        return ResponseEntity.ok(teacher);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/getTeacherByName/{name}")
    public List<Teacher> getTeacherByName(
            @PathVariable @NotBlank(message = "Name is required") String name) {
        return teacherService.getTeacherByName(name);
    }

    @PreAuthorize("hasRole('ADMIN') or @accessControlService.canAccessTeacherByEmail(#email)")
    @GetMapping("/api/getTeacherByEmail/{email}")
    public ResponseEntity<Teacher> getTeacherByEmail(
            @PathVariable @Email(message = "Email must be valid") String email) {
        Teacher teacher = teacherService.getTeacherByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with email: " + email));
        return ResponseEntity.ok(teacher);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/getTeacherByPhone/{phone}")
    public ResponseEntity<Teacher> getTeacherByPhone(
            @PathVariable @NotBlank(message = "Phone is required") String phone) {
        Teacher teacher = teacherService.getTeacherByPhone(phone)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with phone: " + phone));
        return ResponseEntity.ok(teacher);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/getTeacherBySubject/{subject}")
    public List<Teacher> getTeacherBySubject(
            @PathVariable @NotBlank(message = "Subject is required") String subject) {
        return teacherService.getTeacherBySubject(subject);
    }

}
