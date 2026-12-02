package org.example.practice.service;

import org.example.practice.DTO.CreateAdminRequest;
import org.example.practice.DTO.InvitationRequest;
import org.example.practice.DTO.InvitationResponse;
import org.example.practice.DTO.UserProfileResponse;

import java.util.List;

public interface AdminService {

    UserProfileResponse createAdminUser(CreateAdminRequest request);

    InvitationResponse createInvitation(InvitationRequest request);

    UserProfileResponse linkUserToStudent(Long userId, Long studentId);

    UserProfileResponse linkUserToTeacher(Long userId, int teacherId);

    List<UserProfileResponse> getAllUsers();
}
