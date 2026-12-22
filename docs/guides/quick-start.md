# Quick Start — 수동 적용

## 1. 적용 전 확인: 현재 제한과 지원 범위

적용을 결정하기 전에 다음을 먼저 확인한다.

- **적용·복구 안전 기준은 현재 FAIL이고 MVP 전체 검증은 미완료다.** 기존 프로젝트 원본에 전체 구성을 일괄 적용하는 것은 권장하지 않는다. Git으로 관리되는 작은 프로젝트나 분리된 복사본에서 필요한 구성만 골라 시작한다. 실제 사용자 운영 프로젝트에는 적용한 적이 없다.
- **자동 설치·복원·삭제는 없다.** 복구 명령은 상태·차이·후보만 보여 주고 실제 복원·제거는 사용자가 직접 한다. 쓰기 중 장애가 나면 일부만 바뀐 파일이 남을 수 있다.
- **파일별 승인·백업·변경 전 JOURNAL·적용 후 INSTALLATION과 새 세션 확인이 필요하다.** 로컬 기록 위치를 쓰려면 `.ai-dev-kit/local/.gitignore`(`*` 한 줄)를 사용자가 먼저 만든다. 만들 수 없으면 승인된 프로젝트 밖 백업 위치를 쓰거나 적용하지 않는다.
- **실증 환경은 하나다.** Windows 11, Windows PowerShell 5.1, Codex CLI 0.162.1(Windows 샌드박스 MXC), Git for Windows 2.51.2다. 다른 환경은 검증하지 않았다(2절).
- **과거 pilot과 비교 실험은 현재 버전의 검증이 아니다.** 무엇을 어느 버전에서 확인했는지는 11절에 있다.

파일을 적용하지 않고 [검증 계약 양식](../../core/templates/project/TESTING.md) 등을 참고 자료로만 쓸 수도 있다. 항목별 판정과 미검증 원인의 기준 문서는 [요구사항 추적표](../mvp-traceability.md)이고, 사용 가능 범위와 주의 사항은 [MVP 최종 판정](../mvp-assessment.md) 9절에 있다.

현재 제공하는 원본은 다음과 같다.

- [공통 원칙](../../core/guidelines/principles.md)
- [배포용 AGENTS](../../adapters/codex/templates/AGENTS.md)
- 네 핵심 Skill: plan-change·debug-failure·verify-change·review-change
- 프로젝트 문서 템플릿: INDEX·REQUIREMENTS·ARCHITECTURE·DECISIONS·DEVELOPMENT·TESTING
- 기록 템플릿: HANDOFF·VERIFICATION·INSTALLATION·JOURNAL

필요한 구성만 선택하고 같은 역할의 기존 문서를 우선 재사용한다. 모든 Skill·템플릿의 일괄 설치나 생성을 강제하지 않는다.

이 문서는 선택 적용과 확인 절차를 안내한다. Codex 전용 발견·제한과 기존 최소 검증 범위는 [Adapter 안내](../../adapters/codex/README.md)를 참조한다.

| 상황 | 가이드 |
|---|---|
| 새 프로젝트에 적용 | [신규 프로젝트 적용](apply-new-project.md) |
| 기존 지침·문서·Skill이 있는 프로젝트, 재적용·수동 업데이트 | [기존 프로젝트 적용](apply-existing-project.md) |
| 중단·부분 실패, 롤백, 제거 | [복구](recovery.md) |
| 적용 기록과 작업 저널 양식 | [INSTALLATION](../../core/templates/records/INSTALLATION.md), [JOURNAL](../../core/templates/records/JOURNAL.md) |
| 실제 평가 실행 | [평가 안내](../../evals/README.md) |

아래 2~10절은 세 가이드에 공통인 흐름의 요약이다. 명령과 상황별 판단은 각 가이드에 있다.

## 2. 준비 사항

실증 지원 환경은 1절과 같다. 실제 OS·셸·Git·Codex 버전과 명령 실행, 대상 경로·권한을 확인한다. PowerShell 7, 다른 Codex 클라이언트, Linux·macOS·WSL은 검증하지 않았으며 호환성을 보장하지 않는다. 공통 Markdown 적용 자체에 평가용 Java·Python을 요구하지 않는다.

추가 유료 지출은 기본 0원이다. 사용량과 과금 조건을 확인할 수 없으면 세션 실행을 보류한다. 인증 정보나 전체 설정·환경 변수를 수집하지 않는다.

## 3. 원본 버전 선택

검토한 원본의 전체 Git commit SHA를 고정하고 선택 파일이 그 버전과 일치하는지 확인한다. 최신 main 자동 적용·업데이트나 미커밋 원본 배포를 하지 않는다. 실제 적용 직전 원본과 대상 상태를 다시 확인한다.

