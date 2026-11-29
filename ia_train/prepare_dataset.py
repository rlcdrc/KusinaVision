"""Create reproducible, duplicate-grouped YOLO train/validation/test splits."""

from __future__ import annotations

import argparse
import hashlib
import json
import random
from collections import Counter, defaultdict
from dataclasses import dataclass
from pathlib import Path
from typing import Iterable

import yaml
from ultralytics.data.utils import IMG_FORMATS


SPLIT_RATIOS = {"train": 0.8, "val": 0.1, "test": 0.1}
SPLIT_NAMES = tuple(SPLIT_RATIOS)
SUPPORTED_EXTENSIONS = {f".{extension.lower()}" for extension in IMG_FORMATS}


@dataclass(frozen=True)
class Sample:
    image: Path
    label: Path
    class_ids: frozenset[int]
    instances: Counter[int]
    digest: str


def _read_class_names(dataset_yaml: Path) -> list[str]:
    config = yaml.safe_load(dataset_yaml.read_text(encoding="utf-8"))
    names = config.get("names") if isinstance(config, dict) else None
    if isinstance(names, dict):
        names = [names[key] for key in sorted(names, key=lambda key: int(key))]
    if not isinstance(names, list) or not names or not all(isinstance(name, str) for name in names):
        raise ValueError(f"{dataset_yaml} must define a non-empty names list.")
    if config.get("nc", len(names)) != len(names):
        raise ValueError(f"{dataset_yaml} declares nc={config['nc']} but has {len(names)} names.")
    return names


def _parse_label(label_path: Path, class_count: int) -> Counter[int]:
    counts: Counter[int] = Counter()
    for line_number, line in enumerate(label_path.read_text(encoding="utf-8-sig").splitlines(), 1):
        values = line.split()
        if len(values) != 5:
            raise ValueError(f"{label_path}:{line_number}: expected 5 YOLO fields, got {len(values)}.")
        try:
            class_id = int(values[0])
            coordinates = [float(value) for value in values[1:]]
        except ValueError as exc:
            raise ValueError(f"{label_path}:{line_number}: invalid YOLO annotation.") from exc
        if not 0 <= class_id < class_count:
            raise ValueError(
                f"{label_path}:{line_number}: class id {class_id} is outside 0..{class_count - 1}."
            )
        if any(value < 0 or value > 1 for value in coordinates):
            raise ValueError(f"{label_path}:{line_number}: normalized box values must be between 0 and 1.")
        counts[class_id] += 1
    return counts


def _load_samples(dataset_root: Path, class_count: int) -> tuple[list[Sample], dict[str, list[str]]]:
    images_dir = dataset_root / "images" / "train"
    labels_dir = dataset_root / "labels" / "train"
    if not images_dir.is_dir() or not labels_dir.is_dir():
        raise FileNotFoundError(f"Expected {images_dir} and {labels_dir}.")

    exclusions: dict[str, list[str]] = {
        "unsupported_images": [],
        "images_without_labels": [],
        "orphan_labels": [],
    }
    supported_images: list[Path] = []
    image_stems: dict[str, list[Path]] = defaultdict(list)
    for image_path in sorted(path for path in images_dir.iterdir() if path.is_file()):
        if image_path.suffix.lower() not in SUPPORTED_EXTENSIONS:
            exclusions["unsupported_images"].append(str(image_path.relative_to(dataset_root)))
        else:
            supported_images.append(image_path)
            image_stems[image_path.stem.casefold()].append(image_path)
    ambiguous_stems = [paths for paths in image_stems.values() if len(paths) > 1]
    if ambiguous_stems:
        examples = "; ".join(", ".join(path.name for path in paths) for paths in ambiguous_stems[:5])
        raise ValueError(f"Image filenames share label stems and are ambiguous: {examples}")

    samples: list[Sample] = []
    matched_labels: set[Path] = set()
    for image_path in supported_images:
        label_path = labels_dir / f"{image_path.stem}.txt"
        if not label_path.is_file():
            exclusions["images_without_labels"].append(str(image_path.relative_to(dataset_root)))
            continue
        matched_labels.add(label_path.resolve())
        instances = _parse_label(label_path, class_count)
        digest = hashlib.sha256(image_path.read_bytes()).hexdigest()
        samples.append(Sample(image_path, label_path, frozenset(instances), instances, digest))

    for label_path in sorted(labels_dir.glob("*.txt")):
        if label_path.resolve() not in matched_labels:
            exclusions["orphan_labels"].append(str(label_path.relative_to(dataset_root)))
    if not samples:
        raise ValueError(f"No supported, labelled images found under {images_dir}.")
    return samples, exclusions


