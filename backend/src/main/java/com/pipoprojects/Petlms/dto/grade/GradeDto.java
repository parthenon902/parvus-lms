package com.pipoprojects.Petlms.dto.grade;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeDto {

    private int gradeId;
    private String courseName;
    private String description;
    private String dateOfGiven;
    private int score;

    
}
