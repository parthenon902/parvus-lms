package com.pipoprojects.Petlms.mapper;

import com.pipoprojects.Petlms.dto.student.ClassmatesDto;
import com.pipoprojects.Petlms.dto.student.StudentDto;
import com.pipoprojects.Petlms.entity.Student;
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
