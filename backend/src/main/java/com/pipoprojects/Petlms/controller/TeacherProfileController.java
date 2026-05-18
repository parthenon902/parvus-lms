package com.pipoprojects.Petlms.controller;


import com.pipoprojects.Petlms.dto.enrollment.EnrollmentDto;
import com.pipoprojects.Petlms.dto.grade.GradeDto;
import com.pipoprojects.Petlms.dto.teacher.TeacherDto;
import com.pipoprojects.Petlms.service.EnrollmentService;
import com.pipoprojects.Petlms.service.GradeService;
import com.pipoprojects.Petlms.service.TeacherService;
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
