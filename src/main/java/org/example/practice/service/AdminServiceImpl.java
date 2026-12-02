package org.example.practice.service;

import org.example.practice.DTO.CreateAdminRequest;
import org.example.practice.DTO.InvitationRequest;
import org.example.practice.DTO.InvitationResponse;
import org.example.practice.DTO.UserProfileResponse;
import org.example.practice.Entity.AppUser;
import org.example.practice.Entity.ProfileInvitation;
import org.example.practice.Entity.Role;
import org.example.practice.Entity.Student;
import org.example.practice.Entity.Teacher;
import org.example.practice.exception.DuplicateResourceException;
import org.example.practice.exception.ResourceNotFoundException;
import org.example.practice.repository.AppUserRepository;
import org.example.practice.repository.ProfileInvitationRepository;
import org.example.practice.repository.StudentRepository;
import org.example.practice.repository.TeacherRepository;
import org.example.practice.security.AccessControlService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final AppUserRepository appUserRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final ProfileInvitationRepository profileInvitationRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccessControlService accessControlService;

    public AdminServiceImpl(
            AppUserRepository appUserRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            ProfileInvitationRepository profileInvitationRepository,
            PasswordEncoder passwordEncoder,
            AccessControlService accessControlService
    ) {
        this.appUserRepository = appUserRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.profileInvitationRepository = profileInvitationRepository;
        this.passwordEncoder = passwordEncoder;
        this.accessControlService = accessControlService;
    }

    @Override
    @Transactional
    public UserProfileResponse createAdminUser(CreateAdminRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (appUserRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email already registered: " + normalizedEmail);
        }

        AppUser admin = new AppUser();
        admin.setEmail(normalizedEmail);
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setRole(Role.ADMIN);

        AppUser saved = appUserRepository.save(admin);
        return toUserProfileResponse(saved);
    }

    @Override
    @Transactional
    public InvitationResponse createInvitation(InvitationRequest request) {
        if (request.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Invitations cannot be issued for ADMIN role");
        }

        int hours = request.getExpiresInHours() != null ? request.getExpiresInHours() : 72;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusHours(hours);
        String creatorEmail = accessControlService.getCurrentUser().getEmail();

        ProfileInvitation invitation = new ProfileInvitation();
        invitation.setInvitationCode(generateInvitationCode());
        invitation.setRole(request.getRole());
        invitation.setCreatedAt(now);
        invitation.setExpiresAt(expiresAt);
        invitation.setCreatedByEmail(creatorEmail);
        invitation.setUsed(false);

        if (request.getRole() == Role.STUDENT) {
            if (request.getStudentId() == null || request.getTeacherId() != null) {
                throw new IllegalArgumentException("Provide only studentId for a STUDENT invitation");
            }
            Student student = studentRepository.findById(request.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + request.getStudentId()));

            if (student.getEmail() == null || student.getEmail().isBlank()) {
                throw new IllegalArgumentException("Student profile must have a valid email before issuing an invitation");
            }
            if (appUserRepository.existsByStudent_Id(student.getId())) {
                throw new DuplicateResourceException("Student profile is already linked to a user account");
            }
            if (appUserRepository.existsByEmailIgnoreCase(student.getEmail())) {
                throw new DuplicateResourceException("A user account already exists with email: " + student.getEmail());
            }

            invalidateActiveStudentInvitations(student.getId(), now);
            invitation.setStudent(student);
            invitation.setEmail(student.getEmail().trim().toLowerCase());
        } else {
            if (request.getTeacherId() == null || request.getStudentId() != null) {
                throw new IllegalArgumentException("Provide only teacherId for a TEACHER invitation");
            }
            Teacher teacher = teacherRepository.findById(request.getTeacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + request.getTeacherId()));

            if (teacher.getEmail() == null || teacher.getEmail().isBlank()) {
                throw new IllegalArgumentException("Teacher profile must have a valid email before issuing an invitation");
            }
            if (appUserRepository.existsByTeacher_Id(teacher.getId())) {
                throw new DuplicateResourceException("Teacher profile is already linked to a user account");
            }
            if (appUserRepository.existsByEmailIgnoreCase(teacher.getEmail())) {
                throw new DuplicateResourceException("A user account already exists with email: " + teacher.getEmail());
            }

            invalidateActiveTeacherInvitations(teacher.getId(), now);
            invitation.setTeacher(teacher);
            invitation.setEmail(teacher.getEmail().trim().toLowerCase());
        }

        ProfileInvitation saved = profileInvitationRepository.save(invitation);
        return new InvitationResponse(
                saved.getInvitationCode(),
                saved.getRole(),
                saved.getEmail(),
                saved.getStudent() != null ? saved.getStudent().getId() : null,
                saved.getTeacher() != null ? saved.getTeacher().getId() : null,
                saved.getExpiresAt()
        );
    }

    @Override
    @Transactional
    public UserProfileResponse linkUserToStudent(Long userId, Long studentId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (user.getRole() != Role.STUDENT) {
            throw new IllegalArgumentException("Only a user with role STUDENT can be linked to a student profile");
        }
        if (user.getStudent() != null) {
            throw new DuplicateResourceException("User account is already linked to a student profile");
        }
        if (appUserRepository.existsByStudent_Id(studentId)) {
            throw new DuplicateResourceException("Student profile is already linked to another user account");
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));

        user.setStudent(student);
        AppUser saved = appUserRepository.save(user);
        return toUserProfileResponse(saved);
    }

    @Override
    @Transactional
    public UserProfileResponse linkUserToTeacher(Long userId, int teacherId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (user.getRole() != Role.TEACHER) {
            throw new IllegalArgumentException("Only a user with role TEACHER can be linked to a teacher profile");
        }
        if (user.getTeacher() != null) {
            throw new DuplicateResourceException("User account is already linked to a teacher profile");
        }
        if (appUserRepository.existsByTeacher_Id(teacherId)) {
            throw new DuplicateResourceException("Teacher profile is already linked to another user account");
        }

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + teacherId));

        user.setTeacher(teacher);
        AppUser saved = appUserRepository.save(user);
        return toUserProfileResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserProfileResponse> getAllUsers() {
        return appUserRepository.findAll().stream()
                .map(this::toUserProfileResponse)
                .toList();
    }

    private void invalidateActiveStudentInvitations(Long studentId, LocalDateTime now) {
        List<ProfileInvitation> active = profileInvitationRepository.findByStudent_IdAndUsedFalse(studentId);
        for (ProfileInvitation existing : active) {
            existing.setUsed(true);
            existing.setUsedAt(now);
        }
        if (!active.isEmpty()) {
            profileInvitationRepository.saveAll(active);
        }
    }

    private void invalidateActiveTeacherInvitations(Integer teacherId, LocalDateTime now) {
        List<ProfileInvitation> active = profileInvitationRepository.findByTeacher_IdAndUsedFalse(teacherId);
        for (ProfileInvitation existing : active) {
            existing.setUsed(true);
            existing.setUsedAt(now);
        }
        if (!active.isEmpty()) {
            profileInvitationRepository.saveAll(active);
        }
    }

    private String generateInvitationCode() {
        byte[] randomBytes = new byte[24];
        SECURE_RANDOM.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    private UserProfileResponse toUserProfileResponse(AppUser user) {
        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getStudent() != null ? user.getStudent().getId() : null,
                user.getTeacher() != null ? user.getTeacher().getId() : null
        );
    }
}
