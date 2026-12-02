package org.example.practice;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.example.practice.Entity.AppUser;
import org.example.practice.Entity.ClassRoom;
import org.example.practice.Entity.ProfileInvitation;
import org.example.practice.Entity.Role;
import org.example.practice.Entity.Student;
import org.example.practice.Entity.Teacher;
import org.example.practice.repository.AppUserRepository;
import org.example.practice.repository.AttendanceRepository;
import org.example.practice.repository.ClassRoomRepository;
import org.example.practice.repository.ProfileInvitationRepository;
import org.example.practice.repository.StudentRepository;
import org.example.practice.repository.TeacherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class AuthAndProfileLinkingIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private ProfileInvitationRepository invitationRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClassRoomRepository classRoomRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Value("${jwt.secret}")
    private String jwtSecret;

    private MockMvc mockMvc;
    private Teacher teacher;
    private ClassRoom classRoom;
    private Student student;
    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        attendanceRepository.deleteAll();
        invitationRepository.deleteAll();
        appUserRepository.deleteAll();
        studentRepository.deleteAll();
        classRoomRepository.deleteAll();
        teacherRepository.deleteAll();

        teacher = new Teacher();
        teacher.setName("Alan Turing");
        teacher.setEmail("alan@school.edu");
        teacher.setPhone("9876543210");
        teacher.setSubject("Computer Science");
        teacher.setExperience(8);
        teacher = teacherRepository.save(teacher);

        classRoom = new ClassRoom();
        classRoom.setClassName("10");
        classRoom.setSectionName("A");
        classRoom.setTeacher(teacher);
        classRoom = classRoomRepository.save(classRoom);

        student = new Student();
        student.setName("Ada Lovelace");
        student.setEmail("ada@school.edu");
        student.setPassword(passwordEncoder.encode("Ada@1234"));
        student.setClassRoom(classRoom);
        student = studentRepository.save(student);

        AppUser admin = new AppUser();
        admin.setEmail("admin@school.edu");
        admin.setPassword(passwordEncoder.encode("Admin@123"));
        admin.setRole(Role.ADMIN);
        appUserRepository.save(admin);

        adminToken = loginAndGetToken("admin@school.edu", "Admin@123");
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("token").asText();
    }

    private String createInvitation(Role role, Long studentId, Integer teacherId) throws Exception {
        Map<String, Object> body = studentId != null
                ? Map.of("role", role.name(), "studentId", studentId)
                : Map.of("role", role.name(), "teacherId", teacherId);

        MvcResult result = mockMvc.perform(post("/api/admin/invitations")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("invitationCode").asText();
    }

    @Test
    void shouldRegisterAndLinkStudentWithValidInvitationAndFetchProfile() throws Exception {
        String code = createInvitation(Role.STUDENT, student.getId(), null);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "ada@school.edu",
                                "password", "StrongPass123",
                                "role", "STUDENT",
                                "studentId", student.getId(),
                                "invitationCode", code
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ada@school.edu"))
                .andExpect(jsonPath("$.role").value("STUDENT"));

        String studentToken = loginAndGetToken("ada@school.edu", "StrongPass123");

        mockMvc.perform(get("/api/profile/me")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ada@school.edu"))
                .andExpect(jsonPath("$.studentId").value(student.getId()))
                .andExpect(jsonPath("$.password").doesNotExist());

        mockMvc.perform(get("/api/profile/me/student")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ada Lovelace"))
                .andExpect(jsonPath("$.className").value("10"))
                .andExpect(jsonPath("$.classTeacherName").value("Alan Turing"));
    }

    @Test
    void shouldRegisterAndLinkTeacherWithValidInvitationAndFetchProfile() throws Exception {
        String code = createInvitation(Role.TEACHER, null, teacher.getId());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "alan@school.edu",
                                "password", "TeacherPass123",
                                "role", "TEACHER",
                                "teacherId", teacher.getId(),
                                "invitationCode", code
                        ))))
                .andExpect(status().isCreated());

        String teacherToken = loginAndGetToken("alan@school.edu", "TeacherPass123");

        mockMvc.perform(get("/api/profile/me/teacher")
                        .header("Authorization", "Bearer " + teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alan Turing"))
                .andExpect(jsonPath("$.assignedClassRooms[0].className").value("10"));
    }

    @Test
    void shouldRejectPublicAdminRegistration() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "hacker@school.edu",
                                "password", "StrongPass123",
                                "role", "ADMIN",
                                "invitationCode", "any-code"
                        ))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("ADMIN")));
    }

    @Test
    void shouldRejectRegistrationWithEmailMismatchOrInvalidOrExpiredInvitation() throws Exception {
        String code = createInvitation(Role.STUDENT, student.getId(), null);

        // Email mismatch
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "impostor@school.edu",
                                "password", "StrongPass123",
                                "role", "STUDENT",
                                "studentId", student.getId(),
                                "invitationCode", code
                        ))))
                .andExpect(status().isForbidden());

        // Invalid invitation code
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "ada@school.edu",
                                "password", "StrongPass123",
                                "role", "STUDENT",
                                "studentId", student.getId(),
                                "invitationCode", "invalid-code"
                        ))))
                .andExpect(status().isBadRequest());

        // Expired invitation code
        ProfileInvitation expired = invitationRepository.findByInvitationCode(code).orElseThrow();
        expired.setExpiresAt(LocalDateTime.now().minusMinutes(5));
        invitationRepository.save(expired);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "ada@school.edu",
                                "password", "StrongPass123",
                                "role", "STUDENT",
                                "studentId", student.getId(),
                                "invitationCode", code
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("expired")));
    }

    @Test
    void shouldRejectDuplicateEmailAndDuplicateProfileLinking() throws Exception {
        String code = createInvitation(Role.STUDENT, student.getId(), null);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "ada@school.edu",
                                "password", "StrongPass123",
                                "role", "STUDENT",
                                "studentId", student.getId(),
                                "invitationCode", code
                        ))))
                .andExpect(status().isCreated());

        // Duplicate email registration -> 409
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "ada@school.edu",
                                "password", "StrongPass123",
                                "role", "STUDENT",
                                "studentId", student.getId(),
                                "invitationCode", code
                        ))))
                .andExpect(status().isConflict());

        // Attempting to issue another invitation for already-linked student -> 409
        mockMvc.perform(post("/api/admin/invitations")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "role", "STUDENT",
                                "studentId", student.getId()
                        ))))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldRejectInvalidPasswordMissingJwtInvalidJwtAndExpiredJwt() throws Exception {
        // Invalid password -> 401
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "admin@school.edu",
                                "password", "WrongPass"
                        ))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        // Missing JWT -> 401
        mockMvc.perform(get("/api/profile/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.timestamp", notNullValue()));

        // Invalid JWT -> 401
        mockMvc.perform(get("/api/profile/me")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());

        // Expired JWT -> 401
        String expiredJwt = Jwts.builder()
                .subject("admin@school.edu")
                .issuedAt(new Date(System.currentTimeMillis() - 120_000))
                .expiration(new Date(System.currentTimeMillis() - 60_000))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret)))
                .compact();

        mockMvc.perform(get("/api/profile/me")
                        .header("Authorization", "Bearer " + expiredJwt))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldAllowAdminToCreateAnotherAdminAndLinkUnlinkedUser() throws Exception {
        mockMvc.perform(post("/api/admin/users/admin")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "admin2@school.edu",
                                "password", "Admin2@123"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ADMIN"));

        AppUser unlinkedStudentUser = new AppUser();
        unlinkedStudentUser.setEmail("legacy.student@school.edu");
        unlinkedStudentUser.setPassword(passwordEncoder.encode("Pass@1234"));
        unlinkedStudentUser.setRole(Role.STUDENT);
        unlinkedStudentUser = appUserRepository.save(unlinkedStudentUser);

        mockMvc.perform(put("/api/admin/users/" + unlinkedStudentUser.getId() + "/link-student/" + student.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(student.getId()));
    }
}
