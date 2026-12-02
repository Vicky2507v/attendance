package org.example.practice.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class ClassRoomRequest {

    @NotBlank(message = "Class name is required")
    @Size(max = 20, message = "Class name must not exceed 20 characters")
    private String className;

    @NotBlank(message = "Section name is required")
    @Size(max = 10, message = "Section name must not exceed 10 characters")
    private String sectionName;

    @Positive(message = "Teacher ID must be positive")
    private Integer teacherId;

    @Valid
    private TeacherRef teacher;

    public Integer resolveTeacherId() {
        if (teacherId != null) {
            return teacherId;
        }
        return teacher != null ? teacher.getId() : null;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getSectionName() {
        return sectionName;
    }

    public void setSectionName(String sectionName) {
        this.sectionName = sectionName;
    }

    public Integer getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Integer teacherId) {
        this.teacherId = teacherId;
    }

    public TeacherRef getTeacher() {
        return teacher;
    }

    public void setTeacher(TeacherRef teacher) {
        this.teacher = teacher;
    }

    public static class TeacherRef {
        @Positive(message = "Teacher ID must be positive")
        private Integer id;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }
    }
}
