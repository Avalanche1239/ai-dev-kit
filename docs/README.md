# 기획 및 설계 문서

이 디렉터리는 ai-dev-kit의 확정 정책, 설계 초안, 향후 구현 기준과 진행 현황을 관리합니다.

최종 갱신일: 2026-12-19

## 문서 목록

| 문서 | 버전 | 상태 |
|---|---|---|
| [03. 프로젝트 개요 및 목표](planning/03-project-overview.md) | v1.0 | 확정 |
| [04. 기능 요구사항](planning/04-functional-requirements.md) | v1.0 | 확정 |
| [05. 비기능 요구사항](planning/05-non-functional-requirements.md) | v1.0 | 확정 |
| [06. MVP 범위](planning/06-mvp-scope.md) | v1.0 | 확정 |
| [07. 시스템 아키텍처](planning/07-system-architecture.md) | v1.0 | 확정 |
| [08. 기술스택 및 실행 환경](planning/08-technology-stack.md) | v1.0 | 확정 |
| [09. 프로젝트 디렉터리](planning/09-directory-structure.md) | v1.0 | 확정 |
| [10. AGENTS.md 및 공통 개발 원칙](planning/10-agents-md-design.md) | v1.0 | 확정 |
| [11. Skills 상세 설계](planning/11-skills-design.md) | v1.0 | 확정 |
| [12. 컨텍스트 및 상태 관리](planning/12-context-state-management.md) | v1.0 | 확정 |
| [13. 자동 검증 및 피드백](planning/13-verification-feedback.md) | v1.0 | 확정 |
| [14. Evals 및 성능 비교](planning/14-evals-performance-comparison.md) | v1.1 | 확정 |
| [15. 설치·업데이트·롤백](planning/15-installation-update-rollback.md) | v1.0 | 확정 |
| [16. 보안 및 권한 정책](planning/16-security-permissions.md) | v1.0 | 확정 |
| [17. 개발 로드맵](planning/17-development-roadmap.md) | v1.0 | 확정 |
| [18. 전체 문서 정합성 및 미결정 사항 검토](planning/18-design-consistency-review.md) | v1.0 | 검토 완료 (구현 준비 조건부) |

## 기획 및 설계 진행 현황

| 단계 | 작업 | 상태 |
|---|---|---|
| 01 | 시스템 프롬프트 및 설계 패턴 분석 | 완료 |
| 02 | 범용 AI 개발 하네스 방향성 분석 | 완료 |
| 03 | 프로젝트 개요 및 목표 정의 | 확정 |
| 04 | 기능 요구사항 정의 | 확정 |
| 05 | 비기능 요구사항 정의 | 확정 |
| 06 | MVP 범위 확정 | 확정 |
| 07 | 시스템 아키텍처 설계 | 확정 |
| 08 | 기술스택 및 실행 환경 선정 | 확정 |
| 09 | 프로젝트 디렉터리 설계 | 확정 |
| 10 | AGENTS.md 설계 | 확정 |
| 11 | Skills 상세 설계 | 확정 |
| 12 | 컨텍스트 및 상태 관리 설계 | 확정 |
| 13 | 자동 검증 및 피드백 설계 | 확정 |
| 14 | Evals 및 성능 비교 설계 | 확정 |
| 15 | 설치·업데이트·롤백 설계 | 확정 |
| 16 | 보안 및 권한 정책 설계 | 확정 |
| 17 | 개발 로드맵 작성 | 확정 |
| 18 | 전체 문서 정합성 및 미결정 사항 검토 | 완료 |

기획 및 설계 완료: 18/18. 19단계 실제 구현은 진행 중이며 설계 확정과 실제 구현·검증 상태를 구분합니다.

## 19단계 실제 구현 현황

| 구현 항목 | 현재 상태 |
|---|---|
| RM-00 | 완료 |
| RM-01 | 최소 범위 VERIFIED |
| RM-02 | 최소 범위 VERIFIED |
| TASK-011~014 | 원본 구현 및 정적 검증 완료 |
| TASK-015 | VERIFIED (통합 정적 검증 범위) |
| RM-03 | 최소 범위 VERIFIED |
| TASK-016~017 | Java·Python fixture 구현 및 비AI 검증 완료 |
| TASK-018 | 비교 과제 EV-01~03 정의 및 초기 상태 재현 검증 완료 |
| TASK-019 | 외부 판정 자료 구현 및 비AI 검증 완료 (실제 AI 평가·판정 격리 실증 아님) |
| TASK-020 | 평가 실행 안내·기록·보고 양식 구현 및 정적·비AI 검증 완료 |
| RM-04 | 평가 준비 자료 완성, VERIFIED 아님 (독립 확인·실행 조건 고정·판정 격리 미확인) |
| TASK-021 | 적용 기록·로컬 작업 저널 원본 템플릿 구현 및 정적·합성 사례 검증 완료 (실제 설치·복구 검증 아님) |
| TASK-022 | 신규·기존 수동 적용 및 복구 가이드 구현, 합성 프로젝트 명령 검증 완료 (실제 적용·복구 아님) |
| RM-05 | 진행 중 (다음 작업: TASK-023) |
| RM-06~07 | 아직 미완료 |

