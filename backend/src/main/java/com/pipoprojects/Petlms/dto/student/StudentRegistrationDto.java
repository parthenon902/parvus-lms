package com.pipoprojects.Petlms.dto.student;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentRegistrationDto {

    @NotBlank(message = "Ім'я студента не має бути порожнім")
    private String firstName;

    @NotBlank(message = "Прізвище студента не має бути порожнім")
    private String lastName;

    private String phoneNumber;

    @Email(message = "Некоректний формат пошти")
    private String email;

    private String password;

}
