package org.example.practice.controller;

import org.example.practice.Entity.ClassRoom;
import org.example.practice.Entity.Student;
import org.example.practice.repository.ClassRoomRepository;
import org.example.practice.service.ClassRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ClassController {

    @Autowired
    private ClassRoomService classRoomService;

    @PostMapping("/api/createClass")
    public ResponseEntity<String> createClasRoom(@RequestBody ClassRoom classRoom) {
        boolean status = classRoomService.createClassRoom(classRoom);

        if(status==true) {
            return new ResponseEntity<>("class room created ", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("class room already exists ", HttpStatus.BAD_REQUEST);
        }

    }


}
