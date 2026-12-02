package org.example.practice.service;

import org.example.practice.DTO.StudentProfileResponse;
import org.example.practice.DTO.TeacherProfileResponse;
import org.example.practice.DTO.UserProfileResponse;

public interface ProfileService {

    UserProfileResponse getMyProfile();

    StudentProfileResponse getMyStudentProfile();

    TeacherProfileResponse getMyTeacherProfile();
}
