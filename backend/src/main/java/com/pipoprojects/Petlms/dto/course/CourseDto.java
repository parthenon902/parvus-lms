package com.pipoprojects.Petlms.dto.course;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseDto {

    private int courseId;
    private String courseName;
    private String description;
    private Integer teacherId;
}
