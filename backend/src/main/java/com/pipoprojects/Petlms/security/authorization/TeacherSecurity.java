package com.pipoprojects.Petlms.security.authorization;

import com.pipoprojects.Petlms.repository.CourseRepository;
import com.pipoprojects.Petlms.security.CustomPrincipal;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("teacherSecurity")
@AllArgsConstructor
public class TeacherSecurity {

    private final CourseRepository courseRepository;

    public boolean isCourseOwner(Authentication authentication, int courseId) {

        if (authentication == null || !(authentication.getPrincipal() instanceof CustomPrincipal)) {
            return false;
        }

        CustomPrincipal principal = (CustomPrincipal) authentication.getPrincipal();

        return courseRepository.existsByCourseIdAndTeacher_TeacherId(courseId, principal.getProfileId());
    }
}
