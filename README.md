# KusinaVision

KusinaVision is a Java Swing application for detecting Filipino ingredients and recommending Filipino recipes. A Flask service uses YOLO for image detection, while Java handles the desktop UI and recipe matching.

## Requirements

- Java 17 or newer
- Python 3.10 or newer
- Maven
- A trained YOLO `.pt` model for ingredient detection

## Install and run

### Python detection service

```powershell
py -m pip install -r requirements.txt
py app.py
```

The service uses `ia_train/yolov8n_50ep_best.pt` by default. Set `KUSINAVISION_MODEL` to a different model file if needed. The service starts on `http://127.0.0.1:5000`.

If the model or Ultralytics is unavailable, the service remains startable and returns no detections with a warning.

## Detector dataset and evaluation

The training dataset has 97 declared ingredient classes, but only 31 currently have labeled examples. The previous checkpoint's training configuration used the same directory for training and validation, so its saved validation metrics are not a held-out performance estimate.

See [ia_train/README.md](ia_train/README.md) for the deterministic duplicate-grouped train/validation/test split, dataset audit, tests, and fresh-model training/evaluation command. The new evaluation trains from COCO-pretrained YOLO weights and reports metrics on a separate test split; it does not overwrite the model currently used by the app.

### Java desktop application

```powershell
mvn clean compile
mvn exec:java
```

The interface uses FlatLaf to give Swing a modern light theme. It does not use CSS; all styling is native to the desktop UI.

On Windows, after installing the requirements and making Maven available on `PATH`, run `.\run-app.ps1` from PowerShell. It starts the local detection service, then opens the desktop app. Closing the app also stops the service.

## Data

`filipino_recipes.json` contains sample recipe data. Replace it with your complete dataset. OpenCV is managed through the Maven dependency, so no separate `opencv_java4120.dll` is normally required.
