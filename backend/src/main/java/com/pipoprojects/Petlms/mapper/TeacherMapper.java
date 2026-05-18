package com.pipoprojects.Petlms.mapper;

import com.pipoprojects.Petlms.dto.teacher.TeacherDto;
import com.pipoprojects.Petlms.entity.Teacher;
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
