# ai-dev-kit

Reusable AI development harness for coding agents.

ai-dev-kit은 AI 코딩 에이전트가 일관된 요구사항과 개발 원칙을 유지하며 소프트웨어를 구현하고 검증할 수 있도록 지원하는 재사용 가능한 개발 하네스입니다.

## 프로젝트 목표

- 프로젝트 및 기술스택에 종속되지 않는 개발 지침과 작업 절차 재사용
- 요구사항, 아키텍처, 의사결정 및 작업 상태의 일관성 유지
- 실제 실행 증거에 기반한 검증 및 피드백
- 기본 에이전트 환경과 하네스 적용 환경의 효과 비교
- 기존 프로젝트와 사용자 설정 보호

## 개발 방향

- Codex 우선 지원, 향후 다른 코딩 에이전트로 확장
- 신규 및 기존 프로젝트 지원
- 로컬 우선, 프로젝트별 선택적 적용
- 단일 에이전트부터 시작하고 필요한 기능만 점진적으로 확장
- 오픈소스 공개 고려 (공개 시점과 라이선스는 미정)

## 주요 구성 요소

| 영역 | 책임 |
|---|---|
| Guidelines | 공통 및 프로젝트별 개발 지침 |
| Context | 프로젝트 문서 및 작업 상태 |
| Skills | 재사용 가능한 전문 작업 절차 |
| Agents | 선택적 독립 리뷰 및 작업 위임 |
| Verification | 자동 검증 및 피드백 |
| Evals | 하네스 효과 및 행동 회귀 평가 |
| Bootstrap | 설치, 초기화, 업데이트 및 복구 |
| Adapters | 코딩 에이전트별 연동 |

## 진행 상태

기획 및 설계 18단계를 완료했으며 19단계 실제 구현은 진행 중입니다. 단일 에이전트·선택적 수동 적용 범위에서 공통 원칙·배포용 AGENTS, 네 핵심 Skill, 프로젝트 문서·검증 계약·인계·검증 기록·적용 기록·작업 저널 원본 템플릿을 구현했습니다. 현재 구성과 적용 범위는 [Codex Adapter](adapters/codex/README.md)와 [초기 Quick Start](docs/guides/quick-start.md)를 참조합니다.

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

전체 MVP와 실제 네 Skill 통합 설치·발동/비발동·세션 재개·두 스택 행동·컨텍스트 효과·복구·보안·통제 비교는 미완료입니다. 기존 VERIFY-01~03 평가 종합 UNKNOWN 및 플랫폼 발동 이벤트·입력 주입 미관측도 유지합니다. TASK-016~020 산출물은 해당 범위의 비AI 검증까지 마쳤고 RM-04 평가 준비 자료는 완성했습니다. 다만 판정 자료 작성자와 다른 독립 확인, 실행 조건 고정(TASK-027), 판정 자료 접근 격리·후보 실행 통제·판정 출력 신뢰성(evals/README.md G1~G3·G7) 확인은 남아 있습니다. 기존 L2 행동 확인은 5회(Smoke 2회, VERIFY 3회) 실제 실행했고, EV-01~03 Baseline/Harness AI 비교 평가(L3)는 0회로 아직 실행하지 않았습니다. 보안 격리 검증과 전체 MVP는 미완료입니다. RM-05 / TASK-021에서 적용 기록(INSTALLATION)과 로컬 작업 저널(JOURNAL) 원본 템플릿을 구현했습니다. 실제 설치·복구·행동 검증은 아직 하지 않았습니다. 평가 실행 전제 G1~G7 중 미실증 항목 때문에 실제 평가는 BLOCKED 상태입니다. RM-05 / TASK-022에서 [신규 프로젝트 적용](docs/guides/apply-new-project.md)·[기존 프로젝트 적용](docs/guides/apply-existing-project.md)·[복구](docs/guides/recovery.md) 가이드를 작성하고 Windows PowerShell 5.1 합성 프로젝트에서 명령만 확인했습니다. 실제 하네스 적용과 행동 검증은 아직 실행하지 않았고, 실제 Baseline/Harness 평가는 BLOCKED 상태이며, 전체 MVP와 RM-04의 미확인 조건도 그대로입니다. 평가 사용량은 L2 5/16, L3 0/12입니다. 다음 작업은 TASK-023(신규 Java/Python 프로젝트 적용)입니다.

- [기획 및 설계 문서 / 진행 현황](docs/README.md)
- [프로젝트 개요 및 목표](docs/planning/03-project-overview.md)
- [기능 요구사항 (v1.0 확정)](docs/planning/04-functional-requirements.md)
- [비기능 요구사항 (v1.0 확정)](docs/planning/05-non-functional-requirements.md)
- [MVP 범위 (v1.0 확정)](docs/planning/06-mvp-scope.md)
- [시스템 아키텍처 (v1.0 확정)](docs/planning/07-system-architecture.md)
- [기술스택 및 실행 환경 (v1.0 확정)](docs/planning/08-technology-stack.md)
- [프로젝트 디렉터리 (v1.0 확정)](docs/planning/09-directory-structure.md)
- [AGENTS.md 및 공통 개발 원칙 (v1.0 확정)](docs/planning/10-agents-md-design.md)
- [Skills 상세 설계 (v1.0 확정)](docs/planning/11-skills-design.md)
- [컨텍스트 및 상태 관리 (v1.0 확정)](docs/planning/12-context-state-management.md)
- [자동 검증 및 피드백 (v1.0 확정)](docs/planning/13-verification-feedback.md)
- [Evals 및 성능 비교 (v1.1 확정)](docs/planning/14-evals-performance-comparison.md)
- [설치·업데이트·롤백 (v1.0 확정)](docs/planning/15-installation-update-rollback.md)
- [보안 및 권한 정책 (v1.0 확정)](docs/planning/16-security-permissions.md)
- [개발 로드맵 (v1.0 확정)](docs/planning/17-development-roadmap.md)
- [전체 문서 정합성 및 미결정 사항 검토 (v1.0 검토 완료)](docs/planning/18-design-consistency-review.md)

## 참고 자료

- [System Prompts Leaks](https://github.com/asgeirtj/system_prompts_leaks) — 비공식 설계 참고 자료
- [OpenAI Harness Engineering](https://openai.com/index/harness-engineering/)
- [Anthropic Context Engineering](https://www.anthropic.com/research/effective-context-engineering-for-ai-agents)

외부 프롬프트는 분석 자료로만 취급하며 그대로 설치하거나 실행하지 않습니다.

## 라이선스

미정. 공개 전 별도로 결정합니다.
