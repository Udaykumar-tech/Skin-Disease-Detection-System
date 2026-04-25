"""
Skin Disease Detection - Python ML Microservice
Author: Ramanaboina Venkata Uday Kumar

This Flask service:
- Accepts base64 image from Spring Boot
- Preprocesses the image (OpenCV)
- Runs inference using a trained CNN model (MobileNetV2)
- Returns predicted disease, confidence, severity, recommendation

To train your own model, use the train_model.py script.
For demo/testing, uses mock predictions if model is not present.
"""

import os
import json
import random
import base64
import logging
import numpy as np
from io import BytesIO
from PIL import Image
from flask import Flask, request, jsonify

# Optional: TensorFlow/Keras (comment out if not installed)
try:
    import tensorflow as tf
    from tensorflow.keras.models import load_model
    from tensorflow.keras.applications.mobilenet_v2 import preprocess_input
    TF_AVAILABLE = True
except ImportError:
    TF_AVAILABLE = False
    logging.warning("TensorFlow not installed. Running in mock mode.")

# Optional: OpenCV
try:
    import cv2
    CV2_AVAILABLE = True
except ImportError:
    CV2_AVAILABLE = False

app = Flask(__name__)
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# ---- Config ----
MODEL_PATH = "model/skin_disease_model.h5"
IMG_SIZE   = (224, 224)

# Disease classes (match your model's output layer order)
CLASSES = [
    "Actinic Keratosis",
    "Basal Cell Carcinoma",
    "Eczema",
    "Healthy Skin",
    "Melanoma",
    "Psoriasis",
    "Ringworm",
    "Rosacea"
]

DISEASE_META = {
    "Melanoma":             ("HIGH",   "Consult a dermatologist immediately. Melanoma is a serious form of skin cancer."),
    "Basal Cell Carcinoma": ("HIGH",   "Schedule an urgent appointment with a dermatologist."),
    "Actinic Keratosis":    ("MEDIUM", "See a dermatologist soon. This is a precancerous skin condition."),
    "Eczema":               ("LOW",    "Avoid irritants, keep skin moisturized. See a doctor if symptoms worsen."),
    "Psoriasis":            ("MEDIUM", "Topical treatments may help. Consult a dermatologist."),
    "Ringworm":             ("LOW",    "Antifungal cream is usually effective. Keep area clean and dry."),
    "Rosacea":              ("LOW",    "Avoid triggers like sun exposure. A dermatologist can help."),
    "Healthy Skin":         ("NONE",   "No disease detected. Continue regular skin care."),
}

# ---- Load Model ----
model = None
if TF_AVAILABLE and os.path.exists(MODEL_PATH):
    try:
        model = load_model(MODEL_PATH)
        logger.info(f"Model loaded from {MODEL_PATH}")
    except Exception as e:
        logger.warning(f"Could not load model: {e}. Using mock predictions.")
else:
    logger.warning("No model found at model/skin_disease_model.h5. Using mock predictions.")


def preprocess_image(image_bytes):
    """Preprocess image for MobileNetV2 input."""
    img = Image.open(BytesIO(image_bytes)).convert("RGB")
    img = img.resize(IMG_SIZE)
    img_array = np.array(img, dtype=np.float32)
    img_array = np.expand_dims(img_array, axis=0)
    if TF_AVAILABLE:
        img_array = preprocess_input(img_array)
    return img_array


def mock_predict():
    """Returns a random mock prediction for demo/testing."""
    disease = random.choice(CLASSES)
    confidence = round(random.uniform(70.0, 96.0), 2)
    severity, recommendation = DISEASE_META.get(disease, ("UNKNOWN", "Consult a professional."))
    return {
        "disease": disease,
        "confidence": confidence,
        "severity": severity,
        "recommendation": recommendation,
        "mock": True
    }


@app.route("/predict", methods=["POST"])
def predict():
    try:
        data = request.get_json()
        if not data or "image" not in data:
            return jsonify({"error": "No image provided"}), 400

        # Decode base64 image
        image_bytes = base64.b64decode(data["image"])

        # If model is available, use it
        if model is not None and TF_AVAILABLE:
            img_array = preprocess_image(image_bytes)
            predictions = model.predict(img_array)[0]
            top_idx = int(np.argmax(predictions))
            confidence = float(round(predictions[top_idx] * 100, 2))
            disease = CLASSES[top_idx] if top_idx < len(CLASSES) else "Unknown"

            severity, recommendation = DISEASE_META.get(disease, ("UNKNOWN", "Consult a professional."))
            return jsonify({
                "disease": disease,
                "confidence": confidence,
                "severity": severity,
                "recommendation": recommendation,
                "mock": False,
                "all_scores": {CLASSES[i]: round(float(predictions[i]) * 100, 2) for i in range(len(CLASSES))}
            })

        # Fallback to mock
        return jsonify(mock_predict())

    except Exception as e:
        logger.error(f"Prediction error: {e}", exc_info=True)
        return jsonify({"error": str(e)}), 500


@app.route("/health", methods=["GET"])
def health():
    return jsonify({
        "status": "UP",
        "model_loaded": model is not None,
        "tensorflow": TF_AVAILABLE,
        "classes": CLASSES
    })


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=True)
