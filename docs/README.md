# 기획 및 설계 문서

이 디렉터리는 ai-dev-kit의 확정 정책, 설계 초안, 향후 구현 기준과 진행 현황을 관리합니다.

최종 갱신일: 2026-12-13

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
| [14. Evals 및 성능 비교](planning/14-evals-performance-comparison.md) | v1.0 | 확정 |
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

기획 및 설계 완료: 18/18. 실제 구현 단계는 별도이며 아직 미진행입니다.

## 문서 관리 원칙

- 저장소의 문서를 프로젝트 기준으로 사용합니다.
- 확정 정책과 검토 초안을 구분합니다. 사용자 합의 없이 확정 정책을 변경하지 않습니다.
- 요구사항 ID를 유지하고 이후 설계 및 테스트와 연결합니다.
- 문서가 추가되거나 확정되면 문서 목록과 진행 상태도 갱신합니다.
- 설계 단계별 변경은 의미 있는 Git 커밋으로 기록합니다.
- 아직 존재하지 않는 문서나 기능을 구현 완료로 표시하지 않습니다.

## 다음 작업

개발 로드맵을 확정하고 전체 정합성 검토를 완료했습니다. 과거 문서의 후속 결정 및 구현 연결 보완 사항은 [18단계 최종 검토](planning/18-design-consistency-review.md)를 참조합니다. 다음 작업은 사용자 승인 후 19단계 RM-00(TASK-001~003) 읽기 중심 환경 점검입니다. 로컬 구현·설치·평가는 아직 수행하지 않았습니다.
