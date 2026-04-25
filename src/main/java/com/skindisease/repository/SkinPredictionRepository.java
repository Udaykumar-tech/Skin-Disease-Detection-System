package com.skindisease.repository;

import com.skindisease.model.SkinPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for SkinPrediction entity.
 * Extends JpaRepository to provide CRUD operations.
 */
@Repository
public interface SkinPredictionRepository extends JpaRepository<SkinPrediction, Long> {

    // Find all predictions ordered by newest first
    List<SkinPrediction> findAllByOrderByCreatedAtDesc();

    // Find predictions by disease name
    List<SkinPrediction> findByPredictedDiseaseContainingIgnoreCase(String disease);

    // Find predictions by patient name
    List<SkinPrediction> findByPatientNameContainingIgnoreCase(String patientName);

    // Count predictions by disease
    @Query("SELECT s.predictedDisease, COUNT(s) FROM SkinPrediction s GROUP BY s.predictedDisease ORDER BY COUNT(s) DESC")
    List<Object[]> countByDisease();

    // Find top 5 recent predictions
    List<SkinPrediction> findTop5ByOrderByCreatedAtDesc();
}
