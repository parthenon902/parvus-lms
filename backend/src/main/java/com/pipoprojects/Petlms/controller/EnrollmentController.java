package com.pipoprojects.Petlms.controller;

import com.pipoprojects.Petlms.dto.enrollment.EnrollmentDto;
import com.pipoprojects.Petlms.dto.enrollment.EnrollmentRegistrationDto;
import com.pipoprojects.Petlms.dto.enrollment.EnrollmentUpdateDto;
import com.pipoprojects.Petlms.service.EnrollmentService;
import com.pipoprojects.Petlms.service.StudentService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    final private EnrollmentService enrollmentService;
    final private StudentService studentService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody @Valid EnrollmentRegistrationDto enrollmentRegistrationDto) {
        enrollmentService.registerNewEnrollment(enrollmentRegistrationDto);
        return ResponseEntity.ok(Map.of("message", "Учасник успішно зареєстрований"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public Page<EnrollmentDto> getAll(@PageableDefault(size = 10, page = 0, direction = Sort.Direction.ASC) Pageable pageable) {
        return enrollmentService.getAllEnrollments(pageable);
    }

    // Обрати внимание: мы передаем #authentication, а не #principal
    @PreAuthorize("@studentSecurity.isOwner(#authentication, #id) OR hasRole('ADMIN')")
    @GetMapping("/student/{id}") // Я немного изменил путь, чтобы не было путаницы с ID самого энроллмента
    public Page<EnrollmentDto> getAllByStudentId(@PageableDefault(size = 10, page = 0, direction = Sort.Direction.ASC)  Pageable pageable,
                                                 @PathVariable int id,
                                                 Authentication authentication) {
        return enrollmentService.getAllByStudentId(id, pageable);
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/my")
    public Page<EnrollmentDto> getStudentEnrollments(@PageableDefault(size = 10, page = 0, direction = Sort.Direction.ASC)  Pageable pageable,
                                                     Authentication authentication) {
        return enrollmentService.getAllByStudentId(studentService.getStudentIdByEmail(authentication.getName()), pageable);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping
    public ResponseEntity<?> update(@RequestBody @Valid EnrollmentUpdateDto enrollmentUpdateDto) {
        enrollmentService.update(enrollmentUpdateDto);
        return ResponseEntity.ok(Map.of("message", "Запис оновлено"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable int id) {
        enrollmentService.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Запис видалено"));
    }
}