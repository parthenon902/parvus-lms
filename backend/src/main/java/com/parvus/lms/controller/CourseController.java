package com.parvus.lms.controller;

import com.parvus.lms.dto.course.CourseDto;
import com.parvus.lms.dto.course.CourseRegistrationDto;
import com.parvus.lms.dto.enrollment.EnrollmentDto;
import com.parvus.lms.dto.enrollment.EnrollmentRegistrationDto;
import com.parvus.lms.dto.grade.GradeDto;
import com.parvus.lms.dto.grade.GradeRegistrationByStudentIdDto;
import com.parvus.lms.dto.statistic.CourseStudentStatisticsDto;
import com.parvus.lms.dto.student.ClassmatesDto;
import com.parvus.lms.security.CustomPrincipal;
import com.parvus.lms.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final GradeService gradeService;
    private final StudentService studentService;
    private final EnrollmentService enrollmentService;
    private final StatisticsService statisticsService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody @Valid CourseRegistrationDto courseRegistrationDto) {
        courseService.registerNewCourse(courseRegistrationDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Курс створенно"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<?> getAll(@PageableDefault(size = 10, page = 0, direction = Sort.Direction.ASC) Pageable pageable,
                                    @RequestParam(required = false) String search) {
        return ResponseEntity.ok(courseService.getAll(pageable, search));
    }

    @GetMapping("/{id}")
    public CourseDto getById(@PathVariable int id) {
        return courseService.getById(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/grades")
    public ResponseEntity<?> getStudentGradesByCourseId(@PathVariable int id,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "10") int size,
                                                        Principal principal) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(gradeService.getStudentCourseGrades(id,
                studentService.getStudentIdByEmail(principal.getName()),
                pageable)
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping
    public ResponseEntity<?> update(@RequestBody @Valid CourseDto courseDto) {
        courseService.update(courseDto);
        return ResponseEntity.ok(Map.of("message", "updated"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable int id) {
        courseService.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "deleted"));
    }

    @PreAuthorize("hasRole('ADMIN') OR (hasRole('TEACHER') AND @teacherSecurity.isCourseOwner(#authentication, #id))")
    @GetMapping("/{id}/enrollments")
    public Page<EnrollmentDto> getAllEnrollments(@PageableDefault(size = 10, page = 0, direction = Sort.Direction.ASC) Pageable pageable,
                                                 @PathVariable int id,
                                                 @RequestParam(required = false) String search,
                                                 Authentication authentication) {

       return enrollmentService.getEnrollmentsByTeacherEmailAndCourseId(authentication.getName(), id, pageable);

    }

    @PreAuthorize("hasRole('ADMIN') OR (hasRole('TEACHER') AND @teacherSecurity.isCourseOwner(#authentication, #id)) OR (hasRole('STUDENT') AND @studentSecurity.isEnrolledInCourse(#authentication, #id))")
    @GetMapping("/{id}/classmates")
    public Page<ClassmatesDto> getAllClassmates(@PageableDefault(size = 10, page = 0, direction = Sort.Direction.ASC) Pageable pageable,
                                                @PathVariable int id,
                                                @RequestParam(required = false) String search,
                                                Authentication authentication) { // Добавили Authentication для проверки прав
        return studentService.getClassmates(id, pageable);
    }

    @PreAuthorize("hasRole('ADMIN') OR (hasRole('TEACHER') AND @teacherSecurity.isCourseOwner(#authentication, #id))")
    @GetMapping("/{id}/classmates/{studentId}/grades")
    public Page<GradeDto> getStudentGradesByTeacher(@PageableDefault(size = 10, page = 0, direction = Sort.Direction.ASC) Pageable pageable,
                                           @PathVariable int id,
                                           @PathVariable int studentId,
                                           @RequestParam(required = false) String search,
                                           Authentication authentication) { // Добавили Authentication
        return gradeService.getStudentCourseGrades(id, studentId, pageable);
    }

    @PreAuthorize("hasRole('STUDENT') AND @studentSecurity.isEnrolledInCourse(#authentication, #id)")
    @GetMapping("/{id}/my/grades")
    public Page<GradeDto> getStudentGradesByStudent(@PageableDefault(size = 10, page = 0, direction = Sort.Direction.ASC) Pageable pageable,
                                                    @PathVariable int id,
                                                    Authentication authentication) {
        CustomPrincipal principal = (CustomPrincipal) authentication.getPrincipal();
        return gradeService.getStudentCourseGrades(id, principal.getProfileId(), pageable);
    }
    @PreAuthorize("hasRole('ADMIN') OR (hasRole('TEACHER') AND @gradeSecurity.canGrade(#authentication, #id, #studentId))")
    @PostMapping("/{id}/classmates/{studentId}/grades")
    public ResponseEntity<?> createGrade(@RequestBody @Valid GradeRegistrationByStudentIdDto gradeRegistrationDto,
                                         @PathVariable int id,
                                         @PathVariable int studentId,
                                         Authentication authentication) {

        gradeRegistrationDto.setStudentId(studentId);
        gradeRegistrationDto.setCourseId(id);
        
        gradeService.registerNewGrade(gradeRegistrationDto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Оцінку додано"));
    }

    @GetMapping("/my/courses")
    public Page<CourseDto> getTeacherCourses(@PageableDefault(size = 10, page = 0, direction = Sort.Direction.ASC) Pageable pageable,
                                             Authentication authentication) {

        CustomPrincipal principal = (CustomPrincipal) authentication.getPrincipal();
        return courseService.getTeacherCoursesById(principal.getProfileId(), pageable);

    }
    @GetMapping("/{id}/my/statistics")
    public CourseStudentStatisticsDto getCourseStudentStatistics(@PathVariable int id,
                                                                 Authentication authentication) {
        CustomPrincipal principal = (CustomPrincipal) authentication.getPrincipal();
        return statisticsService.getCourseStudentStats(id, principal.getProfileId());

    }
    @PostMapping("/{id}/enrollments")
    public ResponseEntity<?> createEnrollment(@RequestBody @Valid EnrollmentRegistrationDto enrollmentRegistrationDto) {
        enrollmentService.registerNewEnrollment(enrollmentRegistrationDto);
        return ResponseEntity.ok(Map.of("message", "Учасник успішно зареєстрований"));
    }
}
