#  Krishna Life Phases – AI-Powered Mythological Figure Identification

An AI-powered Android application that combines **Deep Learning, Computer Vision, and Retrieval-Augmented Generation (RAG)** to identify different life phases of Lord Krishna in Indian artworks and provide contextual mythological information.

The project explores the use of Artificial Intelligence for the identification, understanding, and digital preservation of Indian cultural heritage.

## Features

### 1. Image-Based Krishna Identification
- Deep learning-based object detection using YOLO.
- Identification of 13 Krishna-related life phases and mythological episodes.
- Detection of Krishna representations in traditional and artistic images.
- Confidence-based prediction results.
- TensorFlow Lite model integration for mobile deployment.

### 2. Ask About Krishna – RAG-Based Question Answering

An interactive knowledge assistant that answers questions about Krishna using a curated knowledge base.

The retrieval system uses a hybrid approach combining:

- **TF-IDF:** Retrieves documents based on lexical similarity.
- **Neural Embeddings:** Captures semantic similarity between queries and knowledge documents.
- **Hybrid Retrieval:** Combines both retrieval scores using weighted fusion.
- **LLM-based Generation:** Generates context-aware responses using retrieved documents.
- **Source Attribution:** Provides document references to support generated answers.

The hybrid retrieval score is calculated as:

`Hybrid Score = (0.35 × TF-IDF Score) + (0.65 × Embedding Score)`

Where the TF-IDF and embedding similarity scores contribute 35% and 65%, respectively.

### 3. Android Application
Developed using **Kotlin and Jetpack Compose**, the application provides three main functionalities:

- **ADD IMAGE** – Select an artwork from the device.
- **SCAN IMAGE** – Identify Krishna-related figures and episodes.
- **ASK ABOUT KRISHNA** – Ask questions and explore contextual mythological information.

---

##  Detection Categories

The detection model identifies the following 13 categories:

1. Balakrishna
2. Radha Krishna
3. Gopal
4. Murlidhar
5. Makhanchor
6. Parthasarathi
7. Draupadi Vastraharan
8. Rasalila
9. Putana Daman
10. Keshi Daman
11. Kaliya Daman
12. Bakasura Daman
13. Govardhan Dhari

A background/non-Krishna category is also included to distinguish unrelated visual content.

---

##  Technology Stack

| Component | Technology |
|---|---|
| Programming Languages | Python, Kotlin |
| Deep Learning | PyTorch |
| Object Detection | Ultralytics YOLO |
| Mobile Deployment | TensorFlow Lite |
| Android Development | Android Studio |
| UI Framework | Jetpack Compose |
| Information Retrieval | TF-IDF |
| Semantic Search | Neural Embeddings |
| LLM Runtime | Ollama |
| Language Model | Qwen 2.5 3B |
| Embedding Model | nomic-embed-text |
| Networking | OkHttp |
| Image Processing | OpenCV |

---

## ⚙️ Application Workflow

1. Open the Krishna Life Phases Android application.
2. Upload an Indian artwork using the ADD IMAGE option.
3. Select SCAN IMAGE to analyze the artwork.
4. View the predicted Krishna life phase and confidence score.
5. Use ASK ABOUT KRISHNA to ask questions about mythological episodes and receive knowledge-grounded answers.

---

##  System Architecture

The project consists of three major components:

**Computer Vision Module**
- Image preprocessing and augmentation.
- YOLO-based object detection.
- Model training and evaluation.
- PyTorch-to-TensorFlow Lite conversion.

**Knowledge Retrieval Module**
- Curated mythological knowledge base.
- TF-IDF-based lexical retrieval.
- Neural embedding-based semantic retrieval.
- Weighted hybrid document ranking.
- LLM-based response generation with source references.

**Android Application**
- Kotlin-based application logic.
- Jetpack Compose user interface.
- Image selection and scanning.
- Integration with the detection model and knowledge assistant.

---

## 📂 Repository Structure

```text
Mythological_Figure_Krishna_App/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/example/demo_app/
│           │       └── chat/
│           ├── assets/
│           └── AndroidManifest.xml
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

---

##  Getting Started

### Prerequisites

- Android Studio
- Android SDK
- Kotlin
- Android device or emulator
- Ollama (for the RAG-based question-answering functionality)

### Installation

**1. Clone the repository**

```bash
git clone https://github.com/Aanandi10/Mythological_Figure_Krishna_App.git
```

**2. Open the project**

Open the cloned repository in Android Studio.

**3. Sync Gradle**

Allow Android Studio to download and configure the required dependencies.

**4. Configure the application**

Configure the model assets and backend connection required for image detection and question answering.

For the RAG functionality, ensure that the required Ollama models and backend services are running and accessible.

**5. Run the application**

Connect an Android device or launch an emulator and run the project.

---

##  Future Scope

- Expansion of the dataset to include more mythological figures and artistic representations.
- Improved recognition across different Indian art styles and historical periods.
- Integration of a structured Knowledge Graph for entity and relationship-based retrieval.
- Multimodal retrieval combining visual and textual information.
- Support for multilingual mythological question answering.
- Extension towards broader AI-driven cultural heritage exploration.

---

## 👩‍💻 Author

**Aanandi Banerjee**

Research Interests: Deep Learning, Computer Vision, Cultural Heritage AI, Information Retrieval, and Knowledge-Based Systems.

GitHub: [Aanandi10](https://github.com/Aanandi10)

---

*Bringing Indian cultural heritage closer to people through Artificial Intelligence.* 🦚
