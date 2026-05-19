package com.parvus.lms.mapper;

import com.parvus.lms.dto.teacher.TeacherDto;
import com.parvus.lms.entity.Teacher;
import org.springframework.stereotype.Component;

@Component
public class TeacherMapper {
    public TeacherDto toDto(Teacher teacher) {
        if (teacher == null) return null;
        
        return TeacherDto.builder()
                .teacherId(teacher.getTeacherId())
                .firstName(teacher.getFirstName())
                .lastName(teacher.getLastName())
                .phoneNumber(teacher.getPhoneNumber())
                .email(teacher.getUserAccount() != null ? teacher.getUserAccount().getEmail() : null)
                .build();
    }
}
