package org.example.practice.service;

import org.example.practice.Entity.ClassRoom;
import org.example.practice.Entity.Student;
import org.example.practice.repository.ClassRoomRepository;
import org.example.practice.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Optional;

@Service
public class StudentServiceImpl implements StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClassRoomRepository classRoomRepository;

    @Override
    public boolean addStudent(Student student, int classId) {

        if(student.getEmail()==null || student.getPassword()==null || student.getName()==null) {
            return false;
        }
        // Find the classroom using classId
        ClassRoom classRoom = classRoomRepository.findById(classId)
                .orElseThrow(() ->
                        new RuntimeException("ClassRoom not found"));

        // Assign classroom to student
        student.setClassRoom(classRoom);

        // Save student
        studentRepository.save(student);

        return true;
    }

    public boolean deleteStudent(long id) {

        if(studentRepository.existsById((int) id)) {
            studentRepository.deleteById((int) id);
            System.out.println("Student deleted successfully");
            return true;
        } else {
            System.out.println("Student not found");
            return false;
        }
    }

    public List<Student> getAllStudent() {
        return studentRepository.findAll();
    }

    public boolean updateStudent(int id, String email) {
        boolean status = studentRepository.findById(id).isPresent();

        if(status) {
            Student student = studentRepository.findById(id).get();
            student.setEmail(email);
            studentRepository.save(student);
            System.out.println("Student updated successfully");
            return true;
        }else {
            System.out.println("Student not found");
            return false;
        }

    }

    public Optional<Student> getStudentById(long id) {
        return studentRepository.findById((int)id);
    }

    public List<Student> getStudentByName(String name) {
        List<Student> list = studentRepository.findByName(name);
        return list;
    }

    public Optional<Student> getStudentByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    public List<Student> getStudentsByClass(int classId) {
        if(!classRoomRepository.existsById(classId)) {
            throw new RuntimeException("Class room not found");
        }
        return studentRepository.findByClassRoom_Id(classId);
    }

}