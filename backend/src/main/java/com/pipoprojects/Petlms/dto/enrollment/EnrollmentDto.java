package com.pipoprojects.Petlms.dto.enrollment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentDto {

    private int enrollmentId;
    private int studentId;
    private String studentFullName;
    private int courseId;
    private String courseName;
}