공통 원칙·배포용 AGENTS, 네 Skill(plan-change·debug-failure·verify-change·review-change), 프로젝트 문서 템플릿 INDEX·REQUIREMENTS·ARCHITECTURE·DECISIONS·DEVELOPMENT·TESTING 및 HANDOFF·VERIFICATION·INSTALLATION·JOURNAL 원본을 제공합니다. 실제 제공 구성·선택 적용 범위는 [Codex Adapter](../adapters/codex/README.md)와 [초기 Quick Start](guides/quick-start.md)를 참조합니다.

전체 MVP와 실제 네 Skill 통합 설치·발동/비발동·세션 재개·두 스택 행동·컨텍스트 효과·복구·보안·통제 비교는 미완료입니다. 기존 VERIFY-01~03 평가 종합 UNKNOWN 및 플랫폼 발동 이벤트·입력 주입 미관측을 유지합니다. 원본 파일의 구현을 실제 적용·설치나 모든 행동 검증 완료로 해석하지 않습니다.

## 문서 관리 원칙

- 저장소의 문서를 프로젝트 기준으로 사용합니다.
- 확정 정책과 검토 초안을 구분합니다. 사용자 합의 없이 확정 정책을 변경하지 않습니다.
- 요구사항 ID를 유지하고 이후 설계 및 테스트와 연결합니다.
- 문서가 추가되거나 확정되면 문서 목록과 진행 상태도 갱신합니다.
- 설계 단계별 변경은 의미 있는 Git 커밋으로 기록합니다.
- 아직 존재하지 않는 문서나 기능을 구현 완료로 표시하지 않습니다.

## 다음 작업

과거 문서의 후속 결정 및 구현 연결 보완 사항은 [18단계 최종 검토](planning/18-design-consistency-review.md)를 참조합니다. TASK-015 통합 정적 재검증과 RM-03 최소 범위를 확인했습니다. RM-04에서는 TASK-016~017 fixture, TASK-018 비교 과제 EV-01~03, TASK-019 외부 판정 자료, TASK-020 평가 실행 안내·기록 양식([evals/README.md](../evals/README.md))을 구현·비AI 검증해 평가 준비 자료를 완성했습니다. RM-04는 VERIFIED가 아닙니다. 판정 자료 작성자와 다른 독립 확인, 실행 조건 고정(TASK-027), 판정 격리·후보 실행 통제·판정 출력 신뢰성 확인이 남아 있습니다. 기존 L2 행동 확인은 5회(Smoke 2회, VERIFY 3회) 실제 실행했고, EV-01~03 AI 비교 평가(L3)는 0회로 아직 실행하지 않았습니다. RM-05 / TASK-021에서 적용 기록(INSTALLATION)과 로컬 작업 저널(JOURNAL) 원본 템플릿을 구현했습니다. 실제 설치·복구·행동 검증은 아직 하지 않았습니다. 평가 실행 전제 G1~G7 중 미실증 항목 때문에 실제 평가는 BLOCKED 상태입니다. RM-05 / TASK-022에서 [신규 프로젝트 적용](guides/apply-new-project.md)·[기존 프로젝트 적용](guides/apply-existing-project.md)·[복구](guides/recovery.md) 가이드를 작성하고 Windows PowerShell 5.1 합성 프로젝트에서 명령만 확인했습니다. 실제 하네스 적용과 행동 검증은 아직 실행하지 않았고, 실제 Baseline/Harness 평가는 BLOCKED 상태이며, 전체 MVP와 RM-04의 미확인 조건도 그대로입니다. 평가 사용량은 L2 5/16, L3 0/12입니다. 다음 작업은 TASK-023(신규 Java/Python 프로젝트 적용)입니다. 후속 구현·실제 적용·평가는 각각 별도 승인 범위에서 진행합니다.
