package com.parvus.lms.security.authorization;

import com.parvus.lms.repository.CourseRepository;
import com.parvus.lms.repository.EnrollmentRepository;
import com.parvus.lms.security.CustomPrincipal;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("gradeSecurity")
@AllArgsConstructor
public class GradeSecurity {
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    
    public boolean canGrade(Authentication authentication, int courseId, int studentId) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomPrincipal)) {
            return false;
        }

        CustomPrincipal teacherPrincipal = (CustomPrincipal) authentication.getPrincipal();

        if(!courseRepository.existsByCourseIdAndTeacher_TeacherId(courseId, teacherPrincipal.getProfileId())) {
            return false;
        }

        if(!enrollmentRepository.existsByStudent_StudentIdAndCourse_CourseId(studentId, courseId)) {
            return false;
        }
        
        return true;
    }
}
