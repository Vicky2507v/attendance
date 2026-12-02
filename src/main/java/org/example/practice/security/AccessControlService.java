package org.example.practice.security;

import org.example.practice.Entity.AppUser;
import org.example.practice.Entity.Attendance;
import org.example.practice.Entity.Role;
import org.example.practice.exception.ResourceNotFoundException;
import org.example.practice.repository.AppUserRepository;
import org.example.practice.repository.AttendanceRepository;
import org.example.practice.repository.ClassRoomRepository;
import org.example.practice.repository.StudentRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("accessControlService")
@Transactional(readOnly = true)
public class AccessControlService {

    private final AppUserRepository appUserRepository;
    private final ClassRoomRepository classRoomRepository;
    private final StudentRepository studentRepository;
    private final AttendanceRepository attendanceRepository;

    public AccessControlService(
            AppUserRepository appUserRepository,
            ClassRoomRepository classRoomRepository,
            StudentRepository studentRepository,
            AttendanceRepository attendanceRepository
    ) {
        this.appUserRepository = appUserRepository;
        this.classRoomRepository = classRoomRepository;
        this.studentRepository = studentRepository;
        this.attendanceRepository = attendanceRepository;
    }

    public AppUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new AuthenticationCredentialsNotFoundException("Authentication is required");
        }
        return appUserRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new AccessDeniedException("Authenticated user account not found"));
    }

    public boolean isAdmin() {
        return getCurrentUser().getRole() == Role.ADMIN;
    }

    public boolean isTeacherAssignedToClass(int classRoomId) {
        AppUser user = getCurrentUser();
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        if (user.getRole() != Role.TEACHER || user.getTeacher() == null) {
            return false;
        }
        return classRoomRepository.existsByIdAndTeacher_Id(classRoomId, user.getTeacher().getId());
    }

    public boolean canAccessStudent(Long studentId) {
        if (studentId == null) {
            return false;
        }
        AppUser user = getCurrentUser();
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        if (user.getRole() == Role.STUDENT) {
            return user.getStudent() != null && studentId.equals(user.getStudent().getId());
        }
        if (user.getRole() == Role.TEACHER) {
            return user.getTeacher() != null
                    && studentRepository.existsByIdAndClassRoom_Teacher_Id(studentId, user.getTeacher().getId());
        }
        return false;
    }

    public boolean canAccessStudentByEmail(String email) {
        if (email == null) {
            return false;
        }
        AppUser user = getCurrentUser();
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        if (user.getRole() == Role.STUDENT && user.getStudent() != null) {
            return email.equalsIgnoreCase(user.getStudent().getEmail())
                    || email.equalsIgnoreCase(user.getEmail());
        }
        return false;
    }

    public boolean canAccessTeacher(int teacherId) {
        AppUser user = getCurrentUser();
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        if (user.getRole() == Role.TEACHER && user.getTeacher() != null) {
            return user.getTeacher().getId() == teacherId;
        }
        return false;
    }

    public boolean canAccessTeacherByEmail(String email) {
        if (email == null) {
            return false;
        }
        AppUser user = getCurrentUser();
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        if (user.getRole() == Role.TEACHER && user.getTeacher() != null) {
            return email.equalsIgnoreCase(user.getTeacher().getEmail())
                    || email.equalsIgnoreCase(user.getEmail());
        }
        return false;
    }

    public boolean canAccessAttendance(Long attendanceId) {
        if (attendanceId == null) {
            return false;
        }
        AppUser user = getCurrentUser();
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        Attendance attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance not found with id: " + attendanceId));
        Long studentId = attendance.getStudent() != null ? attendance.getStudent().getId() : null;
        return canAccessStudent(studentId);
    }

    public boolean canModifyStudentAttendance(Long studentId) {
        if (studentId == null) {
            return false;
        }
        AppUser user = getCurrentUser();
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        if (user.getRole() == Role.TEACHER) {
            return user.getTeacher() != null
                    && studentRepository.existsByIdAndClassRoom_Teacher_Id(studentId, user.getTeacher().getId());
        }
        return false;
    }
}
