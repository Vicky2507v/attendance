package org.example.practice.controller;

import org.example.practice.Entity.ClassRoom;
import org.example.practice.Entity.Student;
import org.example.practice.repository.ClassRoomRepository;
import org.example.practice.repository.StudentRepository;
import org.example.practice.service.ClassRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
public class ClassController {

    @Autowired
    private ClassRoomService classRoomService;

    @Autowired
    private ClassRoomRepository classRoomRepository;

    @Autowired
    private StudentRepository studentRepository;

    @PostMapping("/api/createClass")
    public ResponseEntity<String> createClasRoom(@RequestBody ClassRoom classRoom) {
        boolean status = classRoomService.createClassRoom(classRoom);

        if(status==true) {
            return new ResponseEntity<>("class room created ", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("class room already exists ", HttpStatus.BAD_REQUEST);
        }

    }

    @DeleteMapping("/api/deleteClass/{id}")
    public ResponseEntity<String> deleteClassRoom(@PathVariable int id) {

        if(classRoomService.deleteClassRoom(id)) {
            return new ResponseEntity<>("class room deleted ", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("class room not found ", HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/api/getAllClassRoom")
    public List<ClassRoom> getAllClassRoom() {
        List<ClassRoom> list = classRoomService.getAllClassRoom();
        return list;
    }

    @GetMapping("/api/getClassRoomById/{id}")
    public Optional<ClassRoom> getClassRoomById(@PathVariable int id) {
        return classRoomService.getClassRoomById(id);
    }

    @GetMapping("/api/getClassRoomByClassName/{className}")
    public List<ClassRoom> getClassRoomByClassName(@PathVariable String className) {
        return classRoomService.getClassRoomByClassName(className);
    }

    @GetMapping("/api/getClassRoomBySectionName/{sectionName}")
    public List<ClassRoom> getClassRoomBySectionName(@PathVariable String sectionName) {
        return classRoomService.getClassRoomBySectionName(sectionName);
    }

    @PutMapping("/api/classId:/{classId}/teacherId:/{teacherId}")
    public ResponseEntity<String> assignClassTeacher(@PathVariable int classId, @PathVariable int teacherId) {
        classRoomService.assignClassTeacher(classId, teacherId);
        return new ResponseEntity<>("class room updated ", HttpStatus.OK);
    }

    @GetMapping("/api/classes:/{classRoomId}/students")
    public ResponseEntity<List<Student>> getStudentsByClass(@PathVariable int classRoomId) {
        return ResponseEntity.ok(classRoomService.getStudentsByClass(classRoomId));
    }

}