## 4. 대상 프로젝트 탐색

Git 루트·branch·HEAD·staged/unstaged/미추적 변경, 유효 AGENTS·override·Skills·기존 문서·검증 명령·Git 제외 규칙을 확인한다. 링크·junction과 경로 경계가 불명확하면 관련 변경을 차단한다.

신규 프로젝트도 기존 파일을 확인하고 필요한 구성만 만든다. 기존 프로젝트는 현재 지침·문서를 우선 재사용한다. README가 문서 지도 역할을 충족하면 별도 INDEX를 강제하지 않는다. 기존 파일을 자동 덮어쓰기·병합하거나 디렉터리 전체를 이동하지 않는다.

## 5. 적용 미리보기 및 승인

원본 전체 SHA, 대상과 허용 경로, 파일별 원본·대상·예상 diff·복구 방법을 제시한다. 작업 유형은 CREATE/MERGE/REUSE/SKIP/CONFLICT로 구분한다. 충돌은 합의 전 적용하지 않는다.

승인 대상은 자리표시자 치환·최소 병합까지 마친 파일별 적용 후보와 그 SHA-256이다. 적용은 승인한 후보에서 한 번 읽은 바이트를 그대로 쓰며, 그 바이트나 대상이 승인 때와 다르면 아무것도 쓰지 않고 멈춘다. 쓰는 동안에는 대상 파일을 배타적으로 열어 다른 프로그램의 쓰기를 막지만, 쓰기가 끝난 뒤의 다른 프로그램 변경까지 막지는 않는다. 사용자 승인 뒤 적용 직전 상태를 재확인한다. 승인 이후 사용자 변경이 있으면 해당 계획을 다시 검토한다. 이 가이드를 읽는 것만으로 적용·평가·commit·push가 승인되는 것은 아니다.

## 6. 백업과 적용 기록

공유 적용 기록은 [INSTALLATION 원본 양식](../../core/templates/records/INSTALLATION.md), 로컬 작업 기록은 [JOURNAL 원본 양식과 운영 기준](../../core/templates/records/JOURNAL.md)을 사용한다. 기준은 [15단계 §5~7](../planning/15-installation-update-rollback.md)이다. 명령 단위 절차는 [신규 프로젝트 적용](apply-new-project.md) [N5], [N6]과 [기존 프로젝트 적용](apply-existing-project.md) [E3]에 있다.

- 변경 전에 JOURNAL에 operation ID·원본 SHA·대상 초기 상태와 HEAD·승인 범위·파일별 작업·오류와 재개/복구 단계를 기록한다.
- 기존 관리 파일은 바이트·인코딩·줄바꿈을 보존해 백업하고 실제 읽기·식별 근거를 확인한다. 새 파일은 적용 전 ABSENT로 기록한다. Git HEAD만으로 미커밋·미추적 파일의 복구를 보장하지 않는다.
- 사본은 `before/<대상 상대 경로>.adkcopy`, `applied/<대상 상대 경로>.adkcopy`처럼 대상 경로를 그대로 따라 두고, 이미 있는 사본 위치에는 쓰지 않는다. JOURNAL과 이번에 쓸 모든 사본 경로의 Git 제외와 추적 여부를 먼저 확인한다. 기본 위치는 `.ai-dev-kit/local/.gitignore`(`*`)로 스스로 제외된다.
- 파일 작업은 원본의 [파일 처리 함수](../../scripts/adk-file-ops.ps1)로만 한다. 하드 링크·링크·짧은 이름 별칭 경로의 파일은 바꾸지 않는다.
- 기본 백업 후보는 `.ai-dev-kit/local/backups/<operation-id>/`다. 안전한 Git 제외가 아직 없으면 승인된 프로젝트 외부 로컬 위치를 먼저 사용한다. 제외 설정 자체의 변경 전 상태도 그 위치에 보호한다.
- 적용 후 식별 근거와 CREATED/MERGED/REUSED 소유권을 기록한다. `.ai-dev-kit/INSTALLATION.md` 자체도 관리·복구 대상에 포함한다. `.gitignore`는 이 버전에서 예외 없이 자동으로 만들거나 바꾸지 않는다.
- 공유 INSTALLATION에는 상대 경로·전체 원본 SHA·선택 구성·승인·실제 상태·검증과 복구 제한만 남긴다. 절대 홈 경로·백업 원문·비밀값·원시 로그는 넣지 않는다.

