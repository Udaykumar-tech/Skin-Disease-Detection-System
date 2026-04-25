package com.skindisease.service;

import com.skindisease.dto.PredictionResponseDTO;
import com.skindisease.model.SkinPrediction;
import com.skindisease.repository.SkinPredictionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service layer handling business logic for skin disease prediction.
 * Coordinates between Controller, ML Client, and Repository.
 */
@Service
public class SkinDiseaseService {

    private static final Logger log = LoggerFactory.getLogger(SkinDiseaseService.class);

    @Autowired
    private SkinPredictionRepository predictionRepository;

    @Autowired
    private MLClientService mlClientService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    /**
     * Main method: saves image, calls ML service, stores result in DB.
     */
    public PredictionResponseDTO analyzeImage(MultipartFile imageFile, String patientName, Integer patientAge) {
        log.debug("Starting analysis for patient: {}", patientName);

        try {
            // 1. Save uploaded image to disk
            String savedImagePath = saveImage(imageFile);

            // 2. Call ML service for prediction
            Map<String, Object> mlResult = mlClientService.predict(imageFile);

            String disease   = (String) mlResult.getOrDefault("disease", "Unknown");
            Double confidence = ((Number) mlResult.getOrDefault("confidence", 0.0)).doubleValue();
            String severity  = (String) mlResult.getOrDefault("severity", "UNKNOWN");
            String recommendation = (String) mlResult.getOrDefault("recommendation", "Consult a dermatologist.");

            // 3. Persist prediction to database
            SkinPrediction prediction = SkinPrediction.builder()
                    .imageName(imageFile.getOriginalFilename())
                    .imagePath(savedImagePath)
                    .predictedDisease(disease)
                    .confidenceScore(confidence)
                    .severityLevel(severity)
                    .recommendation(recommendation)
                    .patientName(patientName)
                    .patientAge(patientAge)
                    .status(SkinPrediction.PredictionStatus.COMPLETED)
                    .build();

            SkinPrediction saved = predictionRepository.save(prediction);
            log.info("Prediction saved with ID: {}", saved.getId());

            // 4. Build and return response
            return PredictionResponseDTO.builder()
                    .id(saved.getId())
                    .predictedDisease(disease)
                    .confidenceScore(confidence)
                    .severityLevel(severity)
                    .recommendation(recommendation)
                    .imageName(imageFile.getOriginalFilename())
                    .patientName(patientName)
                    .patientAge(patientAge)
                    .createdAt(saved.getCreatedAt())
                    .status("COMPLETED")
                    .success(true)
                    .build();

        } catch (Exception e) {
            log.error("Error during analysis: {}", e.getMessage(), e);
            return PredictionResponseDTO.builder()
                    .success(false)
                    .errorMessage("Analysis failed: " + e.getMessage())
                    .status("FAILED")
                    .build();
        }
    }

    /**
     * Retrieve all predictions from the database.
     */
    public List<PredictionResponseDTO> getAllPredictions() {
        return predictionRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get a single prediction by ID.
     */
    public Optional<PredictionResponseDTO> getPredictionById(Long id) {
        return predictionRepository.findById(id).map(this::mapToDTO);
    }

    /**
     * Delete a prediction by ID.
     */
    public boolean deletePrediction(Long id) {
        if (predictionRepository.existsById(id)) {
            predictionRepository.deleteById(id);
            log.info("Deleted prediction with ID: {}", id);
            return true;
        }
        return false;
    }

    /**
     * Get disease frequency stats for the dashboard.
     */
    public Map<String, Long> getDiseaseStats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        predictionRepository.countByDisease()
                .forEach(row -> stats.put((String) row[0], (Long) row[1]));
        return stats;
    }

    // --- Private helpers ---

    private String saveImage(MultipartFile file) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        return filePath.toString();
    }

    private PredictionResponseDTO mapToDTO(SkinPrediction p) {
        return PredictionResponseDTO.builder()
                .id(p.getId())
                .predictedDisease(p.getPredictedDisease())
                .confidenceScore(p.getConfidenceScore())
                .severityLevel(p.getSeverityLevel())
                .recommendation(p.getRecommendation())
                .imageName(p.getImageName())
                .patientName(p.getPatientName())
                .patientAge(p.getPatientAge())
                .createdAt(p.getCreatedAt())
                .status(p.getStatus() != null ? p.getStatus().name() : "COMPLETED")
                .success(true)
                .build();
    }
}
