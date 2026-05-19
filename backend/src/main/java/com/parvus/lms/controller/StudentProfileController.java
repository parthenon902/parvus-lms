package com.parvus.lms.controller;

import com.parvus.lms.dto.enrollment.EnrollmentDto;
import com.parvus.lms.dto.grade.GradeDto;
import com.parvus.lms.dto.student.StudentDto;
import com.parvus.lms.security.CustomPrincipal;
import com.parvus.lms.service.EnrollmentService;
import com.parvus.lms.service.GradeService;
import com.parvus.lms.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/my-profile/student")
public class StudentProfileController {

    private final StudentService studentService;
    private final GradeService gradeService;
    private final EnrollmentService enrollmentService;

    @Autowired
    public StudentProfileController(StudentService studentService, GradeService gradeService, EnrollmentService enrollmentService) {
        this.studentService = studentService;
        this.gradeService = gradeService;
        this.enrollmentService = enrollmentService;
    }
    
    @GetMapping
    public StudentDto getInfo(Authentication principal) {
        System.out.println(principal.getName());
        return studentService.getStudentByEmail(principal.getName());
    }
    @GetMapping("/enrollments")
    public List<EnrollmentDto> getEnrollments(Principal principal) {
        return enrollmentService.getAllByStudentEmail(principal.getName());
    }
    @GetMapping("/grades")
    public List<GradeDto> getGrades(Principal principal) {
        return gradeService.getAllStudentGradesByEmail(principal.getName());
    }
    @GetMapping("/enrollments/{id}/grades")
    public Page<GradeDto> getGradesByCourseId(@PageableDefault(size = 10, page = 0, direction = Sort.Direction.ASC) Pageable pageable,
                                              @PathVariable("id") int enrollmentId,
                                              Authentication authentication) {
        CustomPrincipal principal = (CustomPrincipal) authentication.getPrincipal();
        return gradeService.getStudentGradesByEnrollmentId(enrollmentId, principal.getProfileId(), pageable);
    }

}
