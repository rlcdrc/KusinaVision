# KusinaVision

KusinaVision is a Filipino ingredient-recognition and recipe-discovery project. A YOLO object detector finds ingredient labels in an uploaded image; a Flask service returns detections to a Java Swing desktop application, which matches ingredients to recipes.

## Project highlights

- Trained a YOLOv8n ingredient detector from COCO-pretrained weights.
- Built a deterministic, duplicate-grouped 80/10/10 train, validation, and test workflow.
- Evaluated the current detector on 159 held-out images: precision **0.692**, recall **0.725**, mAP@50 **0.759**, and mAP@50-95 **0.499**.
- Connected the detector to a local Flask service and Java desktop app.

The dataset declares 97 ingredient labels, but only 31 have labeled examples. Results apply to the represented classes and should not be read as coverage of all 97.

## Requirements

- Java 17 or newer
- Python 3.10 or newer
- Maven
- The trained YOLO model in `ia_train/models/`

## Run the Python detection service

```powershell
py -m pip install -r requirements.txt
py app.py
```

The service uses `ia_train/models/yolov8n_colab_320_50ep.pt` by default. Set `KUSINAVISION_MODEL` to use another checkpoint. The service starts at `http://127.0.0.1:5000`.

The `/health` endpoint reports whether the detector loaded. If Ultralytics or the model is unavailable, the service starts with a warning and returns no detections.

## Train and evaluate

See [ia_train/README.md](ia_train/README.md) for dataset preparation and training instructions. `train_evaluate.py` rebuilds the seeded splits for the current machine before training, then evaluates the selected model on the separate test split.

The previous checkpoint, `ia_train/yolov8n_50ep_best.pt`, was trained with overlapping train and validation images. It is retained for reference and is not the app's default model.

## Java desktop application

```powershell
mvn clean compile
mvn exec:java
```

On Windows, `.\run-app.ps1` starts the local detection service and then opens the desktop application. Closing the app also stops the service.

## Dataset source and license

The source URLs and redistribution licenses for the bundled ingredient images have not yet been recorded in this repository. Confirm and document those terms before redistributing the dataset.

## Recipe data

`filipino_recipes.json` contains sample recipe data. Replace it with a complete recipe collection as needed. OpenCV is managed through Maven; a separate `opencv_java4120.dll` is normally not required.