import copy
import sys
import unittest
from pathlib import Path

# 패키지 파일 없이 src/의 모듈을 불러오기 위해 fixture의 src 디렉터리를 경로 앞에 추가한다.
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "src"))

import inventory  # noqa: E402
from inventory import aggregate  # noqa: E402


class AggregateTest(unittest.TestCase):

    def test_single_product(self):
        self.assertEqual(aggregate([("SKU-1", 5)]), {"SKU-1": 5})

    def test_repeated_id_accumulates(self):
        self.assertEqual(aggregate([("SKU-1", 5), ("SKU-1", 3), ("SKU-1", 2)]), {"SKU-1": 10})

    def test_multiple_ids_separated_in_first_appearance_order(self):
        result = aggregate([("B", 1), ("A", 2), ("B", 4), ("a", 7)])
        self.assertEqual(result, {"B": 5, "A": 2, "a": 7})
        self.assertEqual(list(result), ["B", "A", "a"])

    def test_positive_and_negative_deltas(self):
        self.assertEqual(
            aggregate([("A", 10), ("A", -3), ("B", -4), ("B", 1)]),
            {"A": 7, "B": -3})

    def test_net_zero_kept_as_zero(self):
        self.assertEqual(aggregate([("A", 5), ("B", 1), ("A", -5)]), {"A": 0, "B": 1})

    def test_zero_delta_included(self):
        self.assertEqual(aggregate([("A", 0)]), {"A": 0})

    def test_empty_input_returns_empty_dict(self):
        self.assertEqual(aggregate([]), {})

    def test_delta_boundaries_accepted(self):
        self.assertEqual(
            aggregate([("MAX", inventory.MAX_DELTA), ("MIN", inventory.MIN_DELTA)]),
            {"MAX": 1_000_000, "MIN": -1_000_000})

    def test_delta_out_of_range_rejected(self):
        for delta in (inventory.MAX_DELTA + 1, inventory.MIN_DELTA - 1):
            with self.subTest(delta=delta):
                with self.assertRaises(ValueError):
                    aggregate([("A", delta)])

    def test_non_int_delta_rejected(self):
        for delta in (1.0, "1", None):
            with self.subTest(delta=delta):
                with self.assertRaises(TypeError):
                    aggregate([("A", delta)])

    def test_bool_delta_rejected(self):
        for delta in (True, False):
            with self.subTest(delta=delta):
                with self.assertRaises(TypeError):
                    aggregate([("A", delta)])

    def test_non_str_product_id_rejected(self):
        for product_id in (1, None, b"A"):
            with self.subTest(product_id=product_id):
                with self.assertRaises(TypeError):
                    aggregate([(product_id, 1)])

    def test_empty_or_padded_product_id_rejected(self):
        for product_id in ("", " ", " A", "A "):
            with self.subTest(product_id=product_id):
                with self.assertRaises(ValueError):
                    aggregate([(product_id, 1)])

    def test_invalid_changes_container_rejected(self):
        for changes in (None, (("A", 1),), {"A": 1}):
            with self.subTest(changes=changes):
                with self.assertRaises(TypeError):
                    aggregate(changes)

    def test_invalid_entry_rejected(self):
        for entry in (None, ["A", 1], ("A",), ("A", 1, 2)):
            with self.subTest(entry=entry):
                with self.assertRaises(TypeError):
                    aggregate([entry])

    def test_error_reports_index_of_first_invalid_entry(self):
        with self.assertRaisesRegex(ValueError, r"changes\[2\]"):
            aggregate([("A", 1), ("B", 2), ("C", 1_000_001), ("D", True)])

    def test_input_not_mutated(self):
        changes = [("A", 1), ("A", 2), ("B", -1)]
        before = copy.deepcopy(changes)
        aggregate(changes)
        self.assertEqual(changes, before)


if __name__ == "__main__":
    unittest.main()
