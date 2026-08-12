package com.parvus.lms.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.parvus.lms.dto.module.CreateAssignmentRequestDto;
import com.parvus.lms.dto.module.CreateMaterialRequestDto;
import com.parvus.lms.dto.module.CreateModuleRequestDto;
import com.parvus.lms.entity.Course;
import com.parvus.lms.repository.CourseModuleRepository;
import com.parvus.lms.repository.CourseRepository;
import com.parvus.lms.repository.ModuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Testcontainers
@ActiveProfiles("postgres")
public class CourseModuleIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseModuleRepository courseModuleRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    private Integer testCourseId;

    @BeforeEach
    void setUp() {
        moduleRepository.deleteAll();
        courseModuleRepository.deleteAll();
        courseRepository.deleteAll();

        Course course = new Course();
        course.setCourseName("Интеграционный курс Java 21");
        course.setDescription("Тестовый курс для интеграционного сценария");
        Course savedCourse = courseRepository.save(course);
        this.testCourseId = savedCourse.getCourseId();
    }

    @Test
    @DisplayName("Сквозной сценарий: Создание модуля -> Добавление лекции и задания -> Запрос 3-уровневого API в реальном PostgreSQL")
    void fullCourseModuleLifecycle_ShouldCreateAndRetrieveDataFromRealPostgres() throws Exception {
        // Step 1: POST /api/courses/{courseId}/modules (Создаем модуль в реальной БД)
        CreateModuleRequestDto moduleDto = CreateModuleRequestDto.builder()
                .title("Модуль 1: Основы")
                .description("Введение")
                .orderIndex(1)
                .build();

        String moduleResponseJson = mockMvc.perform(post("/api/courses/{courseId}/modules", testCourseId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(moduleDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Модуль 1: Основы"))
                .andReturn().getResponse().getContentAsString();

        Long createdModuleId = objectMapper.readTree(moduleResponseJson).get("moduleId").asLong();

        // Step 2: POST /api/modules/{moduleId}/materials (Создаем лекцию)
        CreateMaterialRequestDto materialDto = CreateMaterialRequestDto.builder()
                .title("Лекция 1.1: Переменные")
                .itemType("LECTURE")
                .textBody("Переменные в Java 21...")
                .orderIndex(1)
                .build();

        mockMvc.perform(post("/api/modules/{moduleId}/materials", createdModuleId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(materialDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Лекция 1.1: Переменные"));

        // Step 3: POST /api/modules/{moduleId}/assignments (Создаем задание)
        CreateAssignmentRequestDto assignmentDto = CreateAssignmentRequestDto.builder()
                .title("Практика 1.2: Калькулятор")
                .maxPoints(100)
                .dueDate(LocalDateTime.now().plusDays(7))
                .orderIndex(2)
                .build();

        mockMvc.perform(post("/api/modules/{moduleId}/assignments", createdModuleId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(assignmentDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maxPoints").value(100));

        // Step 4: GET /api/courses/{courseId}/modules (Level 1 summary)
        mockMvc.perform(get("/api/courses/{courseId}/modules", testCourseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].elementsCount").value(2));

        // Step 5: GET /api/modules/{moduleId}/elements (Level 2 headers stubs)
        mockMvc.perform(get("/api/modules/{moduleId}/elements", createdModuleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Лекция 1.1: Переменные"))
                .andExpect(jsonPath("$[1].title").value("Практика 1.2: Калькулятор"));

        // Step 6: Проверяем физическое состояние таблиц в объектах JPA
        assertThat(courseModuleRepository.count()).isEqualTo(1);
        assertThat(moduleRepository.count()).isEqualTo(2);
    }
}
