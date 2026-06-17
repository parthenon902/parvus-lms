package com.parvus.lms.dto.statistic;

import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CourseStudentStatisticsDto {
    private Double studentAverageGrade;
    private Long totalGradesInCourse;
}
