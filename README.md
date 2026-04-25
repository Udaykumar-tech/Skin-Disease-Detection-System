# 🔬 Skin Disease Detection System

A full-stack web application for detecting skin diseases using **Java Spring Boot**, **REST APIs**, **Oracle DB**, **HTML/CSS/JavaScript**, and a **Python Machine Learning** microservice.

> Built as part of a Software Engineering portfolio by **Ramanaboina Venkata Uday Kumar**  
> B.Tech CSE (AI & ML) | VIT-AP University | CGPA: 8.41

---

## 🧪 Features

- 📸 **Upload skin images** via drag-and-drop or file browser
- 🤖 **AI-powered prediction** — detects 8 skin conditions with confidence score
- 📊 **Prediction history** — all results saved to Oracle DB (H2 for local dev)
- 📈 **Dashboard stats** — disease frequency, severity breakdown
- 🔗 **REST API** — clean endpoints consumed by the frontend
- 🐍 **Python ML microservice** — Flask API with MobileNetV2 (TensorFlow)
- 🏥 **Recommendations** — actionable medical advice per disease

---

## 🏗️ Tech Stack

| Layer       | Technology                                    |
|-------------|-----------------------------------------------|
| Backend     | Java 17, Spring Boot 3.2, Spring Data JPA     |
| Frontend    | HTML5, CSS3, JavaScript (Vanilla + Thymeleaf) |
| Database    | Oracle DB (H2 for local dev)                  |
| ML Service  | Python 3.10, Flask, TensorFlow, MobileNetV2   |
| Build Tool  | Maven                                         |
| Tools       | Git, Postman, VS Code, IntelliJ               |

---

## 🗂️ Project Structure

```
skin-disease-detection/
├── src/main/
│   ├── java/com/skindisease/
│   │   ├── SkinDiseaseApplication.java     # Entry point
│   │   ├── controller/
│   │   │   ├── SkinDiseaseController.java  # REST API
│   │   │   └── PageController.java         # HTML pages
│   │   ├── service/
│   │   │   ├── SkinDiseaseService.java     # Business logic
│   │   │   └── MLClientService.java        # Calls Python ML API
│   │   ├── model/
│   │   │   └── SkinPrediction.java         # JPA Entity
│   │   ├── repository/
│   │   │   └── SkinPredictionRepository.java
│   │   └── dto/
│   │       ├── PredictionRequestDTO.java
│   │       └── PredictionResponseDTO.java
│   └── resources/
│       ├── application.properties
│       ├── templates/
│       │   ├── index.html                  # Upload page
│       │   └── history.html               # History page
│       └── static/
│           ├── css/style.css
│           └── js/app.js, history.js
├── ml-service/
│   ├── app.py                             # Flask ML API
│   ├── train_model.py                     # Model training script
│   └── requirements.txt
├── docs/
│   └── oracle_schema.sql                  # Oracle DB schema
└── pom.xml
```

---

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- Python 3.10+ (for ML service)
- Oracle DB / H2 (H2 is pre-configured for dev)

### 1. Run Spring Boot Backend

```bash
cd skin-disease-detection
mvn spring-boot:run
```

Open: **http://localhost:8080**  
H2 Console: **http://localhost:8080/h2-console** (JDBC URL: `jdbc:h2:mem:skindb`)

### 2. Run Python ML Service (Optional — app works without it)

```bash
cd ml-service
pip install -r requirements.txt
python app.py
```

ML service runs at: **http://localhost:5000**  
Health check: **http://localhost:5000/health**

> ⚠️ If the ML service is not running, the app automatically uses **mock predictions** for demo purposes.

### 3. Switch to Oracle DB (Production)

In `application.properties`, comment out H2 config and uncomment Oracle:

```properties
spring.datasource.url=jdbc:oracle:thin:@localhost:1521:xe
spring.datasource.driver-class-name=oracle.jdbc.OracleDriver
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.OracleDialect
```

Run the schema: `docs/oracle_schema.sql`

---

## 🌐 REST API Endpoints

| Method   | Endpoint                          | Description                   |
|----------|-----------------------------------|-------------------------------|
| `POST`   | `/api/v1/predictions/analyze`     | Upload image & get prediction |
| `GET`    | `/api/v1/predictions`             | Get all predictions           |
| `GET`    | `/api/v1/predictions/{id}`        | Get prediction by ID          |
| `DELETE` | `/api/v1/predictions/{id}`        | Delete a prediction           |
| `GET`    | `/api/v1/predictions/stats`       | Get disease frequency stats   |

### Sample Request (using curl)

```bash
curl -X POST http://localhost:8080/api/v1/predictions/analyze \
  -F "image=@skin_sample.jpg" \
  -F "patientName=John Doe" \
  -F "patientAge=30"
```

### Sample Response

```json
{
  "id": 1,
  "predictedDisease": "Eczema",
  "confidenceScore": 87.5,
  "severityLevel": "LOW",
  "recommendation": "Avoid irritants, keep skin moisturized...",
  "patientName": "John Doe",
  "patientAge": 30,
  "createdAt": "2024-01-15T10:30:00",
  "status": "COMPLETED",
  "success": true
}
```

---

## 🧬 Detectable Skin Conditions

| Disease                | Severity | Description                              |
|------------------------|----------|------------------------------------------|
| Melanoma               | 🔴 HIGH  | Serious form of skin cancer              |
| Basal Cell Carcinoma   | 🔴 HIGH  | Most common skin cancer                  |
| Actinic Keratosis      | 🟡 MEDIUM | Precancerous UV damage                  |
| Psoriasis              | 🟡 MEDIUM | Autoimmune skin condition               |
| Eczema                 | 🟢 LOW   | Inflammatory skin condition              |
| Ringworm               | 🟢 LOW   | Fungal skin infection                    |
| Rosacea                | 🟢 LOW   | Chronic skin redness                     |
| Healthy Skin           | ✅ NONE  | No disease detected                      |

---

## 🧠 ML Model Details

- **Architecture**: MobileNetV2 (Transfer Learning from ImageNet)
- **Input**: 224×224 RGB image
- **Output**: Softmax probabilities over 8 classes
- **Dataset**: ISIC Archive (International Skin Imaging Collaboration)
- **Training**: See `ml-service/train_model.py`

---

## 📬 Contact

**Ramanaboina Venkata Uday Kumar**  
📧 udaykumar.ramanaboina@gmail.com  
📍 VIT-AP University, Amaravati, India  

---

## 📄 License

This project is built for academic and portfolio purposes.
