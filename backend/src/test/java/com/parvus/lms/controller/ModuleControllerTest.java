package com.parvus.lms.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.parvus.lms.dto.module.CourseModuleSummaryDto;
import com.parvus.lms.dto.module.CreateModuleRequestDto;
import com.parvus.lms.service.ModuleService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.parvus.lms.security.JwtService;
import com.parvus.lms.security.MyUserDetailsService;

@WebMvcTest(ModuleController.class)
@AutoConfigureMockMvc(addFilters = false) // Отключаем фильтры безопасности для чистого тестирования контроллера
class ModuleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ModuleService moduleService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private MyUserDetailsService myUserDetailsService;

    @Test
    @DisplayName("GET /api/courses/{id}/modules: Возвращает HTTP 200 и список модулей в JSON")
    void getCourseModules_ShouldReturnStatus200AndModulesList() throws Exception {
        // --- GIVEN ---
        Integer courseId = 1;
        CourseModuleSummaryDto module1 = CourseModuleSummaryDto.builder()
                .moduleId(10L)
                .title("Модуль 1: Основы")
                .description("Описание 1")
                .orderIndex(1)
                .elementsCount(3)
                .build();

        when(moduleService.getModulesSummaryByCourseId(courseId))
                .thenReturn(List.of(module1));

        // --- WHEN & THEN ---
        mockMvc.perform(get("/api/courses/{courseId}/modules", courseId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].moduleId").value(10))
                .andExpect(jsonPath("$[0].title").value("Модуль 1: Основы"))
                .andExpect(jsonPath("$[0].elementsCount").value(3));
    }

    @Test
    @DisplayName("POST /api/courses/{id}/modules: При валидном JSON возвращает HTTP 201 Created")
    void createModule_WhenValidJson_ShouldReturnStatus201Created() throws Exception {
        // --- GIVEN ---
        Integer courseId = 1;
        CreateModuleRequestDto requestDto = CreateModuleRequestDto.builder()
                .title("Новый модуль")
                .description("Описание нового модуля")
                .orderIndex(1)
                .build();

        CourseModuleSummaryDto responseDto = CourseModuleSummaryDto.builder()
                .moduleId(25L)
                .title("Новый модуль")
                .description("Описание нового модуля")
                .orderIndex(1)
                .elementsCount(0)
                .build();

        when(moduleService.createModule(eq(courseId), any(CreateModuleRequestDto.class)))
                .thenReturn(responseDto);

        // --- WHEN & THEN ---
        mockMvc.perform(post("/api/courses/{courseId}/modules", courseId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.moduleId").value(25))
                .andExpect(jsonPath("$.title").value("Новый модуль"));
    }

    @Test
    @DisplayName("POST /api/courses/{id}/modules: При пустом title возвращает HTTP 400 Bad Request (Валидация)")
    void createModule_WhenBlankTitle_ShouldReturnStatus400BadRequest() throws Exception {
        // --- GIVEN ---
        Integer courseId = 1;
        // Пустой title нарушает аннотацию @NotBlank в CreateModuleRequestDto
        CreateModuleRequestDto invalidDto = CreateModuleRequestDto.builder()
                .title("") 
                .description("Описание")
                .build();

        // --- WHEN & THEN ---
        mockMvc.perform(post("/api/courses/{courseId}/modules", courseId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());
    }
}
