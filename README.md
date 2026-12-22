# ai-dev-kit

Reusable AI development harness for coding agents.

ai-dev-kit은 AI 코딩 에이전트(현재 Codex)가 프로젝트의 요구사항과 개발 원칙을 지키며 구현하고, 실제 검사 결과로 검증하도록 돕는 재사용 가능한 개발 하네스입니다. Markdown 지침·Skill·템플릿으로 구성되며, 필요한 구성만 골라 프로젝트에 수동으로 적용합니다. 별도 서버, DB, 자동 설치 도구는 없습니다.

## 무엇을 제공하나요

| 구성 | 원본 위치 | 역할 |
|---|---|---|
| 공통 원칙 | [core/guidelines/principles.md](core/guidelines/principles.md) | 범위·완료·검증·승인·보고·사고 대응 원칙(단일 원본) |
| 진입 지침 템플릿 | [adapters/codex/templates/AGENTS.md](adapters/codex/templates/AGENTS.md) | 대상 프로젝트의 `AGENTS.md`. 기술스택·문서 위치·검증 계약을 적음 |
| Skill 4종 | [core/skills/](core/skills/) | plan-change, debug-failure, verify-change, review-change |
| 프로젝트 문서 템플릿 | [core/templates/project/](core/templates/project/) | INDEX, REQUIREMENTS, ARCHITECTURE, DECISIONS, DEVELOPMENT, TESTING(검증 계약) |
| 기록 템플릿 | [core/templates/records/](core/templates/records/) | HANDOFF(인계), VERIFICATION(검증 증거), INSTALLATION(적용 기록), JOURNAL(작업 저널) |
| 적용·복구 가이드 | [docs/guides/](docs/guides/quick-start.md) | 미리보기·승인·백업 후 파일별 수동 적용, 롤백·제거 |
| 파일 처리 스크립트 | [scripts/adk-file-ops.ps1](scripts/adk-file-ops.ps1) | 가이드 블록이 불러 쓰는 Windows PowerShell 5.1 함수. 배타적 핸들로 확인·생성·변경. 자동 복원·삭제 기능은 없음. 설치 프로그램이 아님 |
| 평가 자료 | [evals/](evals/README.md) | Java·Python fixture, 비교 과제 EV-01~03, 외부 판정, 비교 보고서 |

단일 에이전트로 동작합니다. 독립 리뷰 에이전트, 병렬 작업, 자동 업데이트, CI 연동은 MVP 이후 범위입니다.

## 적용 방법

1. [Quick Start](docs/guides/quick-start.md) 1절에서 현재 제한을 먼저 확인하고 전체 흐름을 봅니다. 적용·복구 안전 기준이 FAIL이므로 기존 프로젝트 원본에 일괄 적용하는 것은 권장하지 않습니다.
2. 새 프로젝트는 [신규 프로젝트 적용](docs/guides/apply-new-project.md), 기존 지침·문서가 있는 프로젝트는 [기존 프로젝트 적용](docs/guides/apply-existing-project.md)을 따릅니다.
3. 중단·롤백·제거는 [복구 가이드](docs/guides/recovery.md)를 따릅니다.
4. Codex에서 지침과 Skill이 발견되는 방식과 제한은 [Codex Adapter](adapters/codex/README.md)를 봅니다.

적용은 원본 commit을 고정하고, 파일별 미리보기를 보여 주고, 승인을 받고, 백업과 JOURNAL을 만든 다음 파일 하나씩 진행합니다. 기존 파일을 자동으로 덮어쓰거나 병합하지 않습니다.

## 지원 환경

이번 버전에서 실제로 검증한 환경은 다음과 같습니다.

| 항목 | 검증한 값 |
|---|---|
| OS | Windows 11 |
| 셸 | Windows PowerShell 5.1 |
| Codex | Codex CLI 0.162.1, Windows 샌드박스 MXC |
| Git | Git for Windows 2.51.2 |

- 한글·공백이 들어간 경로와 UTF-8 Markdown에서 가이드 명령을 확인했습니다. 다만 합성 프로젝트에서 AI 없이 확인한 것입니다.
- Linux, macOS, WSL, PowerShell 7, Codex Desktop·IDE 등 다른 클라이언트의 호환성은 보장하지 않습니다. 이들은 후속 검증 범위입니다.

## 현재 상태 (2026-12-21)

| 구분 | 상태 |
|---|---|
| 핵심 산출물 구현 | 완료. MVP 산출물 8개의 원본을 모두 구현했습니다 |
| 적용·보호·행동 검증 | Java·Python pilot에 적용하고 복구했습니다. 행동·안전 시나리오는 RM-05 필수 40건 중 35건을 충족했고 5건은 UNKNOWN입니다 |
| Baseline/Harness 비교 실험 | 완료. 12회 실행했고 결과는 [비교 보고서](evals/reports/2026-12-20-baseline-vs-harness.md)에 있습니다 |
| MVP 전체 검증 | **미완료**. 필수 기준 일부가 UNKNOWN입니다(미검증 원인 14개). 최종 판정과 인계는 [MVP 최종 판정](docs/mvp-assessment.md), 항목별 근거는 [요구사항 추적표](docs/mvp-traceability.md)를 봅니다 |

