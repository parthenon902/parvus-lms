package com.parvus.lms.service;

import com.parvus.lms.dto.student.StudentRegistrationDto;
import com.parvus.lms.entity.Student;
import com.parvus.lms.entity.UserAccount;
import com.parvus.lms.repository.StudentRepository;
import com.parvus.lms.repository.UserAccountRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private StudentService studentService;

    @Test
    @DisplayName("create: Успешное сохранение аккаунта и студента, если email новый")
    void create_WhenEmailIsNew_ShouldSaveUserAccountAndStudent() {
        // --- GIVEN ---
        StudentRegistrationDto dto = StudentRegistrationDto.builder()
                .email("newstudent@gmail.com")
                .password("123")
                .firstName("Иван")
                .lastName("Иванов")
                .phoneNumber("+380991112233")
                .build();

        // 1. Обучаем моки в блоке GIVEN
        when(userAccountRepository.findByEmail(dto.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(dto.getPassword())).thenReturn("encoded123");

        // --- WHEN ---
        studentService.create(dto);

        // --- THEN ---
        // 2. Сначала ставим перехватчик в verify!
        ArgumentCaptor<Student> studentCaptor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository, times(1)).save(studentCaptor.capture());
        verify(userAccountRepository, times(1)).save(any(UserAccount.class));

        // 3. И только после verify вытаскиваем пойманый объект!
        Student capturedStudent = studentCaptor.getValue();
        assertThat(capturedStudent.getFirstName()).isEqualTo("Иван");
        assertThat(capturedStudent.getLastName()).isEqualTo("Иванов");
        assertThat(capturedStudent.getPhoneNumber()).isEqualTo("+380991112233");
    }

    @Test
    @DisplayName("create: Выбрасывает IllegalStateException, если email уже занят")
    void create_WhenEmailAlreadyExists_ShouldThrowIllegalStateException() {
        // --- GIVEN ---
        StudentRegistrationDto dto = StudentRegistrationDto.builder()
                .email("busy@gmail.com")
                .password("123")
                .firstName("Петр")
                .build();

        // Емайл уже существует в базе
        when(userAccountRepository.findByEmail(dto.getEmail()))
                .thenReturn(Optional.of(new UserAccount()));

        // --- WHEN & THEN ---
        assertThatThrownBy(() -> studentService.create(dto))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Цей email вже використовується");

        // Гарантируем, что сохранения в базы НЕ произошло
        verify(userAccountRepository, never()).save(any());
        verify(studentRepository, never()).save(any());
    }
}
