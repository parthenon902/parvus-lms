package com.parvus.lms.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = true)
@Testcontainers
@ActiveProfiles("postgres")
public class CourseIntegrationTest {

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
    private TeacherRepository teacherRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private ModuleRepository elementRepository;

    private Teacher ownerTeacher;

    private Integer testCourseId;

    @BeforeEach
    void setUp() {
        elementRepository.deleteAll();
        courseModuleRepository.deleteAll();
        courseRepository.deleteAll();
        teacherRepository.deleteAll();
        userAccountRepository.deleteAll();

        UserAccount ownerAccount = userAccountRepository.save(new UserAccount("owner@test.com", "pass", Role.ROLE_TEACHER));
        this.ownerTeacher = teacherRepository.save(new Teacher("John", "Doe", "+123456789", ownerAccount));

        Course course = new Course();
        course.setCourseName("Интеграционный курс Java 21");
        course.setDescription("Тестовый курс для интеграционного сценария");
        course.setTeacher(ownerTeacher);
        Course savedCourse = courseRepository.save(course);
        this.testCourseId = savedCourse.getCourseId();

        CourseModule courseModule = new CourseModule();
        courseModule.setTitle("TestTitle");
        courseModule.setDescription("TestDesc");
        courseModule.setCourse(course);
        courseModule.setOrderIndex(1);
        courseModuleRepository.save(courseModule);

        ModuleElement materialElement = new MaterialElement();
        materialElement.setTitle("TestMaterialElement");
        materialElement.setOrderIndex(1);
        materialElement.setModule(courseModule);
        elementRepository.save(materialElement);

    }
    @Test
    void DeleteCourse_WhenModuleAdded_ShouldReturn204() throws Exception {

        CustomPrincipal principal = new CustomPrincipal("pipis@gmail.com", -1);
        var auth = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );

        mockMvc.perform(delete("/api/courses/{id}", testCourseId)
                .with(authentication(auth)))
                .andExpect(status().isOk());

        assertThat(courseModuleRepository.findAll()).isEmpty();
        assertThat(elementRepository.findAll()).isEmpty();
    }

}
