package com.pipoprojects.Petlms.dto.course;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseRegistrationDto {

    private String courseName;

    private String description;

    @NotNull(message = "Викладач має бути обраний")
    private Integer teacherId;


}
