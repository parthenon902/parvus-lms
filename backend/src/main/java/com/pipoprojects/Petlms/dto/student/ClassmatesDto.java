package com.pipoprojects.Petlms.dto.student;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClassmatesDto {
    private Integer studentId;
    private String  firstName;
    private String lastName;
}
