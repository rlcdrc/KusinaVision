# Ingredient detector dataset

The source `data.yaml` defines 97 ingredient classes. The image collection has 1,532 labeled images, 1,486 unique image-content groups, and labels for 31 classes. Two supported images have no matching label and one label file has no image. The split builder keeps exact duplicate files in the same split to reduce content leakage.

## Prepare a split report

From the project root, run:

```powershell
py ia_train\prepare_dataset.py --seed 42
```

This audits labels and writes `ia_train/splits/train.txt`, `val.txt`, `test.txt`, `data.yaml`, and `report.json` for the current computer. The generated folder is ignored by Git because its paths are machine-specific. Source images and labels are not moved or modified.

The training command also rebuilds these seeded splits automatically before each run. This prevents an old split manifest from pointing to another machine's folder.

## Train and evaluate

For a CPU run:

```powershell
py ia_train\train_evaluate.py --epochs 50 --imgsz 320 --batch 16 --device cpu --workers 0 --seed 42 --name kusinavision-yolov8n-cpu-320-50ep
```

For a Colab GPU run, first select a GPU runtime, clone this repository, install `requirements.txt`, then run:

```bash
python ia_train/train_evaluate.py --model yolov8n.pt --epochs 50 --imgsz 320 --batch 16 --device 0 --workers 2 --seed 42 --name kusinavision-yolov8n-colab-320-50ep
```

Training starts from COCO-pretrained `yolov8n.pt`, trains on the train split, selects weights using validation data, and evaluates the test split once. Each run saves `best.pt`, `last.pt`, plots, and a per-class `test_metrics.json` under `ia_train/runs/<run-name>/`. Test plots are saved under the matching `-test` folder.

### Current held-out result

The app's default model was trained for 50 epochs at 320px using a Tesla T4 GPU and evaluated on 159 held-out images:

| Metric | Result |
| --- | ---: |
| Precision | 0.692 |
| Recall | 0.725 |
| mAP@50 | 0.759 |
| mAP@50-95 | 0.499 |

The full report, per-class metrics, training curve, and test plots are in `ia_train/evaluation/colab-320-50ep/`. These results cover the 31 classes represented in the dataset, not every declared class.

The app uses `ia_train/models/yolov8n_colab_320_50ep.pt`. The old `yolov8n_50ep_best.pt` was trained with overlapping train and validation data and is kept only as a reference checkpoint.

## Dataset provenance

The repository does not yet record the original source URLs or redistribution licenses for the bundled images. Confirm and add the source and license information before redistributing the dataset. The first training run downloads the COCO-pretrained `yolov8n.pt` weights from Ultralytics if they are not already cached.