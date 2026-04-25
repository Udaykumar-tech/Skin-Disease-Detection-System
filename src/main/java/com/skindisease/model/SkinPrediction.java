package com.skindisease.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entity representing a skin disease prediction record.
 * Maps to SKIN_PREDICTIONS table in the database.
 */
@Entity
@Table(name = "SKIN_PREDICTIONS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkinPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "IMAGE_NAME", nullable = false)
    private String imageName;

    @Column(name = "IMAGE_PATH")
    private String imagePath;

    @Column(name = "PREDICTED_DISEASE", nullable = false)
    private String predictedDisease;

    @Column(name = "CONFIDENCE_SCORE")
    private Double confidenceScore;

    @Column(name = "SEVERITY_LEVEL")
    private String severityLevel;

    @Column(name = "RECOMMENDATION", columnDefinition = "TEXT")
    private String recommendation;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "PATIENT_NAME")
    private String patientName;

    @Column(name = "PATIENT_AGE")
    private Integer patientAge;

    @Column(name = "STATUS")
    @Enumerated(EnumType.STRING)
    private PredictionStatus status;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = PredictionStatus.COMPLETED;
        }
    }

    public enum PredictionStatus {
        PENDING, COMPLETED, FAILED
    }
}
