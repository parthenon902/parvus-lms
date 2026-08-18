package com.parvus.lms.service;

import com.parvus.lms.dto.module.CourseModuleSummaryDto;
import com.parvus.lms.dto.module.CreateModuleRequestDto;
import com.parvus.lms.dto.module.MaterialElementDetailDto;
import com.parvus.lms.entity.AssignmentElement;
import com.parvus.lms.entity.Course;
import com.parvus.lms.entity.CourseModule;
import com.parvus.lms.entity.MaterialElement;
import com.parvus.lms.repository.CourseModuleRepository;
import com.parvus.lms.repository.CourseRepository;
import com.parvus.lms.repository.ModuleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModuleServiceTest {

    @Mock
    private CourseModuleRepository courseModuleRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private ModuleService moduleService;

    @Test
    @DisplayName("createModule: Успешное создание модуля, если курс найден")
    void createModule_WhenCourseExists_ShouldSaveAndReturnSummary() {
        // --- GIVEN (Дано) ---
        Integer courseId = 1;
        CreateModuleRequestDto requestDto = CreateModuleRequestDto.builder()
                .title("Модуль 1: Основы Java")
                .description("Базовый синтаксис")
                .orderIndex(1)
                .build();

        Course fakeCourse = new Course();
        fakeCourse.setCourseId(courseId);

        CourseModule savedModule = new CourseModule();
        savedModule.setModuleId(10L);
        savedModule.setCourse(fakeCourse);
        savedModule.setTitle(requestDto.getTitle());
        savedModule.setDescription(requestDto.getDescription());
        savedModule.setOrderIndex(requestDto.getOrderIndex());

        // Обучаем моки
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(fakeCourse));
        when(courseModuleRepository.save(any(CourseModule.class))).thenReturn(savedModule);

        // --- WHEN (Когда) ---
        CourseModuleSummaryDto result = moduleService.createModule(courseId, requestDto);

        // --- THEN (Тогда) ---
        assertThat(result).isNotNull();
        assertThat(result.getModuleId()).isEqualTo(10L);
        assertThat(result.getTitle()).isEqualTo("Модуль 1: Основы Java");
        assertThat(result.getElementsCount()).isEqualTo(0);

        // Перехватываем объект, который сервис попытался сохранить
        ArgumentCaptor<CourseModule> captor = ArgumentCaptor.forClass(CourseModule.class);
        verify(courseModuleRepository, times(1)).save(captor.capture());

        CourseModule capturedModule = captor.getValue();
        assertThat(capturedModule.getTitle()).isEqualTo("Модуль 1: Основы Java");
        assertThat(capturedModule.getCourse()).isEqualTo(fakeCourse);
    }

    @Test
    @DisplayName("createModule: Бросает исключение IllegalArgumentException, если курс не найден")
    void createModule_WhenCourseNotFound_ShouldThrowException() {
        // --- GIVEN ---
        Integer nonExistentCourseId = 999;
        CreateModuleRequestDto dto = CreateModuleRequestDto.builder()
                .title("Тестовый модуль")
                .build();

        when(courseRepository.findById(nonExistentCourseId)).thenReturn(Optional.empty());

        // --- WHEN & THEN ---
        assertThatThrownBy(() -> moduleService.createModule(nonExistentCourseId, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Course not found with id: 999");

        // Убеждаемся, что ни один модуль не был сохранен в репозиторий
        verify(courseModuleRepository, never()).save(any());
    }

    @Test
    @DisplayName("getMaterialElementDetail: Возвращает детали лекции по её ID")
    void getMaterialElementDetail_WhenMaterialExists_ShouldReturnDetail() {
        // --- GIVEN ---
        Long elementId = 5L;
        MaterialElement fakeMaterial = new MaterialElement();
        fakeMaterial.setModuleElementId(elementId);
        fakeMaterial.setTitle("Лекция по коллекциям");
        fakeMaterial.setOrderIndex(2);
        fakeMaterial.setType("LECTURE");
        fakeMaterial.setTextBody("Список List и Set...");

        when(moduleRepository.findById(elementId)).thenReturn(Optional.of(fakeMaterial));

        // --- WHEN ---
        MaterialElementDetailDto result = moduleService.getMaterialElementDetail(elementId);

        // --- THEN ---
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(elementId);
        assertThat(result.getTitle()).isEqualTo("Лекция по коллекциям");
        assertThat(result.getItemType()).isEqualTo("LECTURE");
        assertThat(result.getTextBody()).contains("Список List и Set");
    }

    @Test
    @DisplayName("getMaterialElementDetail: Бросает исключение, если по указанному ID лежит Задание (Assignment), а не Материал")
    void getMaterialElementDetail_WhenElementIsNotMaterial_ShouldThrowException() {
        // --- GIVEN ---
        Long elementId = 7L;
        AssignmentElement fakeAssignment = new AssignmentElement();
        fakeAssignment.setModuleElementId(elementId);

        when(moduleRepository.findById(elementId)).thenReturn(Optional.of(fakeAssignment));

        // --- WHEN & THEN ---
        assertThatThrownBy(() -> moduleService.getMaterialElementDetail(elementId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Element with id 7 is not a Material");
    }
}
