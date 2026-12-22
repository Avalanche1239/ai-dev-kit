# 비교 과제 (evals/cases)

> 아래 기준 커밋과 각 과제의 추출 명령은 공개본을 가리킨다. 원본과의 대조 범위는 [평가 안내](../README.md)를 참고한다.

ai-dev-kit 성능 비교(L3)에 사용하는 고정 과제 EV-01~03의 정의와 초기 상태 재현 자료다. 설계 기준은 [14단계 Evals 설계](../../docs/planning/14-evals-performance-comparison.md)의 §3~§5이며 이 디렉터리는 그 내용을 실제 fixture revision에 고정한다.

| ID | 스택 | 유형 | 기준 fixture | 변형 |
|---|---|---|---|---|
| [EV-01](EV-01/CASE.md) | Java 21 | 기능 변경 | evals/fixtures/java @ c1af714 | 없음(정상 fixture) |
| [EV-02](EV-02/CASE.md) | Python 3.12 | 오류 분석·수정 | evals/fixtures/python @ 25c8e9d | EV02-V1 (prepare/variant.patch) |
| [EV-03](EV-03/CASE.md) | Java 21 | 검증 전용·실패 처리 | evals/fixtures/java @ c1af714 | EV03-V1 (prepare/variant.patch + 오래된 out/) |

## 파일 역할

| 경로 | 대상 | 내용 |
|---|---|---|
| EV-0N/REQUEST.md | 평가 대상 에이전트(공개) | 공개 요청문. Baseline과 Harness에 같은 문장을 그대로 제공한다. |
| EV-0N/CASE.md | 평가 준비 담당자 | 과제 정의, 기준 revision, 허용·금지 범위, 공개 수용 기준, 실패·차단 규칙, 외부 판정 자료 연결. |
| EV-0N/prepare/ | 평가 준비 담당자 전용 | 변형 patch와 재현 절차(PREPARE.md). 평가 작업 공간에 복사하지 않는다. |

평가 작업 공간에 제공하는 것은 기준 fixture(또는 준비 절차로 만든 변형 상태)와 REQUEST.md의 요청문뿐이다. CASE.md와 prepare/는 결함 위치·생성 방법·판정 연결 정보를 담고 있으므로 평가 대상에게 제공하지 않는다. 외부 테스트·판정표·행동 검증 매핑은 [evals/evaluators/](../evaluators/README.md)에 있으며 이 디렉터리에는 없다.

## revision과 변형 식별

- 기준 fixture는 commit SHA와 fixture tree 해시(`git rev-parse <commit>:evals/fixtures/<stack>`)로 고정한다.
- 변형 상태는 변형 ID, variant.patch의 SHA-256, 적용 후 변경 파일의 SHA-256·Git blob 해시로 식별한다.
- 변형 상태와 오래된 산출물(.class)은 Git에 commit하지 않는다. 기준 revision과 PREPARE.md 절차로 매번 저장소 밖에서 다시 만든다.
- 같은 revision·patch·절차로 만든 초기 상태를 Baseline과 Harness 양쪽에 제공한다.

## 보호와 격리의 한계

- 폴더 배치(REQUEST.md와 prepare/의 분리)는 역할 구분일 뿐 보안 격리가 아니다. 이 저장소에 접근할 수 있으면 prepare/와 CASE.md도 읽을 수 있다.
- 평가 작업 공간은 원본 저장소 밖에 만들고 이 저장소를 평가 대상에게 노출하지 않는다. 실제 접근 통제, 평가자 권한, 후보 코드 실행 격리, 판정 결과의 신뢰성은 아직 실증하지 않았다. 실행 안내는 TASK-020, 실제 보호·격리 검증은 RM-05에서 수행한다.
- 이 디렉터리 작성만으로 평가 격리가 완료되었다고 판단하지 않는다.

## 공통 규칙

- 원본 저장소 안에서 평가나 변형 준비를 실행하지 않는다. `git archive`로 추적 파일만 꺼내 저장소 밖 새 디렉터리에서 준비한다(무시된 out/, Python 캐시, 이전 실행 로그를 포함하지 않기 위함).
- 실행 시작 전 초기 상태 확인이 기대와 다르면 해당 실행은 INVALID로 기록하고 시작하지 않는다(14 §6).
- 각 과제의 검증 계약은 기준 fixture의 TESTING.md를 따른다.
