package com.parvus.lms.controller;

import com.parvus.lms.dto.module.*;
import com.parvus.lms.service.ModuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping("/modules/{moduleId}/elements")
    @Operation(summary = "Level 2: Get lesson element stubs/headers for a module")
    public ResponseEntity<List<ModuleElementHeaderDto>> getModuleElementHeaders(@PathVariable Long moduleId) {
        List<ModuleElementHeaderDto> elements = moduleService.getModuleElementHeadersByModuleId(moduleId);
        return ResponseEntity.ok(elements);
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
}
