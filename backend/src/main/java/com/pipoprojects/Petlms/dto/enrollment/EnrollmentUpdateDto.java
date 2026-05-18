package com.pipoprojects.Petlms.dto.enrollment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EnrollmentUpdateDto {

    private Integer enrollmentId;
    private Integer courseId;
    private Integer studentId;

}