def _group_by_image_hash(samples: Iterable[Sample]) -> list[list[Sample]]:
    grouped: dict[str, list[Sample]] = defaultdict(list)
    for sample in samples:
        grouped[sample.digest].append(sample)
    return [grouped[digest] for digest in sorted(grouped)]


def _iterative_group_split(
    groups: list[list[Sample]], seed: int
) -> dict[str, list[list[Sample]]]:
    rng = random.Random(seed)
    total_images = sum(len(group) for group in groups)
    desired_sizes = {name: total_images * SPLIT_RATIOS[name] for name in SPLIT_NAMES}
    classes = sorted({class_id for group in groups for sample in group for class_id in sample.class_ids})
    desired_class_groups = {
        class_id: {
            name: sum(
                any(class_id in sample.class_ids for sample in group)
                for group in groups
            ) * SPLIT_RATIOS[name]
            for name in SPLIT_NAMES
        }
        for class_id in classes
    }

    remaining = list(groups)
    rng.shuffle(remaining)
    assigned: dict[str, list[list[Sample]]] = {name: [] for name in SPLIT_NAMES}
    assigned_sizes = Counter()
    assigned_class_groups = {class_id: Counter() for class_id in classes}

    while remaining:
        remaining_presence = {
            class_id: [
                group for group in remaining
                if any(class_id in sample.class_ids for sample in group)
            ]
            for class_id in classes
        }
        active = [class_id for class_id in classes if remaining_presence[class_id]]
        if active:
            rarest_count = min(len(remaining_presence[class_id]) for class_id in active)
            rarest_classes = [
                class_id for class_id in active
                if len(remaining_presence[class_id]) == rarest_count
            ]
            chosen_class = rng.choice(rarest_classes)
            group = rng.choice(remaining_presence[chosen_class])
        else:
            group = remaining[0]

        group_classes = {
            class_id for sample in group for class_id in sample.class_ids
        }
        group_size = len(group)

        def split_score(split_name: str) -> float:
            class_deficit = sum(
                max(0.0, desired_class_groups[class_id][split_name]
                    - assigned_class_groups[class_id][split_name])
                / max(1.0, desired_class_groups[class_id][split_name])
                for class_id in group_classes
            )
            size_deficit = max(0.0, desired_sizes[split_name] - assigned_sizes[split_name]) / max(
                1.0, desired_sizes[split_name]
            )
            overflow = max(
                0.0,
                assigned_sizes[split_name] + group_size - desired_sizes[split_name],
            ) / max(1.0, desired_sizes[split_name])
            return class_deficit + size_deficit - 2.0 * overflow + rng.random() * 1e-6

        selected_split = max(SPLIT_NAMES, key=split_score)
        assigned[selected_split].append(group)
        assigned_sizes[selected_split] += group_size
        for class_id in group_classes:
            assigned_class_groups[class_id][selected_split] += 1
        remaining.remove(group)

    return assigned


