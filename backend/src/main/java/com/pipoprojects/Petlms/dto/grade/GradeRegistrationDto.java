package com.pipoprojects.Petlms.dto.grade;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeRegistrationDto {

    @NotNull(message = "ID запису не може бути порожнім")
    private Integer enrollmentId;

    @NotNull(message = "Оцінка не може бути порожньою")
    @Min(value = 1, message = "Оцінка має бути від 1 до 12")
    @Max(value = 12, message = "Оцінка має бути від 1 до 12")
    private Integer value;

    @NotEmpty(message = "Опис не може бути порожнім")
    private String description;

}
