package com.parvus.lms.mapper;

import com.parvus.lms.dto.grade.GradeDto;
import com.parvus.lms.entity.Grade;
import org.springframework.stereotype.Component;

@Component
public class GradeMapper {
    public GradeDto toDto(Grade grade) {

        return new GradeDto(grade.getGradeId(),
                grade.getEnrollment().getCourse().getCourseName(),
                grade.getDescription(),
                grade.getDateOfGiven().toString(),
                grade.getValue());
    }
}
