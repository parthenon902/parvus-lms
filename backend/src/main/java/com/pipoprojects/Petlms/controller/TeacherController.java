package com.pipoprojects.Petlms.controller;

import com.pipoprojects.Petlms.dto.teacher.TeacherDto;
import com.pipoprojects.Petlms.dto.teacher.TeacherRegistrationDto;
import com.pipoprojects.Petlms.dto.teacher.TeacherUpdateDto;
import com.pipoprojects.Petlms.service.TeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/teachers")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody @Valid TeacherRegistrationDto teacher) {
        teacherService.registerNewTeacher(teacher);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Вчитель успішно зареєстрований"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public Page<TeacherDto> getAll(@PageableDefault(size = 10, page = 0, direction = Sort.Direction.ASC) Pageable pageable,
                                   @RequestParam(required = false) String search) {
        return teacherService.getAllTeachers(pageable, search);
    }

    @GetMapping("/{id}")
    public TeacherDto getById(@PathVariable int id) {
        return teacherService.getTeacherById(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping
    public ResponseEntity<?> update(@RequestBody @Valid TeacherUpdateDto teacher) {
        teacherService.update(teacher);
        return ResponseEntity.ok(Map.of("message", "Дані вчителя оновлено"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable int id) {
        teacherService.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Вчителя видалено"));
    }
}
