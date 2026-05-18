package com.pipoprojects.Petlms.controller;

import com.pipoprojects.Petlms.dto.enrollment.EnrollmentDto;
import com.pipoprojects.Petlms.dto.enrollment.EnrollmentRegistrationDto;
import com.pipoprojects.Petlms.dto.grade.GradeRegistrationDto;
import com.pipoprojects.Petlms.dto.teacher.TeacherRegistrationDto;
import com.pipoprojects.Petlms.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final StudentService studentService;
    private final CourseService courseService;
    private final GradeService gradeService;
    private final TeacherService teacherService;
    private final EnrollmentService enrollmentService;

    @Autowired
    public AdminController(StudentService studentService, CourseService courseService, GradeService gradeService,
                           TeacherService teacherService, EnrollmentService enrollmentService) {
        this.courseService = courseService;
        this.studentService = studentService;
        this.gradeService = gradeService;
        this.teacherService = teacherService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/enrollments")
    public Page<EnrollmentDto> getEnrollments(@PageableDefault Pageable pageable) {
        return enrollmentService.getAllEnrollments(pageable);
    }
    @PostMapping("/teachers")
    public ResponseEntity<?> createTeacher(@RequestBody @Valid TeacherRegistrationDto teacherRegistrationDto){
        teacherService.registerNewTeacher(teacherRegistrationDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","Викладача створенно"));
    }

    @PostMapping("/enrollments")
    public ResponseEntity<?> createEnrollment(@RequestBody @Valid EnrollmentRegistrationDto enrollmentRegistrationDto) {
        enrollmentService.registerNewEnrollment(enrollmentRegistrationDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Запис створенно"));
    }

    @PostMapping("/grades")
    public ResponseEntity<?> createGrade(@RequestBody @Valid GradeRegistrationDto gradeRegistrationDto,
                                         Principal principal) {
        gradeService.registerNewGrade(gradeRegistrationDto, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Оцінку додано"));
    }

    @GetMapping("/courses/selector")
    public ResponseEntity<?> getAllCourses(@PageableDefault(size = 10, page = 0) Pageable pageable,
                                           @RequestParam(required = false) String search) {
        return ResponseEntity.ok(courseService.getAll(pageable, search));
    }

}
