"""Train on the prepared train split and evaluate once on the held-out test split."""

from __future__ import annotations

import argparse
import json
from datetime import datetime, timezone
from pathlib import Path

from ultralytics import YOLO

try:
    from .prepare_dataset import build_split
except ImportError:
    from prepare_dataset import build_split


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--dataset", type=Path, default=Path(__file__).resolve().parent)
    parser.add_argument("--model", default="yolov8n.pt", help="COCO-pretrained base weights, not the leaked checkpoint.")
    parser.add_argument("--epochs", type=int, default=50)
    parser.add_argument("--imgsz", type=int, default=640)
    parser.add_argument("--batch", type=int, default=16)
    parser.add_argument("--device", default="cpu", help="Training device, e.g. cpu or 0.")
    parser.add_argument("--workers", type=int, default=4)
    parser.add_argument("--seed", type=int, default=42)
    parser.add_argument("--name", default="kusinavision-yolov8n-split")
    arguments = parser.parse_args()

    dataset_root = arguments.dataset.resolve()
    # Rebuild the deterministic split here so generated paths match this machine.
    report = build_split(dataset_root, seed=arguments.seed)
    split_yaml = dataset_root / "splits" / "data.yaml"
    split_report = dataset_root / "splits" / "report.json"
    if not report["images_by_split"]["train"] or not report["images_by_split"]["val"] or not report["images_by_split"]["test"]:
        raise ValueError("Train, validation, and test splits must all contain images.")

    model = YOLO(arguments.model)
    training = model.train(
        data=str(split_yaml),
        epochs=arguments.epochs,
        imgsz=arguments.imgsz,
        batch=arguments.batch,
        device=arguments.device,
        workers=arguments.workers,
        project=str(dataset_root / "runs"),
        name=arguments.name,
        exist_ok=False,
        seed=report["seed"],
        deterministic=True,
        val=True,
        plots=True,
    )

    best_weights = Path(training.save_dir) / "weights" / "best.pt"
    if not best_weights.is_file():
        raise FileNotFoundError(f"Training did not produce best weights at {best_weights}.")

    evaluation_model = YOLO(str(best_weights))
    metrics = evaluation_model.val(
        data=str(split_yaml),
        split="test",
        imgsz=arguments.imgsz,
        batch=arguments.batch,
        device=arguments.device,
        plots=True,
        project=str(dataset_root / "runs"),
        name=f"{arguments.name}-test",
        exist_ok=False,
    )
    per_class = {}
    for metric_index, class_id in enumerate(metrics.box.ap_class_index):
        per_class[int(class_id)] = {
            "precision": float(metrics.box.p[metric_index]),
            "recall": float(metrics.box.r[metric_index]),
            "map50": float(metrics.box.ap50[metric_index]),
            "map50_95": float(metrics.box.ap[metric_index]),
        }
    results = {
        "evaluated_at_utc": datetime.now(timezone.utc).isoformat(),
        "training_stage": "pilot" if arguments.epochs < 50 else "full",
        "evaluation_note": (
            "Preliminary result only: fewer than 50 training epochs were requested."
            if arguments.epochs < 50
            else "Held-out test metrics from a fresh model trained on the train split."
        ),
        "weights": str(best_weights),
        "dataset_split_report": str(split_report),
        "epochs_requested": arguments.epochs,
        "imgsz": arguments.imgsz,
        "device": arguments.device,
        "test_images": report["images_by_split"]["test"],
        "metrics": {
            "precision": float(metrics.box.mp),
            "recall": float(metrics.box.mr),
            "map50": float(metrics.box.map50),
            "map50_95": float(metrics.box.map),
        },
        "per_class": {
            report["classes"][class_id]: dict(
                per_class.get(class_id, {
                    "precision": None,
                    "recall": None,
                    "map50": None,
                    "map50_95": None,
                }),
                test_instances=report["class_counts_by_split"]["test"][report["classes"][class_id]]["instances"],
            )
            for class_id in range(len(report["classes"]))
        },
    }
    results_path = Path(training.save_dir) / "test_metrics.json"
    results_path.write_text(json.dumps(results, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(results["metrics"], indent=2))
    print(f"Test metrics saved to {results_path}")
    print(f"Best weights saved to {best_weights}")


if __name__ == "__main__":
    main()
