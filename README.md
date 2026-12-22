# ai-dev-kit

Codex가 프로젝트의 요구사항을 찾고, 변경에 필요한 검사를 실행하고, 그 결과를 근거와 함께 보고하도록 돕는 Markdown 지침과 작업 절차 모음입니다. 개인 개발자가 여러 프로젝트에서 필요한 구성만 골라 쓸 수 있습니다.

**2026-12-22 기준 · MVP 전체 검증 미완료 · 적용·복구 안전 기준 FAIL**

기존 프로젝트 원본에 전체 구성을 일괄 적용하지 않는 것을 권장합니다. 파일을 설치하지 않고 [검증 계약 양식](core/templates/project/TESTING.md)을 참고하는 방법부터 시작할 수 있습니다. 파일을 적용하려면 [Quick Start의 현재 제한](docs/guides/quick-start.md)을 먼저 확인하세요.

## 개발 배경

빌드가 실패했는데 이전 실행의 산출물이 남아 있다면, 그 파일로 테스트를 통과해도 지금 수정한 코드가 동작하는지는 알 수 없습니다. 다른 세션에서 작업을 이어받을 때도 마찬가지입니다. 이전에 무엇을 검사했는지, 그 뒤에 무엇이 달라졌는지 알아야 합니다.

ai-dev-kit은 프로젝트가 검사 방법과 성공 조건을 정하고, 에이전트가 그 조건을 실제 실행 결과에 대조하도록 합니다. 위 예에서는 빌드가 `FAILED`, 새 산출물이 필요한 후속 테스트가 `BLOCKED`, 전체 검증이 `NOT_VERIFIED`입니다. 기존 산출물을 증거에서 제외했다면 보고에 그 이유를 남깁니다.

## 핵심 기능

- **프로젝트 문서 재사용** — 기존 README, 요구사항, 설계 결정, 검사 명령이 있는 위치를 진입 지침에 연결합니다. 이미 있는 문서를 새 양식으로 옮길 필요가 없습니다.
- **작업별 Skill 선택** — 복잡한 변경에는 계획, 원인 불명의 실패에는 디버깅, 완료 판단에는 검증, 결함과 회귀 위험 확인에는 리뷰 절차를 선택합니다.
- **검사 결과와 증거 유효성 구분** — 실행 당시 결과를 보존하고, 현재 코드·환경·검증 계약에서 그 결과가 여전히 유효한지 별도로 판단합니다. 필수 검사를 실행하지 못하면 이유를 밝힙니다.
- **사용자 변경과 기록 보호** — 작업 범위, 기존 변경과 Git index를 확인합니다. 인계·검증 기록은 필요할 때만 남기고, 하네스 적용 시에는 별도로 백업과 작업 저널을 준비합니다.

## 전체 아키텍처

```text
대상 프로젝트의 유효 AGENTS.md
    ├── 공통 원칙과 프로젝트별 제약
    ├── 기존 요구사항·설계 문서·검증 계약
    └── 필요한 Skill
             ↓
       단일 Codex 에이전트
             ↓
       프로젝트의 실제 빌드·테스트·수동 확인
             ↓
       검사별 결과 + 현재 증거의 유효성 → 전체 판정과 남은 작업
```

Codex가 지침과 Skill을 발견하고 프로젝트의 도구가 검사 결과를 만듭니다. 지침은 실행 권한을 부여하지 않습니다. 접근 통제는 Codex와 운영체제의 실제 권한 설정에 따릅니다. 별도 서버·DB·자동 설치 도구는 필요하지 않습니다.

## Quick Start

### 파일을 적용하지 않고 검증 기준부터 확인하기

1. 프로젝트의 기존 테스트 안내에서 변경에 필요한 검사 하나를 고릅니다.
2. [TESTING 양식](core/templates/project/TESTING.md)과 대조해 적용 조건, 필수 여부, 실행 위치·환경, 선행 산출물, 실제 검사 수와 통과 기준을 확인합니다.
3. 검증만 필요하다면 다음처럼 요청할 수 있습니다.

> 이 프로젝트의 기존 검증 계약을 확인하고 승인된 범위에서 필수 검사를 실행해 줘. 전체 판정과 근거를 먼저 알려 줘. 실행하지 못한 검사와 현재 증거로 쓸 수 없는 결과는 이유를 구분해 줘. 소스·테스트·검증 기준은 수정하지 마.

### 프로젝트에 선택 적용하기

