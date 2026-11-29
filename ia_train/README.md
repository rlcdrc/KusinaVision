# Ingredient detector dataset

The original `data.yaml` points both `train` and `val` at the same image
directory. Its saved checkpoint metrics are therefore not a held-out evaluation.

The source set currently contains 1,532 Ultralytics-supported images with labels,
1,486 unique image-content groups, and labels for 31 of the 97 declared classes.
Two supported images have no matching label; one label file has no image.
Exact duplicate files are kept in the same split to prevent content leakage.

## Prepare reproducible splits

From the project root:

```powershell
py ia_train\prepare_dataset.py --seed 42
py -m unittest discover -s ia_train\tests -v
```

This writes `ia_train/splits/train.txt`, `val.txt`, `test.txt`,
`data.yaml`, and `report.json`. The source images are not moved or modified.
Review the report and class coverage before training. Images and labels not
usable for detection are listed as exclusions.

## Train and evaluate

For a quick CPU-only pipeline check, run a short pilot:

```powershell
py ia_train\train_evaluate.py --epochs 5 --imgsz 320 --batch 16 --device cpu --workers 0 --name kusinavision-yolov8n-pilot-320-5ep
```

Its test metrics are held out but preliminary—the model has only trained for five epochs.
Use the full configuration below for a more meaningful result:

```powershell
py ia_train\train_evaluate.py --epochs 50 --imgsz 320 --batch 16 --device cpu --workers 0 --name kusinavision-yolov8n-heldout-320-50ep
```

Training starts from the COCO-pretrained `yolov8n.pt`, trains using only the
train split, selects weights using the validation split, and evaluates the test
split once. Test metrics and per-class results are saved beside the new run.
This intentionally does not fine-tune from `yolov8n_50ep_best.pt`, because the
existing checkpoint was trained with the original overlapping train/validation
directory and would leak test information.

The completed 50-epoch CPU run above evaluated 159 held-out images and produced
precision 0.6663, recall 0.7102, mAP@50 0.7346, and mAP@50-95 0.4930.
These aggregate scores cover the 31 classes represented in the dataset, not all
97 declared classes. The generated `test_metrics.json` includes per-class
results.

The first run downloads `yolov8n.pt` if it is not cached. Use `--device 0` if
CUDA is available. The current checked environment is CPU-only, so 50 epochs
can take a while. Add training examples for the 66
currently unrepresented classes before claiming support for all 97 classes.
