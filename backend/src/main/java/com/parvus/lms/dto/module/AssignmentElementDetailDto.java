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
public class AssignmentElementDetailDto {
    private Long id;
    private String title;
    private Integer orderIndex;
    private Integer maxPoints;
    private LocalDateTime dueDate;
    private boolean submitted;
    private String submissionFileUrl;
    private LocalDateTime submittedAt;
}
