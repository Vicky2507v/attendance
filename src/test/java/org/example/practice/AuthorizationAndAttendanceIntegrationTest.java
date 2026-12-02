package org.example.practice;

import org.example.practice.Entity.AppUser;
import org.example.practice.Entity.Attendance;
import org.example.practice.Entity.AttendanceStatus;
import org.example.practice.Entity.ClassRoom;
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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class AuthorizationAndAttendanceIntegrationTest {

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

    private MockMvc mockMvc;

    private Teacher teacherA;
    private Teacher teacherB;
    private ClassRoom classA;
    private ClassRoom classB;
    private Student studentA1;
    private Student studentA2;
    private Student studentB1;

    private String adminToken;
    private String teacherAToken;
    private String teacherBToken;
    private String studentA1Token;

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

        teacherA = saveTeacher("Teacher A", "teachera@school.edu", "1111111111", "Math");
        teacherB = saveTeacher("Teacher B", "teacherb@school.edu", "2222222222", "Physics");

        classA = saveClassRoom("10", "A", teacherA);
        classB = saveClassRoom("10", "B", teacherB);

        studentA1 = saveStudent("Student A1", "studenta1@school.edu", classA);
        studentA2 = saveStudent("Student A2", "studenta2@school.edu", classA);
        studentB1 = saveStudent("Student B1", "studentb1@school.edu", classB);

        saveUser("admin@school.edu", "Admin@123", Role.ADMIN, null, null);
        saveUser("teachera@school.edu", "Teacher@123", Role.TEACHER, null, teacherA);
        saveUser("teacherb@school.edu", "Teacher@123", Role.TEACHER, null, teacherB);
        saveUser("studenta1@school.edu", "Student@123", Role.STUDENT, studentA1, null);

        adminToken = login("admin@school.edu", "Admin@123");
        teacherAToken = login("teachera@school.edu", "Teacher@123");
        teacherBToken = login("teacherb@school.edu", "Teacher@123");
        studentA1Token = login("studenta1@school.edu", "Student@123");
    }

    private Teacher saveTeacher(String name, String email, String phone, String subject) {
        Teacher t = new Teacher();
        t.setName(name);
        t.setEmail(email);
        t.setPhone(phone);
        t.setSubject(subject);
        t.setExperience(5);
        return teacherRepository.save(t);
    }

    private ClassRoom saveClassRoom(String className, String section, Teacher teacher) {
        ClassRoom c = new ClassRoom();
        c.setClassName(className);
        c.setSectionName(section);
        c.setTeacher(teacher);
        return classRoomRepository.save(c);
    }

    private Student saveStudent(String name, String email, ClassRoom classRoom) {
        Student s = new Student();
        s.setName(name);
        s.setEmail(email);
        s.setPassword(passwordEncoder.encode("Student@123"));
        s.setClassRoom(classRoom);
        return studentRepository.save(s);
    }

    private void saveUser(String email, String rawPass, Role role, Student student, Teacher teacher) {
        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPass));
        user.setRole(role);
        user.setStudent(student);
        user.setTeacher(teacher);
        appUserRepository.save(user);
    }

    private String login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    void shouldEnforceRoleBasedAccessControlAcrossEndpoints() throws Exception {
        // ADMIN can view all students & teachers
        mockMvc.perform(get("/api/getAllStudent").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        mockMvc.perform(get("/api/getAllTeacher").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // TEACHER cannot perform admin operations
        mockMvc.perform(get("/api/getAllStudent").header("Authorization", "Bearer " + teacherAToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/deleteStudent/" + studentA1.getId()).header("Authorization", "Bearer " + teacherAToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/createClass")
                        .header("Authorization", "Bearer " + teacherAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("className", "12", "sectionName", "A", "teacherId", teacherA.getId()))))
                .andExpect(status().isForbidden());

        // TEACHER can access assigned class & its students, but NOT unassigned class
        mockMvc.perform(get("/api/classes:/" + classA.getId() + "/students").header("Authorization", "Bearer " + teacherAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
        mockMvc.perform(get("/api/classes:/" + classB.getId() + "/students").header("Authorization", "Bearer " + teacherAToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/classes/my").header("Authorization", "Bearer " + teacherAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // STUDENT can access own record, but NOT other students, teachers, or admin APIs
        mockMvc.perform(get("/api/getStudentById/" + studentA1.getId()).header("Authorization", "Bearer " + studentA1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("studenta1@school.edu"))
                .andExpect(jsonPath("$.password").doesNotExist());
        mockMvc.perform(get("/api/getStudentById/" + studentA2.getId()).header("Authorization", "Bearer " + studentA1Token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/getAllTeacher").header("Authorization", "Bearer " + studentA1Token))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldMarkUpdateAndValidateAttendanceWithAuditAndBusinessRules() throws Exception {
        LocalDate today = LocalDate.now();

        // Teacher A marks attendance for studentA1 in assigned classA -> 200
        mockMvc.perform(post("/api/attendance/mark")
                        .header("Authorization", "Bearer " + teacherAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", studentA1.getId(),
                                "attendanceDate", today.toString(),
                                "status", "PRESENT"
                        ))))
                .andExpect(status().isOk());

        // Duplicate attendance -> 409 Conflict
        mockMvc.perform(post("/api/attendance/mark")
                        .header("Authorization", "Bearer " + teacherAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", studentA1.getId(),
                                "attendanceDate", today.toString(),
                                "status", "ABSENT"
                        ))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // Teacher A cannot mark attendance for studentB1 (unassigned class) -> 403
        mockMvc.perform(post("/api/attendance/mark")
                        .header("Authorization", "Bearer " + teacherAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", studentB1.getId(),
                                "attendanceDate", today.toString(),
                                "status", "PRESENT"
                        ))))
                .andExpect(status().isForbidden());

        // Student cannot mark attendance -> 403
        mockMvc.perform(post("/api/attendance/mark")
                        .header("Authorization", "Bearer " + studentA1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", studentA1.getId(),
                                "attendanceDate", today.minusDays(1).toString(),
                                "status", "PRESENT"
                        ))))
                .andExpect(status().isForbidden());

        // Future attendance rejected -> 400
        mockMvc.perform(post("/api/attendance/mark")
                        .header("Authorization", "Bearer " + teacherAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", studentA2.getId(),
                                "attendanceDate", today.plusDays(1).toString(),
                                "status", "PRESENT"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.attendanceDate").exists());

        // Teacher backdated attendance > 7 days rejected -> 403
        mockMvc.perform(post("/api/attendance/mark")
                        .header("Authorization", "Bearer " + teacherAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", studentA2.getId(),
                                "attendanceDate", today.minusDays(15).toString(),
                                "status", "PRESENT"
                        ))))
                .andExpect(status().isForbidden());

        // Admin backdated attendance > 7 days allowed -> 200
        mockMvc.perform(post("/api/attendance/mark")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", studentA2.getId(),
                                "attendanceDate", today.minusDays(15).toString(),
                                "status", "ABSENT"
                        ))))
                .andExpect(status().isOk());

        Attendance saved = attendanceRepository.findByStudent_Id(studentA1.getId()).get(0);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getCreatedBy()).isEqualTo("teachera@school.edu");

        // Teacher B cannot update Teacher A's student's attendance -> 403
        mockMvc.perform(put("/api/attendance/update/" + saved.getId())
                        .header("Authorization", "Bearer " + teacherBToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "ABSENT"))))
                .andExpect(status().isForbidden());

        // Teacher A updates own class student's attendance -> 200 and updatedBy set
        mockMvc.perform(put("/api/attendance/update/" + saved.getId())
                        .header("Authorization", "Bearer " + teacherAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "ABSENT"))))
                .andExpect(status().isOk());

        Attendance updated = attendanceRepository.findById(saved.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(AttendanceStatus.ABSENT);
        assertThat(updated.getUpdatedBy()).isEqualTo("teachera@school.edu");

        // Teacher cannot delete attendance -> 403; Admin can -> 200
        mockMvc.perform(delete("/api/attendance/" + saved.getId()).header("Authorization", "Bearer " + teacherAToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/attendance/" + saved.getId()).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void shouldCalculateReportsAndHandleZeroAttendanceWithoutDivisionByZero() throws Exception {
        LocalDate today = LocalDate.now();
        int year = today.getYear();
        int month = today.getMonthValue();

        // Zero attendance check for studentA1 -> 0.0%
        mockMvc.perform(get("/api/reports/attendance/me/percentage")
                        .header("Authorization", "Bearer " + studentA1Token))
                .andExpect(status().isOk())
                .andExpect(content().string("0.0"));

        mockMvc.perform(get("/api/reports/attendance/me/monthly")
                        .param("year", String.valueOf(year))
                        .param("month", String.valueOf(month))
                        .header("Authorization", "Bearer " + studentA1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDays").value(0))
                .andExpect(jsonPath("$.attendancePercentage").value(0.0));

        // Student cannot read another student's report -> 403
        mockMvc.perform(get("/api/reports/attendance/student/" + studentA2.getId() + "/monthly")
                        .param("year", String.valueOf(year))
                        .param("month", String.valueOf(month))
                        .header("Authorization", "Bearer " + studentA1Token))
                .andExpect(status().isForbidden());

        // Mark 1 PRESENT and 1 ABSENT for studentA1
        mockMvc.perform(post("/api/attendance/mark")
                        .header("Authorization", "Bearer " + teacherAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", studentA1.getId(),
                                "attendanceDate", today.toString(),
                                "status", "PRESENT"
                        ))))
                .andExpect(status().isOk());

        LocalDate otherDayInMonth = today.getDayOfMonth() > 1 ? today.minusDays(1) : today;
        if (!otherDayInMonth.equals(today)) {
            mockMvc.perform(post("/api/attendance/mark")
                            .header("Authorization", "Bearer " + teacherAToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of(
                                    "studentId", studentA1.getId(),
                                    "attendanceDate", otherDayInMonth.toString(),
                                    "status", "ABSENT"
                            ))))
                    .andExpect(status().isOk());
        }

        // Daily & Class summary endpoints
        mockMvc.perform(get("/api/reports/attendance/daily")
                        .param("date", today.toString())
                        .header("Authorization", "Bearer " + teacherAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.presentCount").value(1))
                .andExpect(jsonPath("$.attendancePercentage").value(100.0));

        mockMvc.perform(get("/api/reports/attendance/class/" + classA.getId() + "/summary")
                        .param("year", String.valueOf(year))
                        .param("month", String.valueOf(month))
                        .header("Authorization", "Bearer " + teacherAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStudents").value(2))
                .andExpect(jsonPath("$.studentReports", hasSize(2)));
    }

    @Test
    void shouldReturnConsistentValidationAndNotFoundErrorResponses() throws Exception {
        // Student not found -> 404
        mockMvc.perform(get("/api/getStudentById/999999").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message", containsString("999999")));

        // Teacher not found -> 404
        mockMvc.perform(get("/api/getTeacherById/999999").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // Invalid DTO body -> 400 with fieldErrors
        mockMvc.perform(post("/api/addTeacher")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "",
                                "email", "not-an-email",
                                "phone", "12",
                                "subject", "",
                                "experience", -1
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.experience").exists());

        // Malformed JSON / invalid date -> 400
        mockMvc.perform(post("/api/attendance/mark")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\": 1, \"attendanceDate\": \"bad-date\", \"status\": \"PRESENT\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // Invalid month parameter -> 400
        mockMvc.perform(get("/api/reports/attendance/monthly")
                        .param("year", "2026")
                        .param("month", "13")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
