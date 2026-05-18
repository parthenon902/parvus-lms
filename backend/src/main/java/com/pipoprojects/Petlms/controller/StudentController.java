package com.pipoprojects.Petlms.controller;

import com.pipoprojects.Petlms.dto.enrollment.EnrollmentDto;
import com.pipoprojects.Petlms.dto.grade.GradeDto;
import com.pipoprojects.Petlms.dto.student.StudentDto;
import com.pipoprojects.Petlms.dto.student.StudentRegistrationDto;
import com.pipoprojects.Petlms.dto.student.StudentUpdateDto;
import com.pipoprojects.Petlms.service.*;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class StudentController {

    private final StudentService studentService;
    private final GradeService gradeService;
    private final EnrollmentService enrollmentService; // ДОБАВИЛИ СЮДА

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody @Valid StudentRegistrationDto student) {
        studentService.create(student);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Студент успішно зареєстрований"));
    }

    @GetMapping
    public Page<StudentDto> getAll(@PageableDefault(size = 10, page = 0, direction = Sort.Direction.ASC) Pageable pageable,
                                   @RequestParam(required = false) String search) {

        return studentService.getAllStudents(search, pageable);
    }

    @GetMapping("/{id}")
    public StudentDto getById(@PathVariable int id) {
        return studentService.getStudentById(id);
    }

    @GetMapping("/{id}/enrollments")
    public Page<EnrollmentDto> getEnrollments(@PageableDefault(size = 10, page = 0, direction = Sort.Direction.ASC) Pageable pageable,
                                              @PathVariable int id) {
        return enrollmentService.getAllByStudentId(id, pageable);
    }

    @GetMapping("/{id}/grades")
    public List<GradeDto> getAllGrades(@PathVariable int id) {
        return gradeService.getAllStudentGrades(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping
    public ResponseEntity<?> update(@RequestBody @Valid StudentUpdateDto student){
        studentService.update(student);
        return ResponseEntity.ok(Map.of("message", "Студента оновлено"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable int id){
        studentService.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Студента видалено"));
    }
}
