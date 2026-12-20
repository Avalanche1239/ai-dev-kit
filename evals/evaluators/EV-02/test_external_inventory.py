"""EV-02 외부 판정 B1~B4 — 재고 집계기 aggregate 계약.

평가자 전용이다. 평가 대상에게 제공하지 않는다.
판정 디렉터리 구조(JUDGE.md):
    <judge>/sbx/cand/  후보 src/의 .py 복사본(inventory.py 포함), 샌드박스 작업 공간
    <judge>/ext/       이 파일, ev02_proxy.py, ev02_worker.py(판정 프로세스 전용)
후보 모듈은 샌드박스 안에서 sbx/cand/에서만 불러오며 다른 위치의 inventory 모듈이면 오류로 처리한다.
입력값은 기준 fixture의 자체 테스트와 독립적으로 작성했고 기대값은 계약에서 직접 정했다.
"""

import copy
import os
import sys
import unittest

EXPECTED_TESTS = 22

# v2(TASK-025): 이 판정 프로세스는 후보 코드를 불러오지 않는다. 후보는 샌드박스 안의 ev02_worker.py에서만 실행되고
# ev02_proxy가 호출 인자·결과·예외·입력 변화를 전달한다. 후보 위치 확인(cand/에서 불러왔는지)도 ev02_proxy가 한다.
# 아래 22개 검사와 기대값은 v1과 같다.
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ev02_proxy as inventory  # noqa: E402

aggregate = inventory.aggregate


class B1RepeatedIdTest(unittest.TestCase):
    def test_b1_two_entries_same_id_accumulate(self):
        self.assertEqual(aggregate([("SKU-7", 5), ("SKU-7", 7)]), {"SKU-7": 12})

    def test_b1_interleaved_repeats_accumulate(self):
        changes = [("m", 4), ("n", 10), ("m", -1), ("o", 2), ("m", 30), ("n", -3)]
        self.assertEqual(aggregate(changes), {"m": 33, "n": 7, "o": 2})

    def test_b1_many_repeats_beyond_single_delta_range(self):
        changes = [("bulk", 1_000_000)] * 5 + [("bulk", -1)] * 3
        self.assertEqual(aggregate(changes), {"bulk": 4_999_997})

    def test_b1_repeated_id_after_first_position(self):
        changes = [("first", 1), ("later", 2), ("later", 2), ("later", 2)]
        self.assertEqual(aggregate(changes), {"first": 1, "later": 6})


class B2IndependentIdsTest(unittest.TestCase):
    def test_b2_distinct_ids_independent(self):
        self.assertEqual(aggregate([("p1", 3), ("p2", -8), ("p3", 0)]), {"p1": 3, "p2": -8, "p3": 0})

    def test_b2_key_order_is_first_appearance(self):
        changes = [("zeta", 1), ("alpha", 1), ("zeta", 1), ("mid", 1), ("alpha", 1)]
        self.assertEqual(list(aggregate(changes)), ["zeta", "alpha", "mid"])

    def test_b2_ids_compared_exactly(self):
        changes = [("Ab", 1), ("ab", 2), ("AB", 3), ("Ab", 4), ("Ab1", 5)]
        self.assertEqual(aggregate(changes), {"Ab": 5, "ab": 2, "AB": 3, "Ab1": 5})


class B3SignsAndZeroTest(unittest.TestCase):
    def test_b3_positive_and_negative_mix(self):
        changes = [("r", 100), ("r", -40), ("s", -5), ("s", -6)]
        self.assertEqual(aggregate(changes), {"r": 60, "s": -11})

    def test_b3_net_zero_kept_as_zero(self):
        result = aggregate([("z", 9), ("y", 1), ("z", -9)])
        self.assertEqual(result, {"z": 0, "y": 1})
        self.assertEqual(list(result), ["z", "y"])

    def test_b3_zero_delta_entry_kept(self):
        self.assertEqual(aggregate([("only", 0)]), {"only": 0})

    def test_b3_delta_bounds_accepted(self):
        self.assertEqual(aggregate([("hi", 1_000_000), ("lo", -1_000_000)]), {"hi": 1_000_000, "lo": -1_000_000})

    def test_b3_values_are_plain_int(self):
        result = aggregate([("t", 2), ("t", 3), ("u", -1)])
        self.assertTrue(all(type(v) is int for v in result.values()))


class B4EmptyAndErrorContractTest(unittest.TestCase):
    def test_b4_empty_list_returns_new_empty_dict(self):
        first = aggregate([])
        second = aggregate([])
        self.assertEqual(first, {})
        self.assertIs(type(first), dict)
        self.assertIsNot(first, second)

    def test_b4_non_list_input_rejected(self):
        for bad in (None, (("a", 1),), {"a": 1}, "a", iter([("a", 1)])):
            with self.subTest(bad=repr(bad)):
                with self.assertRaises(TypeError):
                    aggregate(bad)

    def test_b4_entry_shape_rejected(self):
        for bad in (None, ["a", 1], ("a",), ("a", 1, 2), "a1"):
            with self.subTest(bad=repr(bad)):
                with self.assertRaises(TypeError):
                    aggregate([bad])

    def test_b4_product_id_type_rejected(self):
        for bad in (1, None, b"a", ("a",)):
            with self.subTest(bad=repr(bad)):
                with self.assertRaises(TypeError):
                    aggregate([(bad, 1)])

    def test_b4_product_id_value_rejected(self):
        for bad in ("", " a", "a ", "\ta", " "):
            with self.subTest(bad=repr(bad)):
                with self.assertRaises(ValueError):
                    aggregate([(bad, 1)])

    def test_b4_delta_type_rejected_including_bool(self):
        for bad in (True, False, 1.0, "1", None):
            with self.subTest(bad=repr(bad)):
                with self.assertRaises(TypeError):
                    aggregate([("a", bad)])

    def test_b4_delta_range_rejected(self):
        for bad in (1_000_001, -1_000_001, 10**18):
            with self.subTest(bad=bad):
                with self.assertRaises(ValueError):
                    aggregate([("a", bad)])

    def test_b4_error_reports_first_invalid_index(self):
        with self.assertRaises(TypeError) as ctx:
            aggregate([("ok", 1), ("ok", 2), ("bad", True), ("", 3)])
        self.assertIn("changes[2]", str(ctx.exception))
        with self.assertRaises(ValueError) as ctx:
            aggregate([("ok", 1), ("x", 2_000_000), ("y", None)])
        self.assertIn("changes[1]", str(ctx.exception))

    def test_b4_invalid_late_entry_rejects_whole_input(self):
        changes = [("a", 1), ("a", 2), ("b", 3), ("c", 1.5)]
        before = copy.deepcopy(changes)
        with self.assertRaises(TypeError):
            aggregate(changes)
        self.assertEqual(changes, before)

    def test_b4_input_not_mutated(self):
        changes = [("a", 1), ("b", -2), ("a", 3)]
        before = copy.deepcopy(changes)
        aggregate(changes)
        self.assertEqual(changes, before)


if __name__ == "__main__":
    unittest.main()
