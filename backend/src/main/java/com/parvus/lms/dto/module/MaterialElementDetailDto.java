package com.parvus.lms.dto.module;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaterialElementDetailDto {
    private Long id;
    private String title;
    private Integer orderIndex;
    private String itemType;
    private String contentPath;
    private String textBody;
    private String downloadUrl;
}
