package com.parvus.lms.service;

import com.parvus.lms.dto.module.*;
import com.parvus.lms.entity.AssignmentElement;
import com.parvus.lms.entity.CourseModule;
import com.parvus.lms.entity.MaterialElement;
import com.parvus.lms.entity.ModuleElement;
import com.parvus.lms.repository.CourseModuleRepository;
import com.parvus.lms.repository.ModuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ModuleService {

    private final CourseModuleRepository courseModuleRepository;
    private final ModuleRepository moduleRepository;

    public ModuleService(CourseModuleRepository courseModuleRepository, ModuleRepository moduleRepository) {
        this.courseModuleRepository = courseModuleRepository;
        this.moduleRepository = moduleRepository;
    }

    // Level 1: Fetch modules list for a course
    public List<CourseModuleSummaryDto> getModulesSummaryByCourseId(Integer courseId) {
        List<CourseModule> modules = courseModuleRepository.findByCourse_CourseIdOrderByOrderIndexAsc(courseId);
        return modules.stream()
                .map(m -> CourseModuleSummaryDto.builder()
                        .moduleId(m.getModuleId())
                        .title(m.getTitle())
                        .description(m.getDescription())
                        .orderIndex(m.getOrderIndex())
                        .elementsCount(m.getElements() != null ? m.getElements().size() : 0)
                        .build())
                .collect(Collectors.toList());
    }

    // Level 2: Fetch element stubs/headers for a module
    public List<ModuleElementHeaderDto> getModuleElementHeadersByModuleId(Long moduleId) {
        List<ModuleElement> elements = moduleRepository.findByModule_ModuleIdOrderByOrderIndexAsc(moduleId);
        return elements.stream()
                .map(this::mapToHeaderDto)
                .collect(Collectors.toList());
    }

    // Level 3: Fetch Material element detail
    public MaterialElementDetailDto getMaterialElementDetail(Long elementId) {
        ModuleElement element = moduleRepository.findById(elementId)
                .orElseThrow(() -> new IllegalArgumentException("Material element not found with id: " + elementId));

        if (!(element instanceof MaterialElement material)) {
            throw new IllegalArgumentException("Element with id " + elementId + " is not a Material");
        }

        return MaterialElementDetailDto.builder()
                .id(material.getModuleElementId())
                .title(material.getTitle())
                .orderIndex(material.getOrderIndex())
                .itemType(material.getType())
                .contentPath(material.getContentPath())
                .textBody(material.getTextBody())
                .build();
    }

    // Level 3: Fetch Assignment element detail
    public AssignmentElementDetailDto getAssignmentElementDetail(Long elementId) {
        ModuleElement element = moduleRepository.findById(elementId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment element not found with id: " + elementId));

        if (!(element instanceof AssignmentElement assignment)) {
            throw new IllegalArgumentException("Element with id " + elementId + " is not an Assignment");
        }

        return AssignmentElementDetailDto.builder()
                .id(assignment.getModuleElementId())
                .title(assignment.getTitle())
                .orderIndex(assignment.getOrderIndex())
                .maxPoints(assignment.getMaxPoints())
                .dueDate(assignment.getDueDate())
                .submitted(false)
                .build();
    }

    private ModuleElementHeaderDto mapToHeaderDto(ModuleElement element) {
        ModuleElementHeaderDto.ModuleElementHeaderDtoBuilder builder = ModuleElementHeaderDto.builder()
                .id(element.getModuleElementId())
                .title(element.getTitle())
                .orderIndex(element.getOrderIndex());

        if (element instanceof MaterialElement material) {
            builder.type("MATERIAL")
                   .itemType(material.getType());
        } else if (element instanceof AssignmentElement assignment) {
            builder.type("ASSIGNMENT")
                   .maxPoints(assignment.getMaxPoints())
                   .dueDate(assignment.getDueDate())
                   .submissionStatus("NOT_SUBMITTED");
        }

        return builder.build();
    }
}