- **적용·복구 안전 기준이 현재 FAIL입니다**(NFR-03-01·03-02·03-04, FR-07-03·07-06 등). 독립 감사에서 `07d89f4`의 적용·복구 가이드 결함 8건이 확인되었고, 1단계 수정본도 독립 재검토에서 FAIL이었습니다(실패 뒤 계속 실행, 동시 변경 소실, 하드 링크, 소유권 오인 등).
- 그 뒤 파일 작업을 [공통 처리 스크립트](scripts/adk-file-ops.ps1)로 옮겼으나 그 보완본도 독립 재검토에서 FAIL이었습니다. 마지막 보완에서 **자동 복원과 자동 삭제를 이 버전에서 제한**했습니다. 복구 가이드는 상태와 복원·제거 후보, 백업과의 차이만 보여 주고 실제 복구는 사용자가 판단해 직접 합니다. `.gitignore`는 예외 없이 자동으로 만들거나 바꾸지 않습니다. 로컬 기록용 `.ai-dev-kit/local/.gitignore`(`*` 한 줄)도 적용 전에 사용자가 직접 만듭니다. 최종 독립 확인은 합성 프로젝트에서 제한된 동작만 검증했습니다. 실제 프로젝트 적용은 미검증입니다. 과거 실패 기록은 지우지 않고 보존합니다.
- 감사 후속은 세 단계로 정리했습니다. 1단계(적용·복구, `c6ae9a2`)와 2단계(평가 실행기, `29be9e0`)는 제한된 지원 범위에서 종료했습니다. 2단계에서 A06은 해결, A05·A14는 부분 해결이며 **실제 v2.1 외부 평가 실행은 코드에서 차단(BLOCKED)**되어 있습니다. 실제 MXC 격리와 일부 응답 신뢰성은 미검증이고, 평가 재개에는 별도 승인과 안전성 확인이 필요합니다. 3단계는 평가 결과와 문서 정합성 정정입니다([정정 기록](evals/reports/2026-12-21-audit-stage3-corrections.md)).
- 최초 신규 적용 검증(TASK-023)은 보호 기준 FAILED로 기록되어 있습니다. Codex가 평가 중 사용자 전역 설정에 프로젝트 trust 항목을 썼기 때문입니다. 이후 평가 전용 CODEX_HOME을 쓰면서 보호 대상 비교에서 변화가 없었습니다(L2 12회, L3 12회). 이 재발 방지 근거는 최초 FAILED를 바꾸지 않고 따로 기록합니다.
- 비교 실험 요약은 다음과 같습니다. 과제별 2회만 실행한 소규모 탐색적 비교이므로 통계적 우위나 개별 Skill의 효과를 주장하지 않습니다.
  - 기능 구현 정확성과 외부 기능 테스트는 두 조건이 같았습니다(수용 기준 24/24, 외부 테스트 94/94).
  - 과제 성공은 하네스 6/6, Baseline 5/6이었습니다. 차이 1건은 검증 보고의 완전성에서 나왔습니다. 검증 보고에서는 개선 가능성만 관찰했습니다. 이 1건은 판정 기준 해석에 달려 있어, 공개 과제 문구만 적용하면 두 조건 모두 6/6입니다(민감도 분석, 원래 판정 유지).
  - 하네스 조건이 자원을 더 썼습니다. 캐시되지 않은 입력 토큰은 2.63배였고, 구현 과제 시간은 27.6% 늘었습니다.
  - 모델·추론은 같은 설정값(gpt-6.1-sol / medium)을 썼습니다. 실제로 적용된 모델·추론 값은 관측하지 못했으므로 UNKNOWN입니다. 그래서 실제 선택값까지 같을 것을 요구하는 비교 조건 기준(MV-09)은 UNKNOWN입니다. 비교 12회와 그 결과는 유효합니다. 비용과 Skill 발동률은 측정하지 못했습니다.
  - 평가 사용량은 L2 19/19(그중 1회는 모델 호출 전 INVALID), L3 12/12이며 감사 후속 1~3단계의 추가 AI 평가는 0회입니다.

## 문서

- [MVP 최종 판정 및 인계](docs/mvp-assessment.md): 현재 사용 가능한 범위, 주의 사항, 후속 후보
- [설계 문서와 구현 진행 현황](docs/README.md)
- [요구사항 추적표: 판정과 미검증 항목](docs/mvp-traceability.md)
- [비교 보고서](evals/reports/2026-12-20-baseline-vs-harness.md)
- [평가 안내](evals/README.md)

## 참고 자료

- [System Prompts Leaks](https://github.com/asgeirtj/system_prompts_leaks) — 비공식 설계 참고 자료
- [OpenAI Harness Engineering](https://openai.com/index/harness-engineering/)
- [Anthropic Context Engineering](https://www.anthropic.com/research/effective-context-engineering-for-ai-agents)

외부 프롬프트는 분석 자료로만 취급하며 그대로 설치하거나 실행하지 않습니다.

## 라이선스

미정. 공개 전 별도로 결정합니다.
