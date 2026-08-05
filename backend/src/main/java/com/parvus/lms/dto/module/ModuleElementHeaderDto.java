package com.parvus.lms.dto.module;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModuleElementHeaderDto {
    private Long id;
    private String type; // "MATERIAL" or "ASSIGNMENT"
    private String title;
    private Integer orderIndex;

    private String itemType; // "LECTURE", "PDF", "LINK", "VIDEO"

    private Integer maxPoints;
    private LocalDateTime dueDate;
    private String submissionStatus; // "NOT_SUBMITTED", "SUBMITTED", "GRADED"
}
