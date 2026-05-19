package com.parvus.lms.mapper;

import com.parvus.lms.dto.course.CourseDto;
import com.parvus.lms.entity.Course;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper {

    public CourseDto toDto(Course course) {
        if (course == null) {
            return null;
        }

        return CourseDto.builder()
                .courseId(course.getCourseId())
                .courseName(course.getCourseName())
                .description(course.getDescription())
                .teacherId(course.getTeacher().getTeacherId())
                .build();

    }

}
