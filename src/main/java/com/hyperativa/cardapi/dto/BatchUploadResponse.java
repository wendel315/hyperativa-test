package com.hyperativa.cardapi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchUploadResponse {
    private Integer totalProcessed;
    private Integer successCount;
    private Integer duplicateCount;
    private Integer errorCount;
    private List<String> errors;
}

