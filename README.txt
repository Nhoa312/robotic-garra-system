Robotic Surgical Instrument Detection and Manipulation System


This project presents a real-time computer vision system for the detection and classification of surgical instruments using a YOLOv8-based model. The system is integrated into a mobile Android application that communicates with a robotic arm via Bluetooth, enabling automated manipulation based on detected objects.

The system combines:
- Deep Learning (YOLOv8)
- Mobile Edge AI (TensorFlow Lite)
- Android Application (Kotlin + Jetpack Compose)
- Bluetooth-based robotic control

Objective:

To develop an assistive robotic system capable of detecting surgical instruments in real time and triggering predefined robotic arm movements based on visual input.

-System Architecture

The system is composed of four main modules:

1. Vision Module (YOLOv8)
   - Object detection of surgical instruments
   - Trained using Roboflow dataset

2. Model Training Module
   - YOLOv8n architecture
   - Data augmentation (HSV shifts, rotation, scaling, mosaic, mixup)

3. Mobile Inference Module
   - TensorFlow Lite model deployed on Android
   - Real-time camera processing

4. Robotic Control Module
   - Bluetooth communication with microcontroller
   - Predefined servo movement sequences

 Dataset

- Source: Roboflow 
- Classes:
  - Scalpel
  - Forceps
  - Straight Scissors
  - Curved Scissors

- Format: YOLO format
- Splits:
  - Training
  - Validation
  - Testing

-Model Training

The model used is YOLOv8n, optimized for real-time inference.

Key training parameters:

- Epochs: 70
- Image size: 320
- Batch size: 32
- Optimizer: AdamW
- Learning rate: 0.001

Data augmentation:

- HSV augmentation
- Rotation (±10°)
- Scaling and translation
- Mosaic
- MixUp
- Copy-paste augmentation



-Evaluation Metrics

The model was evaluated using standard object detection metrics:

- mAP@0.5: 0.8482
- mAP@0.5:0.95: 0.6853
- Precision: 0.7647
- Recall: 0.8933

-Per-class performance:
- Scalpel: high accuracy and recall
- Forceps: balanced performance
- Straight Scissors: moderate performance
- Curved Scissors: high recall but lower precision

---

Mobile Application

The Android application includes:

- Real-time camera inference
- Voice control module
- Manual control interface
- Bluetooth communication
- Robotic arm visualization

Vision behavior:

- Displays predicted class label
- Shows confidence score
- Handles unknown objects as “Unidentified Object”
- No bounding boxes displayed in UI


 Robotic Control Logic

The system uses a deterministic mapping strategy:

> Detected class → predefined servo movement sequence

Each surgical instrument triggers a specific motion pattern executed by the robotic arm via Bluetooth commands.

-Model Export

The trained model is exported to TensorFlow Lite for mobile deployment:

```bash
yolo export format=tflite imgsz=320