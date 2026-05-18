package com.pipoprojects.Petlms.security.authorization;

import com.pipoprojects.Petlms.repository.EnrollmentRepository;
import com.pipoprojects.Petlms.security.CustomPrincipal;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("studentSecurity")
@AllArgsConstructor
public class StudentSecurity {

    private final EnrollmentRepository enrollmentRepository;

    public boolean isOwner(Authentication authentication, int requestId) {
        
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomPrincipal)) {
            return false;
        }

        CustomPrincipal principal = (CustomPrincipal) authentication.getPrincipal();

        return principal.getProfileId() == requestId;
    }
    
    public boolean isEnrolledInCourse(Authentication authentication, int courseId) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomPrincipal)) {
            return false;
        }

        CustomPrincipal principal = (CustomPrincipal) authentication.getPrincipal();

        // Проверяем, записан ли текущий студент на этот курс
        return enrollmentRepository.existsByStudent_StudentIdAndCourse_CourseId(principal.getProfileId(), courseId);
    }
}
