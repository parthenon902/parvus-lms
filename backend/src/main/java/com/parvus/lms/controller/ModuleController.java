package com.parvus.lms.controller;

import com.parvus.lms.dto.module.*;
import com.parvus.lms.service.ModuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "Module Controller", description = "Endpoints for course modules, lesson stubs, and lesson details")
public class ModuleController {

    private final ModuleService moduleService;

    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }
    
    @GetMapping("/courses/{courseId}/modules")
    @Operation(summary = "Level 1: Get list of module summaries for a course")
    public ResponseEntity<List<CourseModuleSummaryDto>> getCourseModules(@PathVariable Integer courseId) {
        List<CourseModuleSummaryDto> modules = moduleService.getModulesSummaryByCourseId(courseId);
        return ResponseEntity.ok(modules);
    }

    @PreAuthorize("hasRole('TEACHER') and @teacherSecurity.isCourseOwner(authentication, #courseId)")
    @PostMapping("/courses/{courseId}/modules")
    @Operation(summary = "Create a new module in a course")
    public ResponseEntity<CourseModuleSummaryDto> createModule(
            @PathVariable Integer courseId,
            @Valid @RequestBody CreateModuleRequestDto dto) {
        CourseModuleSummaryDto createdModule = moduleService.createModule(courseId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdModule);
    }

    @GetMapping("/modules/{moduleId}/elements")
    @Operation(summary = "Level 2: Get lesson element stubs/headers for a module")
    public ResponseEntity<List<ModuleElementHeaderDto>> getModuleElementHeaders(@PathVariable Long moduleId) {
        List<ModuleElementHeaderDto> elements = moduleService.getModuleElementHeadersByModuleId(moduleId);
        return ResponseEntity.ok(elements);
    }

    @PostMapping("/modules/{moduleId}/materials")
    @Operation(summary = "Create a new material element (lecture, PDF, etc.) in a module")
    public ResponseEntity<MaterialElementDetailDto> createMaterialElement(
            @PathVariable Long moduleId,
            @Valid @RequestBody CreateMaterialRequestDto dto) {
        MaterialElementDetailDto createdMaterial = moduleService.createMaterialElement(moduleId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdMaterial);
    }

    @PostMapping("/modules/{moduleId}/assignments")
    @Operation(summary = "Create a new assignment element (homework) in a module")
    public ResponseEntity<AssignmentElementDetailDto> createAssignmentElement(
            @PathVariable Long moduleId,
            @Valid @RequestBody CreateAssignmentRequestDto dto) {
        AssignmentElementDetailDto createdAssignment = moduleService.createAssignmentElement(moduleId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAssignment);
    }

    @GetMapping("/elements/materials/{elementId}")
    @Operation(summary = "Level 3: Get full details for a material element (lecture, PDF, etc.)")
    public ResponseEntity<MaterialElementDetailDto> getMaterialDetail(@PathVariable Long elementId) {
        MaterialElementDetailDto material = moduleService.getMaterialElementDetail(elementId);
        return ResponseEntity.ok(material);
    }

    @GetMapping("/elements/assignments/{elementId}")
    @Operation(summary = "Level 3: Get full details for an assignment element")
    public ResponseEntity<AssignmentElementDetailDto> getAssignmentDetail(@PathVariable Long elementId) {
        AssignmentElementDetailDto assignment = moduleService.getAssignmentElementDetail(elementId);
        return ResponseEntity.ok(assignment);
    }

    @PreAuthorize("hasRole('TEACHER') and @teacherSecurity.isModuleOwner(authentication, #moduleId)")
    @DeleteMapping("/modules/{moduleId}")
    public ResponseEntity<?> deleteModule(@PathVariable Long moduleId) {
        moduleService.deleteModule(moduleId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(Map.of("message", "Видалено"));
    }
}
