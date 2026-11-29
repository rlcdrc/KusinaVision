import os
import shutil
import tempfile
from pathlib import Path

from flask import Flask, request, jsonify
from PIL import Image

try:
    from ultralytics import YOLO
except (ImportError, OSError) as exc:
    YOLO = None
    print(f"[WARNING] Ultralytics could not be loaded: {exc}")

app = Flask(__name__)

# Load YOLOv8 model when it is available.
BASE_DIR = Path(__file__).resolve().parent
configured_model_path = Path(os.environ.get(
    "KUSINAVISION_MODEL",
    str(BASE_DIR / "ia_train" / "models" / "yolov8n_colab_320_50ep.pt")
))
MODEL_PATH = configured_model_path if configured_model_path.is_absolute() else BASE_DIR / configured_model_path
model = None
if YOLO is not None and MODEL_PATH.is_file():
    model = YOLO(str(MODEL_PATH))
elif YOLO is None:
    print("[WARNING] YOLO is unavailable; image uploads will be returned without detections.")
else:
    print(f"[WARNING] YOLO model not found: {MODEL_PATH}")

DATA_DIR = Path(os.environ.get("KUSINAVISION_DATA_DIR", str(Path(tempfile.gettempdir()) / "KusinaVision")))
UPLOAD_FOLDER = str(DATA_DIR / "uploads")
DETECTION_DIR = DATA_DIR / "runs" / "detect"
OUTPUT_DIR = str(DETECTION_DIR / "predict")

os.makedirs(UPLOAD_FOLDER, exist_ok=True)
os.makedirs(OUTPUT_DIR, exist_ok=True)

@app.route('/health', methods=['GET'])
def health():
    return jsonify({"status": "ok", "model_loaded": model is not None})

@app.route('/detect', methods=['POST'])
def detect():
    if 'image' not in request.files:
        return jsonify({"error": "No image uploaded"}), 400

    image_file = request.files['image']
    uploaded_path = os.path.join(UPLOAD_FOLDER, image_file.filename)
    image_file.save(uploaded_path)

    if model is None:
        shutil.copyfile(uploaded_path, os.path.join(OUTPUT_DIR, os.path.basename(uploaded_path)))
        return jsonify({
            "annotated_path": os.path.abspath(os.path.join(OUTPUT_DIR, os.path.basename(uploaded_path))),
            "detections": [],
            "warning": f"YOLO model unavailable. Place a trained model at {MODEL_PATH}."
        })

    # 🧹 Clear old predictions to avoid confusion
    if os.path.exists(OUTPUT_DIR):
        shutil.rmtree(OUTPUT_DIR)
    os.makedirs(OUTPUT_DIR, exist_ok=True)

    # Preserve each image's native detail while capping inference at 1280px.
    with Image.open(uploaded_path) as uploaded_image:
        source_size = max(uploaded_image.size)
    inference_size = min(1280, max(320, ((source_size + 31) // 32) * 32))

    # Run YOLOv8 prediction
    results = model.predict(
        source=uploaded_path,
        imgsz=inference_size,
        conf=0.25,
        save=True,
        save_txt=False,
        project=str(DETECTION_DIR),
        name="predict",
        exist_ok=True
    )

    detections = []
    annotated_path = ""

    for result in results:
        # ⚠️ Use result.save_dir to get the annotated image folder
        annotated_image_path = os.path.join(result.save_dir, os.path.basename(uploaded_path))
        annotated_path = os.path.abspath(annotated_image_path)

        # Collect detections
        for box in result.boxes:
            cls_name = model.names[int(box.cls)]
            conf = float(box.conf)
            detections.append({
                "class_name": cls_name,
                "confidence": conf
            })

    print(f"[DEBUG] Annotated image path: {annotated_path}")  # helpful log

    return jsonify({
        "annotated_path": annotated_path,
        "detections": detections
    })


if __name__ == '__main__':
    app.run(host='127.0.0.1', port=5000, debug=False)
