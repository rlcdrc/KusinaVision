import tempfile
import unittest
from pathlib import Path

from ia_train.prepare_dataset import build_split


class PrepareDatasetTests(unittest.TestCase):
    def make_dataset(self, root: Path) -> None:
        (root / "images" / "train").mkdir(parents=True)
        (root / "labels" / "train").mkdir(parents=True)
        (root / "data.yaml").write_text(
            "nc: 3\nnames: [garlic, onion, egg]\n",
            encoding="utf-8",
        )
        for index in range(60):
            image = root / "images" / "train" / f"sample-{index}.jpg"
            image.write_bytes(f"image-{index}".encode())
            class_id = index % 3
            (root / "labels" / "train" / f"sample-{index}.txt").write_text(
                f"{class_id} 0.5 0.5 0.3 0.3\n",
                encoding="utf-8",
            )

        duplicate = root / "images" / "train" / "duplicate.jpg"
        duplicate.write_bytes((root / "images" / "train" / "sample-0.jpg").read_bytes())
        (root / "labels" / "train" / "duplicate.txt").write_text(
            "0 0.5 0.5 0.3 0.3\n",
            encoding="utf-8",
        )

        (root / "images" / "train" / "no-label.jpg").write_bytes(b"unlabelled")
        (root / "labels" / "train" / "orphan.txt").write_text(
            "1 0.5 0.5 0.2 0.2\n",
            encoding="utf-8",
        )

    def test_split_is_deterministic_disjoint_and_keeps_exact_duplicates_together(self) -> None:
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            self.make_dataset(root)
            first = build_split(root, seed=21)
            first_files = {
                name: (root / "splits" / f"{name}.txt").read_text(encoding="utf-8")
                for name in ("train", "val", "test")
            }
            second = build_split(root, seed=21)
            second_files = {
                name: (root / "splits" / f"{name}.txt").read_text(encoding="utf-8")
                for name in ("train", "val", "test")
            }

            self.assertEqual(first["images_by_split"], second["images_by_split"])
            self.assertEqual(first_files, second_files)
            self.assertEqual(first["supported_labelled_images"], 61)
            self.assertEqual(first["exact_duplicate_groups"], 1)
            self.assertEqual(len(first["exclusions"]["images_without_labels"]), 1)
            self.assertEqual(len(first["exclusions"]["orphan_labels"]), 1)

            split_lines = {
                name: set(content.splitlines())
                for name, content in first_files.items()
            }
            for left, left_files in split_lines.items():
                for right, right_files in split_lines.items():
                    if left < right:
                        self.assertFalse(left_files & right_files)

            duplicate_a = str((root / "images" / "train" / "sample-0.jpg").resolve()).replace("\\", "/")
            duplicate_b = str((root / "images" / "train" / "duplicate.jpg").resolve()).replace("\\", "/")
            locations = [
                name for name, paths in split_lines.items()
                if duplicate_a in paths or duplicate_b in paths
            ]
            self.assertEqual(len(locations), 1)
            self.assertIn(duplicate_a, split_lines[locations[0]])
            self.assertIn(duplicate_b, split_lines[locations[0]])

    def test_invalid_class_id_is_rejected(self) -> None:
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            self.make_dataset(root)
            label = root / "labels" / "train" / "sample-0.txt"
            label.write_text("3 0.5 0.5 0.3 0.3\n", encoding="utf-8")
            with self.assertRaisesRegex(ValueError, "outside 0..2"):
                build_split(root)

    def test_class_name_order_must_match_label_index_file(self) -> None:
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            self.make_dataset(root)
            (root / "labels.txt").write_text("onion\ngarlic\negg\n", encoding="utf-8")
            with self.assertRaisesRegex(ValueError, "class order does not match"):
                build_split(root)


if __name__ == "__main__":
    unittest.main()
