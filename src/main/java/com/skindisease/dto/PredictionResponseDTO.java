package com.skindisease.dto;

import lombok.*;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for prediction response to frontend.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PredictionResponseDTO {
    private Long id;
    private String predictedDisease;
    private Double confidenceScore;
    private String severityLevel;
    private String recommendation;
    private String imageName;
    private String patientName;
    private Integer patientAge;
    private LocalDateTime createdAt;
    private String status;
    private boolean success;
    private String errorMessage;
}
