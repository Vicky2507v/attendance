package org.example.practice.service;

import org.example.practice.DTO.StudentProfileResponse;
import org.example.practice.DTO.TeacherProfileResponse;
import org.example.practice.DTO.UserProfileResponse;
import org.example.practice.Entity.AppUser;
import org.example.practice.Entity.ClassRoom;
import org.example.practice.Entity.Student;
import org.example.practice.Entity.Teacher;
import org.example.practice.exception.ResourceNotFoundException;
import org.example.practice.repository.ClassRoomRepository;
import org.example.practice.security.AccessControlService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProfileServiceImpl implements ProfileService {

    private final AccessControlService accessControlService;
    private final ClassRoomRepository classRoomRepository;

    public ProfileServiceImpl(
            AccessControlService accessControlService,
            ClassRoomRepository classRoomRepository
    ) {
        this.accessControlService = accessControlService;
        this.classRoomRepository = classRoomRepository;
    }

    @Override
    public UserProfileResponse getMyProfile() {
        AppUser user = accessControlService.getCurrentUser();
        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getStudent() != null ? user.getStudent().getId() : null,
                user.getTeacher() != null ? user.getTeacher().getId() : null
        );
    }

    @Override
    public StudentProfileResponse getMyStudentProfile() {
        AppUser user = accessControlService.getCurrentUser();
        Student student = user.getStudent();
        if (student == null) {
            throw new ResourceNotFoundException("No student profile is linked to the current user");
        }
        ClassRoom classRoom = student.getClassRoom();
        return new StudentProfileResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                classRoom != null ? classRoom.getId() : null,
                classRoom != null ? classRoom.getClassName() : null,
                classRoom != null ? classRoom.getSectionName() : null,
                (classRoom != null && classRoom.getTeacher() != null)
                        ? classRoom.getTeacher().getName()
                        : null
        );
    }

    @Override
    public TeacherProfileResponse getMyTeacherProfile() {
        AppUser user = accessControlService.getCurrentUser();
        Teacher teacher = user.getTeacher();
        if (teacher == null) {
            throw new ResourceNotFoundException("No teacher profile is linked to the current user");
        }
        List<TeacherProfileResponse.AssignedClassSummary> classes = classRoomRepository
                .findByTeacher_Id(teacher.getId())
                .stream()
                .map(c -> new TeacherProfileResponse.AssignedClassSummary(
                        c.getId(),
                        c.getClassName(),
                        c.getSectionName()
                ))
                .toList();

        return new TeacherProfileResponse(
                teacher.getId(),
                teacher.getName(),
                teacher.getEmail(),
                teacher.getPhone(),
                teacher.getSubject(),
                teacher.getExperience(),
                classes
        );
    }
}