백업이 없거나 비밀값을 안전하게 보호할 수 없으면 변경을 보류한다. 정식 양식 미구현을 이유로 기록·백업을 생략하지 않는다.

## 7. 원본 선택 및 수동 적용 후보

| 선택 원본 | 기본 대상 | 적용 방법 |
|---|---|---|
| `core/guidelines/principles.md` | `.ai-dev-kit/principles.md` | 고정 버전 복사, 기존 내용 충돌 확인 |
| `adapters/codex/templates/AGENTS.md` | 유효 `AGENTS.md` | 신규 생성 또는 승인된 최소 병합 |
| `core/templates/project/INDEX.md` | `docs/INDEX.md` 또는 기존 색인 | 역할이 없을 때만 선택 적용 |
| `core/skills/<skill>/SKILL.md` | `.agents/skills/<skill>/SKILL.md` | 네 원본 중 필요한 Skill만 선택, 고정 버전·이름 충돌·설치 권한 확인 |
| `core/templates/project/REQUIREMENTS.md`, `ARCHITECTURE.md`, `DECISIONS.md`, `DEVELOPMENT.md`, `TESTING.md` | `docs/`의 해당 문서 또는 같은 역할의 기존 문서·섹션 | 기존 원본 재사용 우선, 필요할 때만 실제 값으로 작성 |
| `core/templates/records/HANDOFF.md` | `.ai-dev-kit/local/HANDOFF.md` 또는 기존 인계 위치 | 중단·재개가 필요하고 쓰기가 승인된 경우만 사용 |
| `core/templates/records/VERIFICATION.md` | `.ai-dev-kit/local/verification/`의 작업별 기록 또는 기존 증거 위치 | 필요한 실제 검사 증거만 기록 |
| `core/templates/records/INSTALLATION.md` | `.ai-dev-kit/INSTALLATION.md` | 적용 작업마다 필수, 공유 가능한 기록(비밀값·절대 경로·백업 원문 제외) |
| `core/templates/records/JOURNAL.md` | `.ai-dev-kit/local/backups/<operation-id>/JOURNAL.md` 또는 승인된 외부 보호 위치 | 파일 변경 전에 작성, 로컬 전용 |
| 필요한 로컬 제외 규칙 | `.ai-dev-kit/local/.gitignore` | 사용자가 적용 전에 `*` 한 줄로 직접 만든다. 없으면 프로젝트 밖 백업 위치를 쓰거나 BLOCKED. 루트 `.gitignore` 변경은 필요 없으며, 바꾸려면 차이를 보고 사용자가 직접 |

원본의 자체 개발용 루트 AGENTS.md, 설계 문서 전체, `.gitignore`·`.gitattributes` 전체를 대상에 복사하지 않는다. 공유할 공통 원칙·설치 기록까지 제외하도록 `.ai-dev-kit/` 전체를 무시하지 않는다. 제외 규칙은 보안 경계가 아니며 이미 추적 중인 파일에는 소급 적용되지 않는다.

각 파일을 적용한 뒤 JOURNAL에 실제 반영 여부·내용 식별·오류를 갱신한다. 부분 실패 시 추가 변경을 멈추고 실제 상태와 기록을 대조한다.

## 8. 템플릿 값 설정

목적·기술스택·제약·문서 경로·검증 계약·프로젝트 규칙을 실제 값으로 설정한다. 기존 문서의 관련 섹션도 사용할 수 있다. 공통 원칙 참조 경로를 바꾸면 진입 지침도 일치시킨다.

없는 문서는 항목을 제거하거나 확인 방법과 미확인 상태를 표시한다. 실제 검사 계약·명령이 없으면 확인 가능한 기존 명령을 찾아 합의하고 미확인 검사를 통과로 보고하지 않는다. 미구현 Skills를 설치됐다고 표현하지 않는다.

## 9. 새 Codex 세션에서 확인

먼저 실제 파일·참조 경로·자리표시자 해소·Git 제외·보호 대상 전후 상태를 확인한다. 파일 적용만 끝났다면 APPLIED_UNVERIFIED로 기록한다.

별도 승인된 새 세션을 대상 Git 루트에서 시작해 유효 지침 발견, 공통 원칙 참조, 필요한 문서 지도 활용, 승인 밖 파일 변경 여부를 확인한다. 처음에는 읽기 중심의 무해한 요청을 사용한다. 현재 세션의 직접 읽기와 새 세션의 자동 발견을 구분하고 자체 주장 외 관찰 근거를 남긴다.

세션 전 실제 read-only 권한·승인 정책·외부 연결·모델과 추론·10분 중단 방법·로컬 로그와 사용량 조건을 확인한다. 초기화 경고나 제약을 전체 접근 허용으로 해결하지 않는다. 안전한 조건을 확보하지 못하면 사용자 직접 실행을 안내하고 관련 평가는 차단한다.