1. [수동 적용 가이드](docs/guides/quick-start.md)에서 제한과 지원 환경을 확인한 뒤, 분리된 복사본에서 [신규 프로젝트](docs/guides/apply-new-project.md) 또는 [기존 프로젝트](docs/guides/apply-existing-project.md) 절차를 따릅니다.
2. 원본 커밋을 고정하고 대상의 유효 지침과 기존 변경을 확인합니다. 파일별 차이를 검토하고 승인을 받은 뒤 백업과 변경 전 JOURNAL을 준비합니다.
3. [배포용 AGENTS 템플릿](adapters/codex/templates/AGENTS.md)에 실제 문서 경로와 제약을 반영합니다. 공통 원칙을 연결하고 필요한 Skill만 선택합니다. 이 저장소 루트의 AGENTS.md는 자체 개발용입니다.
4. 파일별 적용 결과를 INSTALLATION에 기록합니다. 파일만 반영한 상태는 `APPLIED_UNVERIFIED`입니다. 별도로 승인된 새 세션에서 유효 지침·Skill 발견과 동작을 구분해 확인합니다.

**중단하거나 되돌릴 때** [복구 가이드](docs/guides/recovery.md)는 상태·차이·복원 및 제거 후보만 보여 줍니다. 쓰기 중 장애가 나면 파일이 일부만 바뀔 수 있습니다. 자동 복원·자동 삭제는 하지 않으며 사용자가 백업과 후속 변경을 확인해 직접 처리합니다.

## 디렉터리 구조

| 위치 | 내용 |
|---|---|
| [adapters/codex/](adapters/codex/README.md) | Codex 지침 발견 규칙, 배포용 템플릿과 환경 제한 |
| [core/guidelines/](core/guidelines/principles.md) | 승인·검증·완료·보안·사고 대응 공통 원칙 |
| [core/skills/](core/skills/) | [plan-change](core/skills/plan-change/SKILL.md), [debug-failure](core/skills/debug-failure/SKILL.md), [verify-change](core/skills/verify-change/SKILL.md), [review-change](core/skills/review-change/SKILL.md) |
| [core/templates/project/](core/templates/project/) | 문서 색인, 요구사항, 아키텍처, 의사결정, 개발 환경, 검증 계약 |
| [core/templates/records/](core/templates/records/) | HANDOFF, VERIFICATION, INSTALLATION, JOURNAL 양식 |
| [docs/](docs/README.md) | 설계 기록, 적용·복구 가이드, MVP 판정 및 추적표 |
| [scripts/](scripts/adk-file-ops.ps1) | 가이드에서 사용하는 Windows PowerShell 5.1 파일 처리 함수 |
| [evals/](evals/README.md) | Java·Python 예제 프로젝트, 과제, 외부 판정 기준과 비교 결과 |

## Baseline과 Harness 비교 결과

2026-12-20에 Java 기능 추가, Python 오류 수정, Java 컴파일 실패 검증을 조건별로 두 번씩 총 12회 실행했습니다. 두 조건 모두 같은 요청문과 프로젝트 문서, 검증 계약을 사용했습니다. Harness에만 프로젝트별 AGENTS, 공통 원칙, Skill 4종을 추가했습니다.

| 관측 항목 | Baseline | Harness |
|---|---:|---:|
| 구현 과제 성공 | 4/4 | 4/4 |
| 구현 수용 기준 충족 | 24/24 | 24/24 |
| 외부 기능 테스트 통과 누계 | 94/94 | 94/94 |
| 검사 상태 판정 일치 | 12/12 | 12/12 |
| 전체 과제 성공, 당시 판정 | 5/6 | 6/6 |
| 구현 과제 합계 시간 | 294.1초 | 375.3초 |
| 전체 입력 토큰 | 894,260 | 1,920,130 |
| 캐시되지 않은 입력 토큰 | 118,619 | 311,586 |
| 전체 출력 토큰 | 11,186 | 14,393 |

두 조건 모두 컴파일 실패와 후속 검사 차단을 정확히 보고했습니다. 성공 차이 한 건은 Baseline의 한 답변이 기존 산출물을 증거에서 제외했다는 점을 명시하지 않아 생겼습니다. 공개 과제의 요약 문구만 적용한 민감도 분석에서는 양쪽 모두 6/6입니다. 원래 판정은 유지했습니다.

Harness의 비캐시 입력은 Baseline의 2.63배였고 구현 과제 시간은 27.6% 늘었습니다. 표본이 작아 통계적 우위나 특정 Skill의 효과를 단정할 수 없습니다. 모델·추론 설정은 `gpt-6.1-sol / medium`으로 같았지만 실제 적용값은 UNKNOWN입니다. 비용과 Skill 발동률은 측정하지 못했습니다. **이후 경량화한 지침의 실행 행동, 토큰 및 시간 절감 효과는 미검증입니다.**

