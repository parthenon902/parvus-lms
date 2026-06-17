package com.parvus.lms.service;

import com.parvus.lms.dto.statistic.CourseStudentStatisticsDto;
import com.parvus.lms.repository.GradeRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class StatisticsService {

    private GradeRepository gradeRepository;

    public CourseStudentStatisticsDto getCourseStudentStats(int courseId, int studentId) {
        CourseStudentStatisticsDto dto = new CourseStudentStatisticsDto();

        Double studentAvg = gradeRepository.getAverageGradeByStudentAndCourse(studentId, courseId);
        dto.setStudentAverageGrade(studentAvg != null ? studentAvg : 0.0);

        Long totalGrades = gradeRepository.countGradesByStudentAndCourse(studentId, courseId);
        dto.setTotalGradesInCourse(totalGrades != null ? totalGrades : 0L);

        return dto;
    }
}
