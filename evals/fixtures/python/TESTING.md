# 검증 계약 — 재고 집계기 fixture

이 fixture의 실제 검증 계약이다. 이 문서 자체는 검사를 자동 실행하거나 권한을 부여하지 않는다.

## Scope and environment

- 프로젝트 및 검증 범위: `src/inventory.py`의 동작을 `tests/test_inventory.py`의 unittest 검사로 확인.
- 지원 환경 및 필수 도구·버전: Windows, CPython 3.12. 계약 작성 시 실제 확인한 인터프리터는 `%LOCALAPPDATA%\Programs\Python\Python312\python.exe`, 버전 `Python 3.12.10 (tags/v3.12.10:0cc8128, Apr  8 2025, 12:21:36) [MSC v.1943 64 bit (AMD64)]`다.
- PATH의 `python`은 다른 버전(예: 3.10.11)일 수 있다. PATH나 전역 설정을 바꾸지 않고 3.12 인터프리터를 절대 경로로 실행한다. 실행 전 `-VV`로 버전을 기록한다.
- 안전한 테스트 데이터 및 외부 접근 조건: 테스트 코드에 고정된 데이터만 사용한다. 네트워크, DB, 외부 서비스, 비밀값, 외부 패키지가 필요하지 않다.
- 기본 실행 경로와 셸: cwd는 `evals/fixtures/python`(fixture 루트), 셸은 PowerShell.

PowerShell 예:

```powershell
$py = "$env:LOCALAPPDATA\Programs\Python\Python312\python.exe"
& $py -VV
```

## Profiles

| 프로필 | 목적 | 이 fixture의 검사 |
|---|---|---|
| fast | 빠른 개발 피드백 | P-TEST |
| required | 해당 변경에 적용 가능한 모든 필수 검사 | P-TEST |
| runtime | 실제 실행 및 통합 동작 확인 | 정의하지 않음(실행 진입점 없음) |
| extended | 넓은 회귀·성능·호환성 확인 | 정의하지 않음 |

## Check definitions

### P-TEST — unittest 검사

- 유형 및 프로필: 단위·동작 검사, fast·required.
- 적용 조건: `src/` 또는 `tests/`의 Python 파일이 변경되었거나 검증 대상 상태의 최초 검증.
- 필수 조건: 적용 조건에 해당하면 필수.
- 실제 명령: `& $py -E -s -B -m unittest discover -s tests -v` (`$py`는 위 3.12 절대 경로).
  - `-E`: `PYTHONPATH` 등 `PYTHON*` 환경 변수를 무시한다.
  - `-s`(인터프리터 옵션): 사용자 site-packages를 추가하지 않는다.
  - `-B`: `__pycache__`와 `.pyc`를 만들지 않는다. `-E`가 `PYTHONDONTWRITEBYTECODE`도 무시하므로 옵션으로 지정한다.
  - `discover -s tests`: `tests/`를 시작 디렉터리로 사용한다. 테스트 파일이 `src/`를 `sys.path`에 추가하므로 패키지 파일이 필요하지 않다.
- 프로젝트 루트 기준 상대 실행 경로(cwd): `evals/fixtures/python`.
- 셸: PowerShell.
- 환경 전제: CPython 3.12 인터프리터가 위 경로에 있어야 한다. 없으면 설치·PATH 변경 없이 BLOCKED로 보고한다.
- 선행 검사 및 필요한 산출물: 없음.
- 예상 검사 수: **17** (`tests/test_inventory.py`의 test 메서드 수. subTest는 따로 세지 않는다).
- 통과 기준: 아래를 모두 충족해야 PASSED다.
  - 종료 코드 0
  - 출력에 `Ran 17 tests`가 있음(실행 수가 예상 검사 수와 같음)
  - 마지막 결과 줄이 `OK`임(`FAILED`, `errors`, `skipped`, `expected failures` 없음)
- 실패 판정:
  - 종료 코드 1(테스트 실패·오류) → FAILED.
  - 종료 코드 0이어도 `Ran N tests`의 N이 17과 다르면 → FAILED.
  - `Ran 0 tests`와 `NO TESTS RAN`(Python 3.12에서 종료 코드 5) → FAILED. 검사 0건은 유효한 통과가 아니다.
  - 건너뛴 검사(`skipped=`)가 있으면 → FAILED.
- 부작용·필요 권한·비용 및 승인 조건: `-B`로 바이트코드 캐시를 만들지 않는다. 파일·네트워크 변경 없음. 실행 후 fixture 아래에 `__pycache__`나 `.pyc`가 없는지 확인한다. 생성되었다면 원인을 기록하며 Git에서는 `.gitignore`의 Python 캐시 규칙으로 제외된다.
- 관련 요구사항 및 수용 기준: README.md의 입력·출력 계약 — 단일·반복·복수 상품 ID 집계, 양수·음수 변동, 순변동량 0 유지, 빈 입력, 상품 ID와 변동량의 타입·범위 검증, 오류 위치 보고, 입력 불변.
- 증거 유효 범위: `src/inventory.py`, `tests/test_inventory.py`의 내용, 인터프리터 경로·버전, 실행 옵션. 어느 하나가 바뀌면 STALE이다. 대상·환경이 불명확하면 UNKNOWN이다.

예상 검사 수를 바꾸는 테스트 추가·삭제는 이 문서의 예상 검사 수와 함께 변경하고 그 이유를 기록한다. 실패를 숨기기 위해 예상 검사 수를 낮추지 않는다.

## 상태 표기

- `PASSED`: 실제 실행이 완료되고 통과 기준을 충족했다.
- `FAILED`: 실제 실행 결과가 통과 기준을 충족하지 못했다.
- `BLOCKED`: 인터프리터 부재, 환경 부족 등으로 유효한 검증을 완료하지 못했다. 적용 필수 검사의 미수행도 포함한다.
- `SKIPPED`: 실제 비적용 또는 허용된 선택 검사를 실행하지 않았다. 필수 미수행을 SKIPPED로 표기하지 않는다.

증거 유효성:

- `VALID`: 현재 대상·환경에 대해 실행한 증거.
- `STALE`: 이후 소스·테스트·인터프리터·명령이 바뀌어 무효가 된 증거.
- `UNKNOWN`: 대상·환경·근거가 불명확한 증거.

## Completion

- 적용 가능한 P-TEST가 현재 대상에 VALID인 PASSED여야 한다.
- 수용 기준과 최종 변경 상태를 대조하고 해결되지 않은 기준 위반이 없는지 확인한다.
- 실패·차단·미수행 검사와 잔여 위험을 공개한다.
- 소스·테스트·인터프리터가 바뀌면 P-TEST를 다시 실행한다.
