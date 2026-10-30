package com.parvus.lms.security.authorization;

import com.parvus.lms.entity.Course;
import com.parvus.lms.repository.CourseModuleRepository;
import com.parvus.lms.repository.CourseRepository;
import com.parvus.lms.repository.ModuleRepository;
import com.parvus.lms.security.CustomPrincipal;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("teacherSecurity")
@AllArgsConstructor
public class TeacherSecurity {

    private final CourseRepository courseRepository;

    private final CourseModuleRepository moduleRepository;

    public boolean isCourseOwner(Authentication authentication, int courseId) {

        if (authentication == null || !(authentication.getPrincipal() instanceof CustomPrincipal)) {
            return false;
        }

        CustomPrincipal principal = (CustomPrincipal) authentication.getPrincipal();

        return courseRepository.existsByCourseIdAndTeacher_TeacherId(courseId, principal.getProfileId());
    }

    public boolean isModuleOwner(Authentication authentication, long moduleId) {

        if (authentication == null || !(authentication.getPrincipal() instanceof CustomPrincipal)) {
            return false;
        }

       int courseId = moduleRepository.findCourseIdByModuleId(moduleId).orElseThrow(() -> new RuntimeException("sus"));

        return isCourseOwner(authentication, courseId);
    }
}
