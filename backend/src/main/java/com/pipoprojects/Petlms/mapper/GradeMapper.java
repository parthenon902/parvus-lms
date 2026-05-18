package com.pipoprojects.Petlms.mapper;

import com.pipoprojects.Petlms.dto.grade.GradeDto;
import com.pipoprojects.Petlms.entity.Grade;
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
