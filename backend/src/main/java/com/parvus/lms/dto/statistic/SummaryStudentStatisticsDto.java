package com.parvus.lms.dto.statistic;

import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class SummaryStudentStatisticsDto {
    private Double averageGrade;
    private Integer totalEnrolledCourses;
}
