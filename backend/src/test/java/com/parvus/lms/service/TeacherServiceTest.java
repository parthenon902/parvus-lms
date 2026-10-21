package com.parvus.lms.service;

import com.parvus.lms.dto.teacher.TeacherRegistrationDto;
import com.parvus.lms.entity.Teacher;
import com.parvus.lms.entity.UserAccount;
import com.parvus.lms.repository.TeacherRepository;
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
public class TeacherServiceTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private TeacherService teacherService;

    @Test
    @DisplayName("registerNewTeacher: Успешное сохранение аккаунта и учителя, если email новый")
    void create_WhenEmailIsNew_ShouldSaveTeacherAndAccount() {
        TeacherRegistrationDto dto = TeacherRegistrationDto.builder()
                .email("sus@sus")
                .firstName("exampleFirstName")
                .lastName("exampleLastName")
                .phoneNumber("+123")
                .password("1234")
                .build();

        when(userAccountRepository.findByEmail(dto.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(dto.getPassword())).thenReturn("encoded");
        when(userAccountRepository.save(any(UserAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        teacherService.registerNewTeacher(dto);

        ArgumentCaptor<Teacher> teacherCaptor = ArgumentCaptor.forClass(Teacher.class);

        verify(teacherRepository, times(1)).save(teacherCaptor.capture());
        verify(userAccountRepository, times(1)).save(any(UserAccount.class));

        Teacher teacher = teacherCaptor.getValue();

        assertThat(teacher.getUserAccount().getEmail()).isEqualTo("sus@sus");
        assertThat(teacher.getUserAccount().getPassword()).isEqualTo("encoded");
        assertThat(teacher.getFirstName()).isEqualTo("exampleFirstName");
        assertThat(teacher.getLastName()).isEqualTo("exampleLastName");
        assertThat(teacher.getPhoneNumber()).isEqualTo("+123");
    }

    @Test
    @DisplayName("registerNewTeacher: Выбрасывает IllegalStateException, если email уже существует")
    void create_WhenEmailAlreadyExists_ShouldThrowException() {
        TeacherRegistrationDto dto = TeacherRegistrationDto.builder()
                .email("busy@teacher.com")
                .password("1234")
                .build();

        when(userAccountRepository.findByEmail(dto.getEmail())).thenReturn(Optional.of(new UserAccount()));

        assertThatThrownBy(() -> teacherService.registerNewTeacher(dto))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Користувач з таким email вже існує!");

        verify(teacherRepository, never()).save(any());
        verify(userAccountRepository, never()).save(any());
    }
}
