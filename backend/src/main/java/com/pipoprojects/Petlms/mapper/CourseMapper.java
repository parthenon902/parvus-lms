package com.pipoprojects.Petlms.mapper;

import com.pipoprojects.Petlms.dto.course.CourseDto;
import com.pipoprojects.Petlms.entity.Course;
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
