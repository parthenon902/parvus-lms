package com.parvus.lms.dto.module;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateMaterialRequestDto {

    @NotBlank(message = "Title cannot be blank")
    private String title;

    private Integer orderIndex;

    private String itemType; // LECTURE, PDF, LINK, VIDEO

    private String contentPath;

    private String textBody;
}
