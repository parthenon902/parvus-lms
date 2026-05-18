package com.pipoprojects.Petlms.mapper;

import com.pipoprojects.Petlms.dto.enrollment.EnrollmentDto;
import com.pipoprojects.Petlms.entity.Enrollment;
import org.springframework.stereotype.Component;

@Component
public class EnrollmentMapper {
    public EnrollmentDto ToDto(Enrollment enrollment) {

        return EnrollmentDto.builder()
                .enrollmentId(enrollment.getEnrollmentID())
                .courseName(enrollment.getCourse().getCourseName())
                .courseId(enrollment.getCourse().getCourseId())
                .studentId(enrollment.getStudent().getStudentId())
                .studentFullName(enrollment.getStudent().getFirstName() + " " + enrollment.getStudent().getLastName())
                .build();

    }
}
