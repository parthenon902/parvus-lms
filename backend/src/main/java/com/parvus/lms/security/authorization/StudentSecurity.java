package com.parvus.lms.security.authorization;

import com.parvus.lms.repository.EnrollmentRepository;
import com.parvus.lms.security.CustomPrincipal;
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

        return enrollmentRepository.existsByStudent_StudentIdAndCourse_CourseId(principal.getProfileId(), courseId);
    }
}
