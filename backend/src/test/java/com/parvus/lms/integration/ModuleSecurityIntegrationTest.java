package com.parvus.lms.integration;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parvus.lms.dto.module.CreateModuleRequestDto;
import com.parvus.lms.entity.*;
import com.parvus.lms.repository.*;
import com.parvus.lms.role.Role;
import com.parvus.lms.security.CustomPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = true)
@Testcontainers
@ActiveProfiles("postgres")
@Transactional
public class ModuleSecurityIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserAccountRepository userAccountRepository;
    @Autowired
    private CourseModuleRepository moduleRepository;
    @Autowired
    private ModuleRepository elementRepository;

    private Course testCourse;

    private Course testCourse2;

    private Teacher ownerTeacher;

    private Teacher ownerTeacher2;

    private CourseModule courseModuleOfTestCourse1;

    private ModuleElement materialElementForCourseModule;

    @BeforeEach
    void setUp() {
        UserAccount ownerAccount = userAccountRepository.save(new UserAccount("owner@test.com", "pass", Role.ROLE_TEACHER));
        this.ownerTeacher = teacherRepository.save(new Teacher("John", "Doe", "+123456789", ownerAccount));

        UserAccount ownerAccount2 = userAccountRepository.save(new UserAccount("GOY@test.com", "SASA", Role.ROLE_TEACHER));
        this.ownerTeacher2 = teacherRepository.save(new Teacher("SUS", "SUS", "+123456789", ownerAccount2));

        Course course = new Course();
        course.setCourseName("Java Security");
        course.setDescription("Курс по безопасности");
        course.setTeacher(this.ownerTeacher);
        this.testCourse = courseRepository.save(course);

        Course course2 = new Course();
        course2.setCourseName("Pipips");
        course2.setDescription("SUS");
        course2.setTeacher(this.ownerTeacher2);
        this.testCourse2 = courseRepository.save(course2);

        CourseModule courseModule = new CourseModule();
        courseModule.setTitle("TestTitle");
        courseModule.setDescription("TestDesc");
        courseModule.setCourse(this.testCourse);
        courseModule.setOrderIndex(1);
        this.courseModuleOfTestCourse1 = moduleRepository.save(courseModule);

        ModuleElement materialElement = new MaterialElement();
        materialElement.setTitle("TestMaterialElement");
        materialElement.setOrderIndex(1);
        materialElement.setModule(courseModuleOfTestCourse1);
        this.materialElementForCourseModule = elementRepository.save(materialElement);

    }

    @Test
    void createModule_WhenTeacherIsCourseOwner_ShouldReturn201Created() throws Exception {
        CustomPrincipal principal = new CustomPrincipal(ownerTeacher.getUserAccount().getEmail(), ownerTeacher.getTeacherId());
        var auth = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_TEACHER"))
        );

        CreateModuleRequestDto requestDto = CreateModuleRequestDto.builder()
                .title("test")
                .description("test")
                .orderIndex(1)
                .build();

        mockMvc.perform(
                        post("/api/courses/{courseId}/modules", testCourse.getCourseId())
                                .with(authentication(auth))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestDto))
                )
                .andExpect(status().isCreated());
    }

    @Test
    void createModule_WhenTeacherIsNotCourseOwner_ShouldReturn403Forbidden() throws Exception {
        CustomPrincipal principal = new CustomPrincipal(ownerTeacher2.getUserAccount().getEmail(), ownerTeacher2.getTeacherId());

        var auth = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_TEACHER"))
        );

        CreateModuleRequestDto requestDto = CreateModuleRequestDto.builder()
                .title("test")
                .description("test")
                .orderIndex(1)
                .build();

        mockMvc.perform(
                post("/api/courses/{courseId}/modules", testCourse.getCourseId())
                        .with(authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto))
                )
                .andExpect(status().isForbidden());


    }

    @Test
    void deleteModule_WhenOneElementPersistAndIsCourseOwner_ShouldReturn204Success() throws Exception {
        CustomPrincipal principal = new CustomPrincipal(ownerTeacher.getUserAccount().getEmail(), ownerTeacher.getTeacherId());
        var auth = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_TEACHER"))
        );

        mockMvc.perform(
                delete("/api/modules/{moduleId}", this.courseModuleOfTestCourse1.getModuleId()).with(authentication(auth))
        ).andExpect(status().isNoContent());

        assertThat(moduleRepository.findById(courseModuleOfTestCourse1.getModuleId())).isEmpty();
    }

    @Test
    void deleteModule_WhenOneElementPersistAndIsNotCourseOwner_ShouldReturn400Forbidden() throws Exception {
        CustomPrincipal principal = new CustomPrincipal(ownerTeacher2.getUserAccount().getEmail(), ownerTeacher2.getTeacherId());
        var auth = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_TEACHER"))
        );
        mockMvc.perform(
                delete("/api/modules/{moduleId}", this.courseModuleOfTestCourse1.getModuleId())
                        .with(authentication(auth))
        ).andExpect(status().isForbidden());


    }

}


