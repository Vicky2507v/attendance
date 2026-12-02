package org.example.practice.service;

import org.example.practice.DTO.AuthResponse;
import org.example.practice.DTO.LoginRequest;
import org.example.practice.DTO.RegisterRequest;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final ProfileInvitationRepository profileInvitationRepository;

    public AuthServiceImpl(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            CustomUserDetailsService userDetailsService,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            ProfileInvitationRepository profileInvitationRepository) {

        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.profileInvitationRepository = profileInvitationRepository;
    }

    @Override
    @Transactional
    public AuthResponse registerUser(RegisterRequest request) {

        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (request.getRole() == null) {
            throw new IllegalArgumentException("Role is required");
        }

        if (request.getRole() == Role.ADMIN) {
            throw new AccessDeniedException("Public ADMIN registration is not allowed");
        }

        if (appUserRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email already registered");
        }

        ProfileInvitation invitation = profileInvitationRepository
                .findByInvitationCode(request.getInvitationCode().trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid invitation code"));

        if (invitation.isUsed()) {
            throw new IllegalArgumentException("Invitation code has already been used");
        }

        if (invitation.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invitation code has expired");
        }

        if (invitation.getRole() != request.getRole()) {
            throw new IllegalArgumentException("Invitation code does not match requested role");
        }

        if (!invitation.getEmail().equalsIgnoreCase(normalizedEmail)) {
            throw new AccessDeniedException("Email does not match invitation");
        }

        AppUser user = new AppUser();
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());

        if (request.getRole() == Role.STUDENT) {
            if (request.getStudentId() == null || request.getTeacherId() != null) {
                throw new IllegalArgumentException("Provide only a studentId for STUDENT registration");
            }

            Student student = studentRepository.findById(request.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student profile not found with id: " + request.getStudentId()));

            if (invitation.getStudent() == null || !invitation.getStudent().getId().equals(student.getId())) {
                throw new AccessDeniedException("Invitation code does not belong to this student profile");
            }

            if (student.getEmail() == null || !student.getEmail().equalsIgnoreCase(normalizedEmail)) {
                throw new AccessDeniedException("Email does not match student profile");
            }

            if (appUserRepository.existsByStudent_Id(student.getId())) {
                throw new DuplicateResourceException("Student profile is already linked");
            }

            user.setStudent(student);
        } else if (request.getRole() == Role.TEACHER) {
            if (request.getTeacherId() == null || request.getStudentId() != null) {
                throw new IllegalArgumentException("Provide only a teacherId for TEACHER registration");
            }

            int teacherId;
            try {
                teacherId = Math.toIntExact(request.getTeacherId());
            } catch (ArithmeticException ex) {
                throw new IllegalArgumentException("Invalid teacher ID");
            }

            Teacher teacher = teacherRepository.findById(teacherId)
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher profile not found with id: " + teacherId));

            if (invitation.getTeacher() == null || invitation.getTeacher().getId() != teacher.getId()) {
                throw new AccessDeniedException("Invitation code does not belong to this teacher profile");
            }

            if (!teacher.getEmail().equalsIgnoreCase(normalizedEmail)) {
                throw new AccessDeniedException("Email does not match teacher profile");
            }

            if (appUserRepository.existsByTeacher_Id(teacher.getId())) {
                throw new DuplicateResourceException("Teacher profile is already linked");
            }

            user.setTeacher(teacher);
        }

        appUserRepository.save(user);

        invitation.setUsed(true);
        invitation.setUsedAt(LocalDateTime.now());
        profileInvitationRepository.save(invitation);

        return new AuthResponse(
                "Registration successful",
                user.getEmail(),
                user.getRole(),
                null
        );
    }

    @Override
    public AuthResponse loginUser(LoginRequest request) {

        String normalizedEmail = request.getEmail().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        normalizedEmail,
                        request.getPassword()
                )
        );

        var userDetails = userDetailsService.loadUserByUsername(normalizedEmail);
        String token = jwtService.generateToken(userDetails);

        AppUser user = appUserRepository
                .findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return new AuthResponse(
                "Login successful",
                user.getEmail(),
                user.getRole(),
                token
        );
    }
}
