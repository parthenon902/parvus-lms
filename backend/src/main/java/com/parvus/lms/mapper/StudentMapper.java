package com.parvus.lms.mapper;

import com.parvus.lms.dto.student.ClassmatesDto;
import com.parvus.lms.dto.student.StudentDto;
import com.parvus.lms.entity.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {

    public StudentDto toDto(Student student) {
        if (student == null) {
            return null;
        }
        return StudentDto.builder()
                .studentId(student.getStudentId())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .email(student.getUserAccount().getEmail())
                .phoneNumber(student.getPhoneNumber())
                .build();

    }

    public ClassmatesDto toClassmatesDto(Student student) {
        if (student == null) {
            return null;
        }
        return ClassmatesDto.builder()
                .studentId(student.getStudentId())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .build();

    }

    // Если нужно, тут же можно написать обратный метод (из DTO в Entity)
    // public Student toEntity(StudentRegistrationDto dto) { ... }
}
