package com.parvus.lms.service;

import com.parvus.lms.dto.module.*;
import com.parvus.lms.entity.*;
import com.parvus.lms.repository.CourseModuleRepository;
import com.parvus.lms.repository.CourseRepository;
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
    private final CourseRepository courseRepository;
    private final FileStorageService fileStorageService;

    public ModuleService(CourseModuleRepository courseModuleRepository,
                         ModuleRepository moduleRepository,
                         CourseRepository courseRepository,
                         FileStorageService fileStorageService) {
        this.courseModuleRepository = courseModuleRepository;
        this.moduleRepository = moduleRepository;
        this.courseRepository = courseRepository;
        this.fileStorageService = fileStorageService;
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

    // Create a new module in a course
    @Transactional
    public CourseModuleSummaryDto createModule(Integer courseId, CreateModuleRequestDto dto) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with id: " + courseId));

        int nextOrderIndex = (dto.getOrderIndex() != null)
                ? dto.getOrderIndex()
                : courseModuleRepository.findByCourse_CourseIdOrderByOrderIndexAsc(courseId).size() + 1;

        CourseModule courseModule = new CourseModule();
        courseModule.setCourse(course);
        courseModule.setTitle(dto.getTitle());
        courseModule.setDescription(dto.getDescription());
        courseModule.setOrderIndex(nextOrderIndex);

        CourseModule savedModule = courseModuleRepository.save(courseModule);

        return CourseModuleSummaryDto.builder()
                .moduleId(savedModule.getModuleId())
                .title(savedModule.getTitle())
                .description(savedModule.getDescription())
                .orderIndex(savedModule.getOrderIndex())
                .elementsCount(0)
                .build();
    }

    // Create a new Material element (Lecture, PDF, etc.) in a module
    @Transactional
    public MaterialElementDetailDto createMaterialElement(Long moduleId, CreateMaterialRequestDto dto) {
        CourseModule module = courseModuleRepository.findById(moduleId)
                .orElseThrow(() -> new IllegalArgumentException("Module not found with id: " + moduleId));

        int nextOrderIndex = (dto.getOrderIndex() != null)
                ? dto.getOrderIndex()
                : moduleRepository.findByModule_ModuleIdOrderByOrderIndexAsc(moduleId).size() + 1;

        MaterialElement material = new MaterialElement();
        material.setModule(module);
        material.setTitle(dto.getTitle());
        material.setOrderIndex(nextOrderIndex);
        material.setType(dto.getItemType() != null ? dto.getItemType() : "LECTURE");
        material.setContentPath(dto.getContentPath());
        material.setTextBody(dto.getTextBody());

        MaterialElement savedMaterial = moduleRepository.save(material);

        return MaterialElementDetailDto.builder()
                .id(savedMaterial.getModuleElementId())
                .title(savedMaterial.getTitle())
                .orderIndex(savedMaterial.getOrderIndex())
                .itemType(savedMaterial.getType())
                .contentPath(savedMaterial.getContentPath())
                .textBody(savedMaterial.getTextBody())
                .build();
    }

    // Create a new Assignment element (homework) in a module
    @Transactional
    public AssignmentElementDetailDto createAssignmentElement(Long moduleId, CreateAssignmentRequestDto dto) {
        CourseModule module = courseModuleRepository.findById(moduleId)
                .orElseThrow(() -> new IllegalArgumentException("Module not found with id: " + moduleId));

        int nextOrderIndex = (dto.getOrderIndex() != null)
                ? dto.getOrderIndex()
                : moduleRepository.findByModule_ModuleIdOrderByOrderIndexAsc(moduleId).size() + 1;

        AssignmentElement assignment = new AssignmentElement();
        assignment.setModule(module);
        assignment.setTitle(dto.getTitle());
        assignment.setOrderIndex(nextOrderIndex);
        assignment.setMaxPoints(dto.getMaxPoints() != null ? dto.getMaxPoints() : 100);
        assignment.setDueDate(dto.getDueDate());

        AssignmentElement savedAssignment = moduleRepository.save(assignment);

        return AssignmentElementDetailDto.builder()
                .id(savedAssignment.getModuleElementId())
                .title(savedAssignment.getTitle())
                .orderIndex(savedAssignment.getOrderIndex())
                .maxPoints(savedAssignment.getMaxPoints())
                .dueDate(savedAssignment.getDueDate())
                .submitted(false)
                .build();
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

        String downloadUrl = null;
        if (material.getContentPath() != null && !material.getContentPath().isBlank()) {
            downloadUrl = "http://localhost:8080/api/files/download?objectKey=" + material.getContentPath();
        }

        return MaterialElementDetailDto.builder()
                .id(material.getModuleElementId())
                .title(material.getTitle())
                .orderIndex(material.getOrderIndex())
                .itemType(material.getType())
                .contentPath(material.getContentPath())
                .textBody(material.getTextBody())
                .downloadUrl(downloadUrl)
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

    @Transactional
    public void deleteModule(Long moduleId) {
        courseModuleRepository.deleteById(moduleId);
    }
}
