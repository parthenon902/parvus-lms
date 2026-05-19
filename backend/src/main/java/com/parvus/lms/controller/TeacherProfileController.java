package com.parvus.lms.controller;


import com.parvus.lms.dto.enrollment.EnrollmentDto;
import com.parvus.lms.dto.grade.GradeDto;
import com.parvus.lms.dto.teacher.TeacherDto;
import com.parvus.lms.service.EnrollmentService;
import com.parvus.lms.service.GradeService;
import com.parvus.lms.service.TeacherService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/my-profile/teacher")
@AllArgsConstructor
public class TeacherProfileController {

    private final TeacherService teacherService;
    private final EnrollmentService enrollmentService;
    private final GradeService gradeService;

    @GetMapping("/info")
    public TeacherDto getProfile(Principal principal){
        return teacherService.getTeacherByEmail(principal.getName());
    }
    @GetMapping("/enrollments")
    public List<EnrollmentDto> getEnrollments(Principal principal){
        return enrollmentService.getTeacherEnrollmentsByEmail(principal.getName());
    }
    @GetMapping("/grades")
    public List<GradeDto> getGrades(Principal principal){
        return gradeService.getAllTeacherGradesByEmail(principal.getName());
    }
}
