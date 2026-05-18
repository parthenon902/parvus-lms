package com.pipoprojects.Petlms.dto.student;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentUpdateDto {

    @NotNull(message = "ID не може бути порожнім")
    private int id;

    private String firstName;

    private String lastName;

    private String phoneNumber;

    private String email;

    private String password;

}
