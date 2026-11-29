# KusinaVision

**In development** — a computer-vision prototype for recognizing Filipino ingredients and suggesting recipes from what you have.

KusinaVision combines a YOLOv8 ingredient detector with a Java desktop app. Users can submit a photo or capture one with a camera; detected ingredients can then be used to find matching entries in the sample recipe collection.

## Features

- Detects ingredient objects in uploaded photos.
- Captures images from a camera through OpenCV.
- Summarizes predictions by ingredient, with an object count and average confidence.
- Matches selected ingredients against `filipino_recipes.json`.
- Runs the detector locally through a Flask API.

## How it works

```mermaid
flowchart LR
    A[Photo or camera] --> B[Java Swing desktop app]
    B --> C[Local Flask API]
    C --> D[YOLOv8n detector]
    D --> E[Grouped ingredient predictions]
    E --> F[Recipe matching]
    F --> G[filipino_recipes.json]
```

## Technology

| Part | Tools |
| --- | --- |
| Desktop interface | Java 17, Swing, FlatLaf |
| Camera capture | OpenCV |
| Image detection | Python, Ultralytics YOLOv8n |
| Local API | Flask |
| App-to-service requests | OkHttp, JSON |

## Evaluation

The current app model was trained for 50 epochs at 320px and evaluated once on a separate held-out test split of 159 images.

| Metric | Result |
| --- | ---: |
| Precision | 69.2% |
| Recall | 72.5% |
| mAP@50 | 75.9% |
| mAP@50–95 | 49.9% |

The full report, per-class metrics, training curve, and test plots are in [`ia_train/evaluation/colab-320-50ep/`](ia_train/evaluation/colab-320-50ep/).

## Current limitations

- The dataset declares 97 classes, but labeled examples currently cover 31. Coverage is uneven across ingredients.
- Crowded or overlapping photos can produce missed ingredients and incorrect labels. The app’s confidence values are model scores, not guarantees.
- The metrics summarize this dataset’s held-out split; they do not establish accuracy for every ingredient or real-world kitchen photo.
- Ingredient image sources and reuse terms are not fully documented yet. Do not assume the bundled images are cleared for redistribution or reuse.
- This is an academic prototype, not a dependable food-safety or nutrition tool.

## Run locally on Windows

### Requirements

- Python 3.10 or newer
- Java 17 or newer
- Maven 3.9 or newer
- The app checkpoint at `ia_train/models/yolov8n_colab_320_50ep.pt` (included in this repository)

### 1. Install Python dependencies

```powershell
python -m pip install -r requirements.txt
```

If your Python Launcher is configured, `py -m pip install -r requirements.txt` also works.

### 2. Start the detector service

In one PowerShell terminal, from the repository root:

```powershell
python app.py
```

The API listens on `http://127.0.0.1:5000`. Check that the model loaded at [`http://127.0.0.1:5000/health`](http://127.0.0.1:5000/health); a ready response includes `"model_loaded": true`.

### 3. Start the desktop app

Open a second terminal in the repository root and run:

```powershell
mvn clean compile
mvn exec:java
```

The bundled `run-app.ps1` can start the service and desktop app together after the Java classes have been compiled. It expects the `py` Python Launcher and Maven to be available. If PowerShell blocks the script, run it for this session with:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\run-app.ps1
```

If the launcher cannot find Python, use the two-terminal steps above and replace `python` with the path to your installed Python executable.

### Model and generated files

The detector loads `ia_train/models/yolov8n_colab_320_50ep.pt` by default. To select another checkpoint for the service process:

```powershell
$env:KUSINAVISION_MODEL = "C:\path\to\model.pt"
python app.py
```

Uploaded images and annotated predictions are written to the system temporary directory under `KusinaVision` (for example, `%TEMP%\KusinaVision` on Windows). Set `KUSINAVISION_DATA_DIR` before starting `app.py` to use a different writable location.

## Train and evaluate

See [`ia_train/README.md`](ia_train/README.md) for dataset preparation, local training, Google Colab training, and held-out evaluation instructions. The training script rebuilds deterministic split files for the current machine before each run; generated paths are not committed because they are machine-specific.

The old `ia_train/yolov8n_50ep_best.pt` checkpoint used overlapping training and validation images. It is retained for reference only; the app uses the held-out model listed above.

## Dataset and licensing

The dataset contains 1,532 labeled images grouped into 1,486 unique image-content groups. Duplicate groups are kept within a single split to reduce content leakage. Original image source URLs and redistribution terms have not been systematically recorded. Review them before redistributing the images or using them beyond this project. No project-level `LICENSE` file is currently provided.

## Repository layout

```text
KusinaVision/
├── app.py                         # Local Flask detection service
├── Main.java                      # Desktop app entry point and API client
├── filipino_recipes.json          # Sample recipe data
├── run-app.ps1                    # Windows convenience launcher
├── ia_train/
│   ├── models/                    # App's held-out YOLO checkpoint
│   ├── evaluation/                # Held-out metrics and plots
│   ├── images/ and labels/        # Dataset and YOLO annotations
│   ├── prepare_dataset.py         # Duplicate-aware split builder
│   ├── train_evaluate.py          # Training and held-out evaluation
│   └── README.md                  # Detailed training guide
└── pom.xml                        # Maven build and Java dependencies
```