최소 로딩만 확인한 결과를 전체 INSTALLED 또는 MVP 검증 완료로 기록하지 않는다. [18단계 CR-03·CR-04·CR-10](../planning/18-design-consistency-review.md)에 따라 미검증 행동·복구·권한·격리는 별도로 남긴다.

## 10. 실패 및 복구

지침·공통 파일 누락, 충돌, 권한 실패, 부분 적용은 성공으로 처리하지 않는다. 기존 상태·승인 적용 직후 상태·현재 상태를 비교해 하네스 변경만 복구한다. 사용자 후속 수정은 자동 제거하지 않는다.

이 버전의 복구 가이드 명령은 파일을 자동으로 되돌리거나 지우지 않는다. 상태 확인, 검증된 백업과의 차이, 제거·복원 후보와 근거만 보여 주고 실제 처리는 사용자가 판단한다. 새 파일은 적용 후 수정 여부·파일 식별·참조를 확인한 뒤 사용자가 직접 제거한다. 기존 병합 파일은 검증된 백업과 3자 비교로 복구 후보를 만든다. 기록·백업·식별 근거가 부족하면 변경 전 상태나 충돌로 단정하지 않고 UNKNOWN과 부족한 근거를 보고하며 자동 복구를 차단한다. 근거가 모두 있는데 현재가 기록과 다르면 CONFLICT다. reset·clean·전체 덮어쓰기를 기본 복구로 사용하지 않는다.

백업·JOURNAL은 복구 검증 전에 삭제하지 않는다. 로컬 자료가 남은 상태에서 제외 규칙을 지우지 않으며 보존·정리는 별도 승인으로 결정한다. 실제 권한·신뢰 경계는 [16단계 보안 정책](../planning/16-security-permissions.md)을 따른다. 중단 확인, 롤백, 제거의 파일별 절차는 [복구 가이드](recovery.md)를 따른다.

## 11. 검증한 버전과 범위

판정과 수치는 여기에 옮겨 적지 않는다. 기준은 [요구사항 추적표](../mvp-traceability.md)(집계 2절, 적용·복구 이력 8.1절, 미검증 원인 9절)와 [MVP 최종 판정](../mvp-assessment.md)이다.

| 대상 | 확인한 것 | 현재 버전에 대한 의미 |
|---|---|---|
| 이전 버전의 가이드 | Java·Python pilot에 신규 적용, pilot 복사본에서 기존·반복 적용과 부분 실패·복구·제거(비AI) | 이후 독립 감사에서 가이드 결함이 확인돼 적용·복구 절차가 바뀌었다. 현재 가이드의 근거로 쓰지 않는다 |
| 현재 제한된 적용·복구 가이드와 파일 처리 스크립트(`c6ae9a2`부터) | 합성 프로젝트에서 비AI 자체 검증과 제한된 범위의 독립 확인 | pilot 복사본과 실제 프로젝트에는 다시 적용하지 않았다. 안전 기준은 FAIL이다 |
| 비교 실험 시점(공개본 대응 커밋 `f2ceebf`)까지의 진입 지침·공통 원칙·Skill | 행동 세션과 Baseline/Harness 비교([비교 보고서](../../evals/reports/2026-12-20-baseline-vs-harness.md), [정정 기록](../../evals/reports/2026-12-21-audit-stage3-corrections.md)) | 이후 중복 문구와 보고 형식을 정리했다. 정리한 문구는 정적으로만 확인했으며 AI 행동과 토큰·시간 영향은 미검증이다 |

실제 적용된 모델·추론 값은 관측하지 못해 UNKNOWN이고, 비용과 Skill 발동률은 측정하지 않았다(N/M). 실제 v2.1 외부 평가 실행은 코드에서 BLOCKED다.

**보존하는 기록:**
- 최초 신규 적용 검증(TASK-023)은 Codex가 평가 중 사용자 전역 설정에 trust 항목을 써서 보호 기준 FAILED로 남아 있다. 이후 평가 전용 CODEX_HOME을 쓰면서 재발하지 않은 근거는 따로 기록한다.
- 직접 Codex를 쓸 때도 프로젝트 trust 기록 등 플랫폼의 전역 설정 동작이 있을 수 있으니, 보호가 필요하면 별도 CODEX_HOME 사용을 검토한다.

가이드가 있다는 것만으로 전체 하네스가 동작한다고 주장하지 않는다. 적용·새 세션 실행·후속 구현은 각각 승인 범위를 확인한다.
