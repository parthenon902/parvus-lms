package com.pipoprojects.Petlms.security.authorization;

import com.pipoprojects.Petlms.repository.CourseRepository;
import com.pipoprojects.Petlms.repository.EnrollmentRepository;
import com.pipoprojects.Petlms.security.CustomPrincipal;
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

        // Проверяем, что текущий пользователь (учитель) является владельцем этого курса
        if(!courseRepository.existsByCourseIdAndTeacher_TeacherId(courseId, teacherPrincipal.getProfileId())) {
            return false;
        }
        
        // Проверяем, что студент действительно записан на этот курс
        if(!enrollmentRepository.existsByStudent_StudentIdAndCourse_CourseId(studentId, courseId)) {
            return false;
        }
        
        return true;
    }
}
