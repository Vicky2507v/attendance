package org.example.practice.controller;

import org.example.practice.DTO.StudentProfileResponse;
import org.example.practice.DTO.TeacherProfileResponse;
import org.example.practice.DTO.UserProfileResponse;
import org.example.practice.service.ProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMyProfile() {
        return ResponseEntity.ok(profileService.getMyProfile());
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/me/student")
    public ResponseEntity<StudentProfileResponse> getMyStudentProfile() {
        return ResponseEntity.ok(profileService.getMyStudentProfile());
    }

    @PreAuthorize("hasRole('TEACHER')")
    @GetMapping("/me/teacher")
    public ResponseEntity<TeacherProfileResponse> getMyTeacherProfile() {
        return ResponseEntity.ok(profileService.getMyTeacherProfile());
    }
}
