package com.skindisease.service;

import com.skindisease.dto.PredictionResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

/**
 * Service that communicates with the Python ML microservice.
 * Falls back to mock prediction if ML service is unavailable.
 */
@Service
public class MLClientService {

    private static final Logger log = LoggerFactory.getLogger(MLClientService.class);

    @Value("${ml.service.url}")
    private String mlServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    // Disease database with descriptions and recommendations
    private static final Map<String, String[]> DISEASE_INFO = new LinkedHashMap<>() {{
        put("Melanoma",         new String[]{"HIGH",    "Consult a dermatologist immediately. Melanoma is a serious form of skin cancer requiring urgent medical attention."});
        put("Basal Cell Carcinoma", new String[]{"HIGH","Schedule an urgent appointment with a dermatologist. Basal cell carcinoma is the most common skin cancer."});
        put("Actinic Keratosis", new String[]{"MEDIUM", "See a dermatologist soon. Actinic keratosis is a precancerous skin condition caused by UV damage."});
        put("Eczema",           new String[]{"LOW",     "Avoid irritants, keep skin moisturized. Consult a doctor if symptoms persist or worsen."});
        put("Psoriasis",        new String[]{"MEDIUM",  "Topical treatments may help. Consult a dermatologist for a proper treatment plan."});
        put("Ringworm",         new String[]{"LOW",     "Antifungal creams are usually effective. Keep the affected area clean and dry."});
        put("Rosacea",          new String[]{"LOW",     "Avoid triggers like sun exposure and spicy food. A dermatologist can prescribe topical treatments."});
        put("Healthy Skin",     new String[]{"NONE",    "No disease detected. Continue regular skin care and sun protection."});
    }};

    /**
     * Calls the ML service with the uploaded image file.
     * Falls back to mock prediction if ML service is unreachable.
     */
    public Map<String, Object> predict(MultipartFile imageFile) {
        try {
            log.info("Calling ML service at: {}", mlServiceUrl);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Encode image to base64
            String base64Image = Base64.getEncoder().encodeToString(imageFile.getBytes());

            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("image", base64Image);
            requestBody.put("filename", imageFile.getOriginalFilename());

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    mlServiceUrl, HttpMethod.POST, entity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                log.info("ML service responded successfully");
                return response.getBody();
            }

        } catch (Exception e) {
            log.warn("ML service unavailable, using mock prediction: {}", e.getMessage());
        }

        // Fallback: Mock prediction (simulates ML output)
        return getMockPrediction();
    }

    /**
     * Mock prediction — simulates ML model output for demo/testing.
     * In production, this is replaced by the real ML service response.
     */
    private Map<String, Object> getMockPrediction() {
        List<String> diseases = new ArrayList<>(DISEASE_INFO.keySet());
        String predicted = diseases.get(new Random().nextInt(diseases.size()));
        double confidence = 70.0 + (new Random().nextDouble() * 25.0); // 70–95%

        String[] info = DISEASE_INFO.get(predicted);
        Map<String, Object> result = new HashMap<>();
        result.put("disease", predicted);
        result.put("confidence", Math.round(confidence * 100.0) / 100.0);
        result.put("severity", info[0]);
        result.put("recommendation", info[1]);
        result.put("mock", true);
        return result;
    }

    public String getRecommendation(String disease) {
        return DISEASE_INFO.getOrDefault(disease, new String[]{"UNKNOWN", "Please consult a medical professional."})[1];
    }

    public String getSeverity(String disease) {
        return DISEASE_INFO.getOrDefault(disease, new String[]{"UNKNOWN", ""})[0];
    }
}
