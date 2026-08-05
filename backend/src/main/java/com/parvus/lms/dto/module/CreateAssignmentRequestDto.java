package com.parvus.lms.dto.module;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAssignmentRequestDto {

    @NotBlank(message = "Title cannot be blank")
    private String title;

    private Integer orderIndex;

    private Integer maxPoints;

    private LocalDateTime dueDate;
}
