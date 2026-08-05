package com.parvus.lms.dto.module;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseModuleSummaryDto {
    private Long moduleId;
    private String title;
    private String description;
    private Integer orderIndex;
    private Integer elementsCount;
}
