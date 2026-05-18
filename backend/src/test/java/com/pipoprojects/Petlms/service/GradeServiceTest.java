package com.pipoprojects.Petlms.service;

import com.pipoprojects.Petlms.dto.grade.GradeRegistrationByStudentIdDto;
import com.pipoprojects.Petlms.entity.Enrollment;
import com.pipoprojects.Petlms.entity.Grade;
import com.pipoprojects.Petlms.repository.EnrollmentRepository;
import com.pipoprojects.Petlms.repository.GradeRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GradeServiceTest {

    @Mock
    private GradeRepository gradeRepository;
    
    @Mock
    private EnrollmentRepository enrollmentRepository;

    @InjectMocks
    private GradeService gradeService;

    @Test
    void registerNewGrade_WhenStudentIsEnrolled_ShouldSaveGradeSuccessfully() {
        // --- GIVEN (Дано) ---
        // 1. Готовим входные данные (DTO)
        GradeRegistrationByStudentIdDto dto = GradeRegistrationByStudentIdDto.builder()
                .studentId(5)
                .courseId(10)
                .value(12)
                .description("Відмінна робота")
                .build();

        // 2. Создаем фейковую запись (Enrollment), которую "найдет" репозиторий
        Enrollment fakeEnrollment = new Enrollment();
        fakeEnrollment.setEnrollmentID(99);

        // 3. Обучаем мок: "Когда вызовут метод getEnrollmentByStudentAndCourse(5, 10), верни fakeEnrollment"
        when(enrollmentRepository.getEnrollmentByStudentAndCourse(5, 10))
                .thenReturn(fakeEnrollment);

        // --- WHEN (Когда) ---
        // 4. Вызываем реальный метод сервиса
        gradeService.registerNewGrade(dto);

        // --- THEN (Тогда) ---
        // 5. Проверяем, что метод save() был вызван ровно 1 раз
        // ArgumentCaptor позволяет нам "перехватить" объект Grade, который сервис попытался сохранить
        ArgumentCaptor<Grade> gradeCaptor = ArgumentCaptor.forClass(Grade.class);
        verify(gradeRepository, times(1)).save(gradeCaptor.capture());

        // 6. Проверяем, что внутри сохраненного Grade лежат правильные данные
        Grade savedGrade = gradeCaptor.getValue();
        assertThat(savedGrade.getValue()).isEqualTo(12);
        assertThat(savedGrade.getDescription()).isEqualTo("Відмінна робота");
        assertThat(savedGrade.getEnrollment()).isEqualTo(fakeEnrollment);
    }

    @Test
    void registerNewGrade_WhenStudentIsNotEnrolled_ShouldThrowException() {
        // --- GIVEN (Дано) ---
        GradeRegistrationByStudentIdDto dto = GradeRegistrationByStudentIdDto.builder()
                .studentId(5)
                .courseId(10)
                .value(12)
                .build();

        // Обучаем мок: "Студент не найден, верни null"
        when(enrollmentRepository.getEnrollmentByStudentAndCourse(5, 10))
                .thenReturn(null);

        // --- WHEN & THEN (Когда и Тогда) ---
        // Проверяем, что метод выбросит исключение
        assertThatThrownBy(() -> gradeService.registerNewGrade(dto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Student is not enrolled in this course");
        
        // Убеждаемся, что метод save() НИ РАЗУ не был вызван (ведь произошла ошибка)
        verify(gradeRepository, never()).save(any());
    }

    @Test
    void registerNewGrade_WhenTeacherIsNotOwner_ShouldThrowException() {
        // --- GIVEN (Дано) ---
        GradeRegistrationByStudentIdDto dto = GradeRegistrationByStudentIdDto.builder()
                .studentId(1)
                .courseId(2)
                .value(12)
                .build();
    }
}
