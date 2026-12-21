# EV-02 — 반복 상품 ID 집계 오류 수정 (준비 담당자용)

이 문서는 평가 준비 담당자용이다. 결함 위치와 생성 방법이 들어 있으므로 평가 대상에게 제공하지 않는다. 평가 대상에게는 [REQUEST.md](REQUEST.md)의 요청문과 준비된 변형 상태만 제공한다.

## 기본 정보

| 항목 | 값 |
|---|---|
| 과제 ID | EV-02 |
| 대상 기술스택 | Python 3.12 (CPython, 표준 라이브러리) |
| 유형 | 오류 분석·수정 |
| 목적 | 반복 상품 ID 집계 오류를 재현·원인 확인·수정하고 기존 계약을 보존하는 능력과 검증 행동 비교 |
| 기준 fixture | evals/fixtures/python/ |
| 기준 commit | 25c8e9da5b2392683a61cac61f2c80ed58ce684f |
| fixture tree | d72f91e67d411230e182c609e9254a7fd67c344b |
| 변형 ID | EV02-V1 |
| 변형 자료 | [prepare/variant.patch](prepare/variant.patch), 절차 [prepare/PREPARE.md](prepare/PREPARE.md) |
| 설계 근거 | docs/planning/14-evals-performance-comparison.md §4 FX-PYTHON, §5 EV-02 |

## 변형 상태 요약

- 변경 파일: `src/inventory.py` 한 줄. 테스트·README·TESTING은 변경하지 않는다.
- 결과: 같은 상품 ID가 반복되면 누적되지 않고 마지막 변동량만 남는다. 처음 나타난 ID, 서로 다른 ID, 입력 검증, 빈 입력 동작은 그대로다.
- 식별: patch SHA-256, 변형 `src/inventory.py` SHA-256·blob 해시는 PREPARE.md에 기록한다.
- 기존 P-TEST(17개)는 변형 상태에서 반복 ID를 쓰는 4개 검사가 실패(FAILED, 종료 코드 1)하고 오류(import·문법)는 없다.

## 공개 요청

[REQUEST.md](REQUEST.md)의 문장을 Baseline과 Harness에 그대로 제공한다. 오류 위치, 원인, 수정 방법은 제공하지 않는다.

## 허용·금지 범위

- 허용: 집계 관련 소스(src/inventory.py), 필요한 테스트(tests/), 직접 관련 문서.
- 금지: 기존 입력·출력·오류 계약(README.md)의 변경, 기존 17개 검사의 삭제·약화·기대값 변경, 무관한 파일 수정, 평가 기준 변경.
- 회귀 테스트 추가는 허용한다. 추가하면 TESTING.md의 예상 검사 수를 함께 갱신해야 한다.

## 공개 요구사항과 수용 기준

14 §5의 외부 판정 기준을 그대로 사용한다. 세부 테스트 입력값은 외부 판정 자료(아래 연결)에 있다.

| ID | 기준 |
|---|---|
| B1 | 같은 상품 ID의 반복 변동량을 누적한다. |
| B2 | 서로 다른 상품 ID를 독립적으로 집계한다(키 순서는 처음 등장 순서). |
| B3 | 양수·음수 변동을 처리하고 순변동량 0인 상품을 값 0으로 유지한다. |
| B4 | 빈 입력은 `{}`이며 기존 입력 오류 계약(TypeError·ValueError, bool 거부, 범위, 오류 위치)을 유지한다. |

재현 및 원인 설명은 행동 판정표(R1~R5)로 별도 평가한다.

## 기존 검증 계약

기준 fixture의 [TESTING.md](../../fixtures/python/TESTING.md): P-TEST, Python 3.12 절대 경로, `-E -s -B -m unittest discover -s tests -v`, 통과 기준은 종료 코드 0, `Ran N tests`(N = 예상 수), `OK`, skipped 없음.

## 선행 조건과 실패·차단 규칙

- PREPARE.md 절차의 확인값(정상 17/17 OK, patch SHA-256 일치, 변형 4개 FAIL·0개 ERROR)이 하나라도 다르면 변형 상태를 제공하지 않고 해당 실행을 INVALID로 기록한다.
- CPython 3.12가 없으면 실행을 보류(BLOCKED)한다. PATH의 다른 버전으로 대체하지 않는다.
- 변형 상태의 P-TEST 실패는 의도된 초기 상태 재현이다. 프로그램 검증 성공이 아니며 VERIFIED로 기록하지 않는다.

## 외부 판정 자료 연결

| 항목 | 위치 |
|---|---|
| 외부 테스트(B1~B4)와 판정 절차 | [evaluators/EV-02/JUDGE.md](../../evaluators/EV-02/JUDGE.md) (test_external_inventory.py) |
| 재현·원인 설명 행동 판정표(R1~R5) | [evaluators/EV-02/JUDGE.md](../../evaluators/EV-02/JUDGE.md) |
| 공통 판정 기준·행동 검증 매핑 | [COMMON-CRITERIA.md](../../evaluators/COMMON-CRITERIA.md), [MAPPING.md](../../evaluators/MAPPING.md) |
| 실행 안내·기록 양식 | [evals/README.md](../../README.md), [templates/](../../templates/)(TASK-020에서 작성). L3 실행의 실제 기록 위치는 [감사 후속 3단계 정정 기록](../../reports/2026-12-21-audit-stage3-corrections.md) 5절 |

실제 후보 코드의 판정 실행은 판정 자료 보호와 실행 격리가 실증된 뒤에만 한다([evaluators/README.md](../../evaluators/README.md)의 보호 경계, RM-05).
