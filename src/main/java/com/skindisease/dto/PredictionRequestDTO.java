package com.skindisease.dto;

import lombok.*;

/**
 * Data Transfer Object for prediction request from frontend.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PredictionRequestDTO {
    private String patientName;
    private Integer patientAge;
    private String imageBase64; // base64 encoded image from frontend
}
