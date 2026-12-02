package org.example.practice.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.example.practice.DTO.CreateAdminRequest;
import org.example.practice.DTO.InvitationRequest;
import org.example.practice.DTO.InvitationResponse;
import org.example.practice.DTO.UserProfileResponse;
import org.example.practice.service.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Validated
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/users/admin")
    public ResponseEntity<UserProfileResponse> createAdminUser(
            @Valid @RequestBody CreateAdminRequest request) {
        return new ResponseEntity<>(adminService.createAdminUser(request), HttpStatus.CREATED);
    }

    @PostMapping("/invitations")
    public ResponseEntity<InvitationResponse> createInvitation(
            @Valid @RequestBody InvitationRequest request) {
        return new ResponseEntity<>(adminService.createInvitation(request), HttpStatus.CREATED);
    }

    @PutMapping("/users/{userId}/link-student/{studentId}")
    public ResponseEntity<UserProfileResponse> linkUserToStudent(
            @PathVariable @Positive(message = "User ID must be positive") Long userId,
            @PathVariable @Positive(message = "Student ID must be positive") Long studentId) {
        return ResponseEntity.ok(adminService.linkUserToStudent(userId, studentId));
    }

    @PutMapping("/users/{userId}/link-teacher/{teacherId}")
    public ResponseEntity<UserProfileResponse> linkUserToTeacher(
            @PathVariable @Positive(message = "User ID must be positive") Long userId,
            @PathVariable @Positive(message = "Teacher ID must be positive") int teacherId) {
        return ResponseEntity.ok(adminService.linkUserToTeacher(userId, teacherId));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserProfileResponse>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }
}
