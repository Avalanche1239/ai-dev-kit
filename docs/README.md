# 기획 및 설계 문서

이 디렉터리는 ai-dev-kit의 확정 정책, 설계 초안, 향후 구현 기준과 진행 현황을 관리합니다.

최종 갱신일: 2026-12-21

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

| 마일스톤 | 내용 | 현재 상태 |
|---|---|---|
| RM-00 | 환경·범위 준비 | 완료 |
| RM-01~03 | 공통 원칙·AGENTS 템플릿, verify-change와 검증 템플릿, 나머지 Skill 3종과 프로젝트·인계 템플릿 | 원본 구현 완료. 최소 범위 VERIFIED |
| RM-04 | Java·Python fixture, 비교 과제 EV-01~03, 외부 판정, 평가 안내 | 구현 완료. 비교 전 조건 고정은 TASK-027에서 완료 |
| RM-05 | 적용·복구 가이드, 두 스택 pilot 적용, 권한·보안·행동 검증 | 가이드 완료, pilot 적용·복구 실증. 필수 시나리오 40건 중 35건 충족, 5건 UNKNOWN. 완료 미충족 |
| RM-06 | Baseline/Harness 비교 12회, 지표 집계, 비교 보고서 | 완료(TASK-027~030) |
| RM-07 | 요구사항 추적, 사용 문서·지원 환경 정리, 최종 판정 | 완료(TASK-031~033) |

- 평가 사용량: L2 행동 세션 19/19(승인된 한도 전부 사용), L3 비교 실행 12/12.
- 현재 상태: MVP 산출물 8개의 원본은 구현되어 있다. **MVP 전체 검증은 미완료다.**
  - 필수 기준 일부가 UNKNOWN이며 미검증 원인은 13개다.
  - 적용·복구 안전 기준 7칸(MVP-07, FR-07-03·07-06, NFR-03-01·03-02·03-04, MV-03)이 현재 FAIL이다. 1단계 수정본과 보완본(`scripts/adk-file-ops.ps1`)의 독립 재검토가 모두 FAIL이었다. 최종 보완은 자동 복원·자동 삭제를 이 버전에서 제한했고(복구는 후보·차이 제시와 사용자 직접 처리), 자체 검증만 있다.
  - 항목별 판정과 근거는 [요구사항 추적표](mvp-traceability.md)에 있다.
- 보존하는 기록:
  - TASK-023 최초 보호 검증 FAILED(평가 중 사용자 전역 설정에 trust 기록). 이후 평가 전용 CODEX_HOME을 쓴 재발 방지 근거는 따로 기록한다.
  - 독립 감사(`07d89f4`)의 적용·복구 가이드 반례 8건. 감사 후속 1단계 수정본과 그 독립 재검토 FAIL, 이후 보완본의 자체 비AI 검증(추적표 8.1).
  - SEV-14 이전 버전 FAIL.
  - 과거 VERIFY-01~03의 종합 UNKNOWN.
- 비교 실험:
  - 구현 정확성과 외부 기능 테스트는 두 조건이 같았다.
  - 검증 보고의 완전성에서는 하네스의 개선 가능성을 관찰했다.
  - 하네스 조건의 시간·토큰 사용은 늘었다.
  - 모델·추론은 설정값만 통제했고 실제 적용값은 UNKNOWN이다.
  - 자세한 내용은 [비교 보고서](../evals/reports/2026-12-20-baseline-vs-harness.md)에 있다.
- 실증 지원 환경은 Windows 11, Windows PowerShell 5.1, Codex CLI 0.162.1(MXC)이다. Linux·macOS·WSL·다른 클라이언트는 후속 범위다([Codex Adapter](../adapters/codex/README.md)).

| 구현·검증 문서 | 내용 |
|---|---|
| [Quick Start](guides/quick-start.md), [신규 적용](guides/apply-new-project.md), [기존 적용](guides/apply-existing-project.md), [복구](guides/recovery.md) | 수동 적용·복구 절차 |
| [MVP 최종 판정 및 인계](mvp-assessment.md) | 최종 결론, RM별 상태, 판정 집계, 사용 가능 범위와 주의 사항, 후속 후보 |
| [요구사항 추적표](mvp-traceability.md) | MVP 산출물·FR·NFR·MV·시나리오 판정, 미검증 원인과 후속 검증 목록 |
| [평가 안내](../evals/README.md), [비교 보고서](../evals/reports/2026-12-20-baseline-vs-harness.md) | 평가 자료와 비교 결과 |

## 문서 관리 원칙

- 저장소의 문서를 프로젝트 기준으로 사용합니다.
- 확정 정책과 검토 초안을 구분합니다. 사용자 합의 없이 확정 정책을 변경하지 않습니다.
- 요구사항 ID를 유지하고 이후 설계 및 테스트와 연결합니다.
- 문서가 추가되거나 확정되면 문서 목록과 진행 상태도 갱신합니다.
- 설계 단계별 변경은 의미 있는 Git 커밋으로 기록합니다.
- 아직 존재하지 않는 문서나 기능을 구현 완료로 표시하지 않습니다.

## 다음 작업

이번 개발 로드맵(TASK-001~033)의 실행은 TASK-033으로 끝났다. 결론은 다음과 같다.

- 핵심 산출물 구현 완료
- Pilot과 비교 실험 수행 완료
- MVP 전체 검증 미완료

[MVP 최종 판정 및 인계](mvp-assessment.md)에 다음 버전 개선 후보를 적었다. 후보는 토큰 절감, 미검증 행동 보완, 실제 프로젝트 적용, 지원 환경 확대다. 미검증 원인 13개의 검증, 개선 구현, 저장소 공개, 라이선스 결정, 릴리스는 각각 별도 승인 대상이다.