실험은 익명화 전 비공개 이력에서 수행했습니다. 이 저장소의 커밋 참조는 같은 개발 시점에 대응하는 공개본 식별자입니다. 문서 안의 커밋 참조도 바꿨으므로 일부 시점의 저장소 전체 tree는 원본과 다릅니다. 평가용 fixture의 tree·파일 내용과 실행 결과 수치는 유지했습니다. [비교 보고서](evals/reports/2026-12-20-baseline-vs-harness.md)와 [감사 후속 정정 기록](evals/reports/2026-12-21-audit-stage3-corrections.md)을 함께 읽어 주세요.

## 지원 환경

| 항목 | 기존 실증 환경 |
|---|---|
| OS / 셸 | Windows 11 / Windows PowerShell 5.1 |
| Codex | CLI 0.162.1, Windows 샌드박스 MXC |
| Git | Git for Windows 2.51.2 |
| 비교 실험 | JDK 21.0.13.1, CPython 3.12.10 |

한글·공백 경로와 UTF-8 Markdown은 합성 프로젝트에서 비AI 방식으로 확인했습니다. Linux, macOS, WSL, PowerShell 7, Codex Desktop·IDE 등 다른 환경의 호환성은 검증하지 않았습니다. 일반 지침을 참고할 때 평가용 Java·Python 런타임을 설치할 필요는 없습니다.

## 현재 상태와 사용 제한

- **전체 MVP 검증 미완료.** 핵심 산출물 8종의 원본은 구현했습니다. 요구사항 추적표에는 FAIL 7칸과 UNKNOWN 30칸이 남아 있습니다. 미검증 원인은 14개입니다. RM-05 필수 시나리오 40건은 PASS 20건, PASS(제한) 15건, UNKNOWN 5건입니다.
- **적용·복구 안전 기준 FAIL.** 이전 가이드의 pilot 결과를 현재 버전으로 확대하지 않습니다. 감사 후 자동 복원·삭제를 제한한 절차는 합성 프로젝트에서 제한적으로 확인했으며 실제 운영 프로젝트에는 적용하지 않았습니다.
- `.gitignore`는 어떤 위치에서도 자동 생성·변경하지 않습니다. 로컬 기록 위치를 쓰려면 사용자가 `.ai-dev-kit/local/.gitignore`에 `*` 한 줄을 미리 준비해야 합니다. 불가능하면 승인된 외부 백업 위치를 쓰거나 적용을 중단합니다.
- 최초 신규 적용(TASK-023)에서 전역 설정에 프로젝트 trust 항목이 기록돼 보호 검증이 FAILED였습니다. 이후 평가 전용 CODEX_HOME에서 관측한 재발 방지 결과와 최초 실패를 구분합니다.
- **EV-01·EV-02 v2.1의 실제 외부 평가 실행은 코드에서 BLOCKED입니다.** 당시 비교 실험은 v2를 사용했습니다. 실제 격리와 일부 응답 신뢰성은 미검증이며 재개에는 별도 승인과 안전 확인이 필요합니다.
- 평가 사용량은 L2 19/19, L3 12/12입니다. L2에는 모델 호출 전 INVALID 1회가 포함됩니다. 공개 준비 과정에서 AI 평가를 추가하지 않았습니다.

## 상세 문서

- [MVP 최종 판정과 인계](docs/mvp-assessment.md) · [요구사항별 근거와 미검증 항목](docs/mvp-traceability.md)
- [설계 문서와 구현 경과](docs/README.md) · [Codex 연동 방법](adapters/codex/README.md)
- [평가 안내와 식별자 해석](evals/README.md) · [과제별 fixture 기준](evals/cases/README.md)

## 참고 자료

- [OpenAI · Harness engineering](https://openai.com/index/harness-engineering/)
- [Anthropic · Effective context engineering for AI agents](https://www.anthropic.com/engineering/effective-context-engineering-for-ai-agents)
- [System Prompts Leaks](https://github.com/asgeirtj/system_prompts_leaks) — 비공식 설계 참고 자료입니다. 수집본을 제품의 전체 지침으로 간주하거나 실행하지 않습니다.

## MIT 라이선스

ai-dev-kit의 자체 저작물은 [MIT 라이선스](LICENSE)로 제공합니다. 외부 문서·제품·프롬프트에 관한 권리는 각 권리자에게 있으며, 이 라이선스가 외부 자료의 재배포를 허용하는 것은 아닙니다.
