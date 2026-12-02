package org.example.practice.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.example.practice.DTO.ClassRoomRequest;
import org.example.practice.Entity.ClassRoom;
import org.example.practice.Entity.Student;
import org.example.practice.Entity.Teacher;
import org.example.practice.exception.ResourceNotFoundException;
import org.example.practice.service.ClassRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Validated
public class ClassController {

    @Autowired
    private ClassRoomService classRoomService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/api/createClass")
    public ResponseEntity<String> createClasRoom(@Valid @RequestBody ClassRoomRequest request) {
        Integer teacherId = request.resolveTeacherId();
        if (teacherId == null) {
            throw new IllegalArgumentException("Teacher ID is required");
        }

        ClassRoom classRoom = new ClassRoom();
        classRoom.setClassName(request.getClassName());
        classRoom.setSectionName(request.getSectionName());

        Teacher teacher = new Teacher();
        teacher.setId(teacherId);
        classRoom.setTeacher(teacher);

        classRoomService.createClassRoom(classRoom);
        return new ResponseEntity<>("class room created ", HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/api/deleteClass/{id}")
    public ResponseEntity<String> deleteClassRoom(
            @PathVariable @Positive(message = "ClassRoom ID must be positive") int id) {
        classRoomService.deleteClassRoom(id);
        return new ResponseEntity<>("class room deleted ", HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/getAllClassRoom")
    public List<ClassRoom> getAllClassRoom() {
        return classRoomService.getAllClassRoom();
    }

    @PreAuthorize("hasRole('ADMIN') or @accessControlService.isTeacherAssignedToClass(#id)")
    @GetMapping("/api/getClassRoomById/{id}")
    public ResponseEntity<ClassRoom> getClassRoomById(
            @PathVariable @Positive(message = "ClassRoom ID must be positive") int id) {
        ClassRoom classRoom = classRoomService.getClassRoomById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ClassRoom not found with id: " + id));
        return ResponseEntity.ok(classRoom);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/getClassRoomByClassName/{className}")
    public List<ClassRoom> getClassRoomByClassName(
            @PathVariable @NotBlank(message = "Class name is required") String className) {
        return classRoomService.getClassRoomByClassName(className);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/getClassRoomBySectionName/{sectionName}")
    public List<ClassRoom> getClassRoomBySectionName(
            @PathVariable @NotBlank(message = "Section name is required") String sectionName) {
        return classRoomService.getClassRoomBySectionName(sectionName);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/api/classId:/{classId}/teacherId:/{teacherId}")
    public ResponseEntity<String> assignClassTeacher(
            @PathVariable @Positive(message = "ClassRoom ID must be positive") int classId,
            @PathVariable @Positive(message = "Teacher ID must be positive") int teacherId) {
        classRoomService.assignClassTeacher(classId, teacherId);
        return new ResponseEntity<>("class room updated ", HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN') or @accessControlService.isTeacherAssignedToClass(#classRoomId)")
    @GetMapping("/api/classes:/{classRoomId}/students")
    public ResponseEntity<List<Student>> getStudentsByClass(
            @PathVariable @Positive(message = "ClassRoom ID must be positive") int classRoomId) {
        return ResponseEntity.ok(classRoomService.getStudentsByClass(classRoomId));
    }

    @PreAuthorize("hasRole('TEACHER')")
    @GetMapping("/api/classes/my")
    public ResponseEntity<List<ClassRoom>> getMyAssignedClassRooms() {
        return ResponseEntity.ok(classRoomService.getMyAssignedClassRooms());
    }

}
