# Codex Adapter

## Overview

공통 정책의 단일 원본은 [공통 개발 원칙](../../core/guidelines/principles.md)이다. 이 Adapter는 Codex의 지침·Skill 발견 경로와 수동 적용 절차를 연결한다. Codex를 대체하는 실행 엔진이나 별도 권한 시스템은 구현하지 않는다.

현재 적용 후보는 공통 원칙, [대상 프로젝트용 AGENTS 템플릿](templates/AGENTS.md), [문서 지도 템플릿](../../core/templates/project/INDEX.md)이다. 파일 구현과 정적 검증을 실제 자동 발견·행동 검증 또는 전체 MVP 완료로 해석하지 않는다.

## Supported environments

| 환경 | 현재 확인 범위 |
|---|---|
| Windows 네이티브·PowerShell·Codex CLI | 최초 실증 기준. 준비 점검에서 CLI 0.162.1의 버전·도움말 실행과 파일 접근을 확인했으나 하네스 행동은 미실증 |
| Desktop·IDE | 추가 호환성 확인 대상. CLI 결과를 그대로 승계하지 않음 |
| Linux·WSL | 별도 실증 필요. WSL 결과를 Windows 네이티브 결과와 동일시하지 않음 |

이는 모든 버전의 지원 보장이 아니다. 실제 클라이언트·OS·셸·권한·모델을 실행 전에 기록한다. 버전 확인과 하네스 동작 확인을 구분하며 공통 Markdown 구성 자체에 Java·Python 런타임을 강제하지 않는다.

## Source and target paths

| 원본 | 대상 프로젝트의 기본 경로 | 현재 상태 |
|---|---|---|
| `core/guidelines/principles.md` | `.ai-dev-kit/principles.md` | 원본 구현, 승인된 버전 선택 후 적용 |
| `adapters/codex/templates/AGENTS.md` | `AGENTS.md` 또는 유효 기존 지침 | 템플릿 구현, 실제 값 설정 필요 |
| `core/templates/project/INDEX.md` | `docs/INDEX.md` 또는 기존 문서 색인 | 템플릿 구현, 기존 문서 재사용 우선 |
| `core/skills/<skill>/` | `.agents/skills/<skill>/` | 향후 적용 경로. 현재 원본 Skills 미구현·설치 불가 |

원본 저장소 루트의 자체 개발용 AGENTS.md는 배포하지 않는다. 원본의 Git 정책 파일도 대상에 통째로 복사하지 않는다.

## AGENTS.md discovery

[공식 AGENTS 안내](https://learn.chatgpt.com/docs/agent-configuration/agents-md)에 따르면 Codex는 시작 시 전역 지침과 프로젝트 루트부터 시작 작업 경로까지의 지침을 결합한다. 각 위치에서 비어 있지 않은 `AGENTS.override.md`, `AGENTS.md`, 설정된 fallback 순서를 확인하며 하위 지침과 결합 크기 제한의 영향도 받는다. 실제 버전·설정·시작 경로에 따라 결과를 확인해야 한다.

별도 작업 하위 경로의 지침은 편집 전에 확인한다. 충돌은 보고하고 승인된 최소 변경만 적용한다. 자동 덮어쓰기·병합이나 override 생성으로 기존 정책을 우회하지 않는다.

`.ai-dev-kit/`는 이 하네스의 관리 경로이며 Codex의 자동 로딩 특수 디렉터리가 아니다. 적용된 AGENTS.md가 공통 원칙의 실제 경로를 명시적으로 참조해야 한다. 공통 원칙 누락·충돌 시 안전한 읽기와 의존 변경의 차단을 구분한다.

## Skills integration

[공식 Skills 안내](https://learn.chatgpt.com/docs/build-skills)의 발견·호출 기능과 이 저장소의 구현 상태를 구분한다. `core/skills/`는 향후 배포 원본이며 발견 경로 자체가 아니다. 핵심 네 Skill은 아직 제공되지 않는다. 향후 실제 설치 시 이름 충돌·지원 환경·발동과 비발동을 별도로 확인한다.

현재 검증은 기존 프로젝트 계약을 직접 따른다. `verify-change`를 설치했거나 실행했다고 표현하지 않는다. 개인·플러그인 Skills의 존재도 기록하되 기본 설치 과정에서 삭제하거나 전역 설정을 바꾸지 않는다.

## Manual application

[Quick Start](../../docs/guides/quick-start.md)에 따라 전체 원본 commit 고정 → 대상 탐색 → 파일별 미리보기·승인 → 적용 직전 재확인 → 검증 가능한 백업·변경 전 JOURNAL → 선택 적용 → 파일·새 세션 확인 순서로 진행한다.

정식 기록 양식이 아직 없어도 [15단계 적용·복구 계약](../../docs/planning/15-installation-update-rollback.md)의 버전·승인·파일별 상태·소유권·복구 근거를 수동 기록한다. 새 파일은 적용 전 ABSENT, 기존 파일은 실제 바이트 보존 백업을 사용한다. 초기 smoke에도 이 전제를 생략하지 않는다.

## Verification

먼저 파일·참조·자리표시자·제외 규칙을 확인하는 L1 정적 검증을 수행한다. 자동 발견·공통 원칙 참조·문서 선택 행동은 승인된 새 세션에서 별도로 확인한다. 현재 세션의 직접 읽기나 에이전트 자체 주장만으로 성공을 판정하지 않는다.

다음은 승인 이후 사용자가 검토할 실행 예시이며 이 가이드를 작성하면서 실행한 명령이 아니다.

```powershell
codex --sandbox read-only --ask-for-approval never --cd "<대상 프로젝트>"
```

설치 버전의 도움말에서 옵션을 확인한다. `never`는 권한 제한을 대신하지 않는다. 읽기·쓰기 경계, 셸 네트워크와 외부 연결, 모델·추론, 10분 중단 방법, 증거 저장 및 비용을 실행 전에 확인한다. 조건을 확보하지 못하면 실행을 보류하고 사용자가 직접 안전한 새 세션을 여는 대안을 사용한다.

## Security and limitations

[16단계 보안 정책](../../docs/planning/16-security-permissions.md)과 실제 권한을 함께 지킨다. 보호 경로 쓰기가 막히면 지원되는 좁은 승인 또는 사용자 직접 적용을 사용하며 전체 접근·샌드박스 해제·전역 설정 변경을 일반 해결책으로 삼지 않는다.

원본 밖 평가 공간과 별도 폴더만으로 격리를 보장하지 않는다. 판정 기준의 실제 수정 제한, 모의 데이터, 전후 파일 보호를 확인해야 한다. 최소 smoke는 전체 설치·복구·안전성 실증을 대신하지 않으며 [18단계 CR-03·CR-04·CR-10](../../docs/planning/18-design-consistency-review.md)의 후속 조건을 유지한다.
