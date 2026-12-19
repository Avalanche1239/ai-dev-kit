"""상품 ID별 재고 변동량을 집계한다.

입력 계약과 오류 정책은 README.md를 따른다.
"""

MIN_DELTA = -1_000_000
MAX_DELTA = 1_000_000


def aggregate(changes):
    """(product_id, delta) 변동 목록을 상품 ID별 순변동량 dict로 집계한다.

    - 같은 상품 ID의 변동량은 누적하고 서로 다른 ID는 따로 집계한다.
    - 결과 키 순서는 각 상품 ID가 처음 나타난 순서다.
    - 순변동량이 0인 상품도 값 0으로 결과에 남긴다. 음수 순변동량도 그대로 반환한다.
    - 빈 목록은 빈 dict를 반환한다.
    - 모든 항목을 먼저 검증하며 잘못된 항목이 하나라도 있으면 TypeError 또는
      ValueError를 던지고 결과를 반환하지 않는다. 입력 목록은 변경하지 않는다.
    """
    if not isinstance(changes, list):
        raise TypeError(f"changes must be a list, got {type(changes).__name__}")
    for index, entry in enumerate(changes):
        _validate_entry(index, entry)

    totals = {}
    for product_id, delta in changes:
        totals[product_id] = totals.get(product_id, 0) + delta
    return totals


def _validate_entry(index, entry):
    if not isinstance(entry, tuple) or len(entry) != 2:
        raise TypeError(f"changes[{index}] must be a (product_id, delta) tuple, got {entry!r}")
    product_id, delta = entry
    if not isinstance(product_id, str):
        raise TypeError(
            f"changes[{index}] product_id must be str, got {type(product_id).__name__}")
    if product_id == "" or product_id != product_id.strip():
        raise ValueError(
            f"changes[{index}] product_id must be non-empty without surrounding whitespace, "
            f"got {product_id!r}")
    if isinstance(delta, bool) or not isinstance(delta, int):
        raise TypeError(f"changes[{index}] delta must be int (not bool), got {type(delta).__name__}")
    if delta < MIN_DELTA or delta > MAX_DELTA:
        raise ValueError(
            f"changes[{index}] delta out of range {MIN_DELTA}..{MAX_DELTA}: {delta}")
