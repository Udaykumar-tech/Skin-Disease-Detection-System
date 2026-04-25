package com.skindisease.controller;

import com.skindisease.dto.PredictionResponseDTO;
import com.skindisease.service.SkinDiseaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * REST API Controller for Skin Disease Detection.
 * Exposes endpoints consumed by the React/HTML frontend.
 */
@RestController
@RequestMapping("/api/v1/predictions")
@CrossOrigin(origins = "*")
public class SkinDiseaseController {

    private static final Logger log = LoggerFactory.getLogger(SkinDiseaseController.class);

    @Autowired
    private SkinDiseaseService skinDiseaseService;

    /**
     * POST /api/v1/predictions/analyze
     * Upload an image and get skin disease prediction.
     */
    @PostMapping("/analyze")
    public ResponseEntity<PredictionResponseDTO> analyzeImage(
            @RequestParam("image") MultipartFile imageFile,
            @RequestParam(value = "patientName", defaultValue = "Anonymous") String patientName,
            @RequestParam(value = "patientAge", defaultValue = "0") Integer patientAge) {

        log.info("Received analysis request for patient: {}, file: {}", patientName, imageFile.getOriginalFilename());

        if (imageFile.isEmpty()) {
            return ResponseEntity.badRequest().body(
                PredictionResponseDTO.builder()
                    .success(false)
                    .errorMessage("Please upload a valid image file.")
                    .build());
        }

        PredictionResponseDTO response = skinDiseaseService.analyzeImage(imageFile, patientName, patientAge);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/predictions
     * Retrieve all prediction history.
     */
    @GetMapping
    public ResponseEntity<List<PredictionResponseDTO>> getAllPredictions() {
        log.info("Fetching all predictions");
        return ResponseEntity.ok(skinDiseaseService.getAllPredictions());
    }

    /**
     * GET /api/v1/predictions/{id}
     * Get a single prediction by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PredictionResponseDTO> getPredictionById(@PathVariable Long id) {
        return skinDiseaseService.getPredictionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * DELETE /api/v1/predictions/{id}
     * Delete a prediction record.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletePrediction(@PathVariable Long id) {
        boolean deleted = skinDiseaseService.deletePrediction(id);
        if (deleted) {
            return ResponseEntity.ok(Map.of("message", "Prediction deleted successfully"));
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * GET /api/v1/predictions/stats
     * Get disease frequency statistics for dashboard.
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        return ResponseEntity.ok(skinDiseaseService.getDiseaseStats());
    }
}
