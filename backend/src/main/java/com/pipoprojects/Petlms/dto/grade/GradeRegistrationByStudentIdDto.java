package com.pipoprojects.Petlms.dto.grade;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class GradeRegistrationByStudentIdDto {

    @NotNull(message = "ID студента не може бути порожнім")
    private int studentId;

    @NotNull(message = "ID курсу не може бути порожнім")
    private int courseId;

    private String description;

    @NotNull(message = "Оцінка не може бути порожньою")
    @Min(value = 1, message = "Оцінка має бути від 1 до 12")
    @Max(value = 12, message = "Оцінка має бути від 1 до 12")
    private int value;
}