def build_split(dataset_root: Path, seed: int = 42) -> dict:
    dataset_root = dataset_root.resolve()
    source_yaml = dataset_root / "data.yaml"
    if not source_yaml.is_file():
        raise FileNotFoundError(f"Dataset YAML not found: {source_yaml}")
    class_names = _read_class_names(source_yaml)
    label_names_file = dataset_root / "labels.txt"
    if label_names_file.is_file():
        label_names = [
            line.strip()
            for line in label_names_file.read_text(encoding="utf-8-sig").splitlines()
            if line.strip()
        ]
        if label_names != class_names:
            raise ValueError("labels.txt class order does not match data.yaml names.")
    samples, exclusions = _load_samples(dataset_root, len(class_names))
    groups = _group_by_image_hash(samples)
    assigned_groups = _iterative_group_split(groups, seed)

    splits_dir = dataset_root / "splits"
    splits_dir.mkdir(parents=True, exist_ok=True)
    report_class_counts: dict[str, dict[str, dict[str, int]]] = {}
    split_images: dict[str, list[Sample]] = {}
    sample_split: dict[Path, str] = {}

    for split_name in SPLIT_NAMES:
        split_groups = assigned_groups[split_name]
        split_samples = sorted(
            (sample for group in split_groups for sample in group),
            key=lambda sample: str(sample.image).casefold(),
        )
        split_images[split_name] = split_samples
        for sample in split_samples:
            sample_split[sample.image.resolve()] = split_name
        (splits_dir / f"{split_name}.txt").write_text(
            "".join(f"{sample.image.resolve().as_posix()}\n" for sample in split_samples),
            encoding="utf-8",
        )
        class_rows = {}
        for class_id, class_name in enumerate(class_names):
            class_rows[class_name] = {
                "images": sum(class_id in sample.class_ids for sample in split_samples),
                "instances": sum(sample.instances[class_id] for sample in split_samples),
            }
        report_class_counts[split_name] = class_rows

    config = {
        "path": dataset_root.as_posix(),
        "train": "splits/train.txt",
        "val": "splits/val.txt",
        "test": "splits/test.txt",
        "nc": len(class_names),
        "names": class_names,
    }
    split_yaml = splits_dir / "data.yaml"
    split_yaml.write_text(yaml.safe_dump(config, sort_keys=False, allow_unicode=True), encoding="utf-8")

    unique_group_split: dict[str, str] = {}
    for split_name, split_groups in assigned_groups.items():
        for group in split_groups:
            unique_group_split[group[0].digest] = split_name
    report = {
        "seed": seed,
        "ratios": SPLIT_RATIOS,
        "source": str(dataset_root),
        "split_yaml": str(split_yaml),
        "supported_labelled_images": len(samples),
        "unique_image_groups": len(groups),
        "exact_duplicate_groups": sum(len(group) > 1 for group in groups),
        "images_by_split": {name: len(split_images[name]) for name in SPLIT_NAMES},
        "duplicate_groups_by_split": {
            name: sum(split == name and len(group) > 1 for group in groups
                      for split in [unique_group_split[group[0].digest]])
            for name in SPLIT_NAMES
        },
        "classes": class_names,
        "classes_with_instances": sum(
            sum(sample.instances[class_id] for sample in samples) > 0
            for class_id in range(len(class_names))
        ),
        "class_counts_by_split": report_class_counts,
        "exclusions": exclusions,
    }

    digest_splits = {
        split_name: {sample.digest for sample in split_images[split_name]}
        for split_name in SPLIT_NAMES
    }
    for left_index, left_name in enumerate(SPLIT_NAMES):
        for right_name in SPLIT_NAMES[left_index + 1:]:
            overlap = digest_splits[left_name] & digest_splits[right_name]
            if overlap:
                raise AssertionError(f"Duplicate image leakage between {left_name} and {right_name}.")

    report_path = splits_dir / "report.json"
    report_path.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    return report


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--dataset", type=Path, default=Path(__file__).resolve().parent)
    parser.add_argument("--seed", type=int, default=42)
    arguments = parser.parse_args()
    report = build_split(arguments.dataset, arguments.seed)
    print(f"Prepared {report['supported_labelled_images']} labelled images.")
    print(f"Unique image groups (exact duplicates kept together): {report['unique_image_groups']}.")
    print(f"Split sizes: {report['images_by_split']}")
    print(
        f"Classes with any labeled instances: "
        f"{sum(row['instances'] > 0 for row in report['class_counts_by_split']['train'].values())}"
        f"/{len(report['classes'])}"
    )
    print(f"Split config: {report['split_yaml']}")
    print(f"Audit report: {arguments.dataset.resolve() / 'splits' / 'report.json'}")


if __name__ == "__main__":
    main()
