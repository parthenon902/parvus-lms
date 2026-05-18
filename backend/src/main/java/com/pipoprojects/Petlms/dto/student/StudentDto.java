package com.pipoprojects.Petlms.dto.student;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDto {

    private int studentId;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String email;
}
