# ai-dev-kit — 프로젝트 디렉터리 설계

- 문서 ID: DIR-09
- 버전: v1.0
- 상태: 확정
- 확정일: 2026-12-12
- 작성 기준일: 2026-12-12
- 상위 문서: [FR](04-functional-requirements.md), [NFR](05-non-functional-requirements.md), [MVP](06-mvp-scope.md), [시스템 아키텍처](07-system-architecture.md), [기술스택 및 실행 환경](08-technology-stack.md)

## 1. 설계 목적 및 원칙

원본 저장소, 대상 프로젝트, 격리된 평가 실행 공간을 구분한다. 원본에는 재사용 가능한 지침·Skill·템플릿·적용 안내를 두고, 대상 프로젝트에는 승인된 버전의 필요한 구성과 프로젝트 고유 문서를 둔다. 평가의 고정 입력과 외부 판정 자료는 버전 관리하되 실행 공간은 원본 저장소 밖에 생성한다.

MVP 범위를 유지한다. 빈 확장 디렉터리, 별도 런타임, 전역 설정, 자동 설치 CLI, Hooks, Subagents, CI 설정을 미리 생성하지 않는다. 아래 트리는 목표 구조이며 이번 단계에 실제 파일을 생성하거나 설치하지 않는다.

## 2. 원본 저장소 구조

```text
ai-dev-kit/
├── README.md
├── AGENTS.md                       # ai-dev-kit 자체 개발용
├── .gitignore
├── .gitattributes
├── docs/
│   ├── README.md                   # 문서 목록·설계 진행 현황
│   ├── planning/
│   │   └── ...                     # 기존 03~09, 후속 설계 문서
│   └── guides/
│       ├── quick-start.md
│       ├── apply-new-project.md
│       ├── apply-existing-project.md
│       └── recovery.md
├── core/
│   ├── guidelines/
│   │   └── principles.md           # 공통 규칙의 원본
│   ├── skills/
│   │   ├── plan-change/SKILL.md
│   │   ├── debug-failure/SKILL.md
│   │   ├── verify-change/SKILL.md
│   │   └── review-change/SKILL.md
│   └── templates/
│       ├── project/
│       │   ├── INDEX.md
│       │   ├── REQUIREMENTS.md
│       │   ├── ARCHITECTURE.md
│       │   ├── DECISIONS.md
│       │   ├── DEVELOPMENT.md
│       │   └── TESTING.md
│       └── records/
│           ├── HANDOFF.md
│           ├── VERIFICATION.md
│           └── INSTALLATION.md
├── adapters/
│   └── codex/
│       ├── README.md
│       └── templates/
│           └── AGENTS.md            # 대상 프로젝트용 템플릿
└── evals/
    ├── README.md
    ├── fixtures/
    │   ├── java/
    │   │   ├── README.md
    │   │   ├── src/
    │   │   └── tests/
    │   └── python/
    │       ├── README.md
    │       ├── src/
    │       └── tests/
    ├── cases/                      # 고정 요청·초기 상태·조건
    ├── evaluators/                 # 외부 판정표·테스트
    └── reports/                    # 검토·비식별 처리한 비교 결과
```

위 파일은 필요한 설계 및 구현 시점에 생성한다. scripts/는 반복적인 작업의 보조 자동화가 실제 필요해질 때 추가한다. LICENSE는 공개 라이선스 결정 시 추가한다. README와 docs/planning은 기존 위치를 유지한다. core/skills/는 배포 원본이며 Codex의 프로젝트 Skill 발견 경로가 아니다. ai-dev-kit 자체 개발용 AGENTS.md와 배포용 AGENTS.md 템플릿의 책임을 분리한다. 원본 저장소 자체에 하네스를 적용하는 경우에도 일반 대상 프로젝트처럼 별도 승인·기록·검증이 필요하다.

## 3. 대상 프로젝트 구조

신규 프로젝트에서 사용할 기본 배치 예시다. 기존 프로젝트는 실제 문서 위치와 지침을 재사용하며 아래 구조로 일괄 이동하지 않는다.

```text
target-project/
├── AGENTS.md                       # 유효한 프로젝트 진입 지침
├── .agents/
│   └── skills/
│       ├── plan-change/SKILL.md
│       ├── debug-failure/SKILL.md
│       ├── verify-change/SKILL.md
│       └── review-change/SKILL.md
├── .ai-dev-kit/
│   ├── principles.md               # 승인된 공통 원칙 복사본
│   ├── INSTALLATION.md             # 공유 가능한 적용 기록
│   └── local/                     # 로컬 전용, Git 제외
│       ├── HANDOFF.md              # 필요한 경우 활성 작업 인계
│       ├── verification/          # 실행 증거·로그
│       └── backups/               # 적용 전 파일·복구 자료
├── docs/
│   ├── INDEX.md                    # 기존 README/색인으로 대체 가능
│   ├── REQUIREMENTS.md
│   ├── ARCHITECTURE.md
│   ├── DECISIONS.md
│   ├── DEVELOPMENT.md
│   └── TESTING.md
├── .gitignore                      # 기존 파일에 필요한 규칙만 승인 후 반영
└── ...                             # 기존 소스코드·테스트·설정 유지
```

모든 템플릿을 강제로 복사하지 않는다. 요구사항·아키텍처·개발 명령이 기존 문서에 이미 있다면 해당 문서를 단일 원본으로 사용한다. 문서 색인 또는 AGENTS.md의 명시적 참조로 실제 경로를 찾게 한다. 동일 정보가 여러 문서에 존재하는 경우 새 파일을 생성하기보다 기존 문서를 참조하거나 승인된 범위에서 정리한다.

.ai-dev-kit/는 제품 자체가 정한 관리 경로이며 Codex가 자동으로 로딩하는 특수 디렉터리가 아니다. AGENTS.md에서 공통 원칙과 프로젝트 문서의 참조 방법을 명시하고 실제 동작을 검증해야 한다. Skills의 Codex 프로젝트 배치는 .agents/skills/를 사용한다. 각 Skill 폴더의 필수 SKILL.md 및 필요한 상대경로 참조 자료만 복사한다. 대상 프로젝트의 기존 .agents/skills/ 전체를 교체하지 않는다.

하위 AGENTS.md/AGENTS.override.md가 존재하는 경우 실제 작업 경로에서 적용되는 지침을 확인한다. 새 하위 지침은 모듈별 규칙 차이가 명확할 때만 추가한다. 전역 AGENTS.md, ~/.agents/skills 및 ~/.codex 설정은 기본 적용 범위 밖이다.

## 4. 원본과 적용본 매핑

| 원본 경로 | 기본 적용 경로 | 적용 원칙 |
|---|---|---|
| core/guidelines/principles.md | .ai-dev-kit/principles.md | 버전 고정된 복사본. 독립 정책 원본을 추가하지 않음 |
| core/skills/<skill>/ | .agents/skills/<skill>/ | 선택된 폴더 단위 복사, 동일 이름 충돌 확인 |
| adapters/codex/templates/AGENTS.md | AGENTS.md | 신규 시 템플릿 활용, 기존 파일은 승인된 diff만 반영 |
| core/templates/project/INDEX.md | docs/INDEX.md 또는 기존 문서 색인 | 실제 문서 경로 연결 |
| core/templates/project/{REQUIREMENTS,ARCHITECTURE,DECISIONS,DEVELOPMENT,TESTING}.md | docs/의 대응 파일 또는 기존 문서 | 기존 정보·위치 보존; 필요한 문서만 생성 |
| core/templates/records/INSTALLATION.md | .ai-dev-kit/INSTALLATION.md | 원본 commit·구성·관리 경로·합의된 예외 기록 |
| core/templates/records/HANDOFF.md | .ai-dev-kit/local/HANDOFF.md | 필요한 경우 세션 인계, 기본 로컬 전용 |
| core/templates/records/VERIFICATION.md | .ai-dev-kit/local/verification/의 작업별 기록 | 실제 검사 증거·결과·미수행 사유, 기본 로컬 전용 |
| docs/guides/ | 대상 프로젝트에 기본 복사하지 않음 | 원본의 사용자 안내 |
| evals/ | 일반 프로젝트에 복사하지 않음 | 별도 평가 환경에서만 사용 |

표의 꺾쇠·중괄호는 경로 패턴이다. 원본의 설계 문서, 평가 자료, 다른 제품용 구성, ai-dev-kit 자체 개발용 AGENTS.md는 대상 프로젝트에 일괄 복사하지 않는다.

## 5. 정보의 소유권 및 Git 관리

| 항목 | Git 관리 기본 정책 | 소유권 |
|---|---|---|
| 공통 원칙 원본·Skill 원본·템플릿 | 추적 | ai-dev-kit |
| 적용된 공통 원칙·선택 Skill | 대상 프로젝트에서 추적 권장 | 적용한 버전의 하네스 복사본; 수정 사항은 대상 프로젝트 소유 |
| 프로젝트 AGENTS.md·요구사항·결정·검증 계약 | 대상 프로젝트에서 추적 권장 | 대상 프로젝트 |
| INSTALLATION.md | 비밀값 제거 후 추적 권장 | 대상 프로젝트 |
| HANDOFF.md·실행 로그·원시 검증 증거 | 기본 로컬 전용 | 대상 프로젝트 |
| 백업·임시 파일·빌드 산출물 | Git 제외 | 로컬 사용자 |
| 평가 fixture·과제·외부 판정 기준 | 원본 저장소에서 추적 | 평가 담당자 |
| 평가 실행 공간·원시 결과 | 저장소 밖 로컬 전용 | 평가 담당자 |
| 비식별·검토된 평가 보고서 | 승인 후 추적 | 평가 담당자 |

공유가 필요한 작업 인계 내용은 검토한 요약을 프로젝트의 추적 문서에 기록할 수 있다. 로컬 인계 파일을 팀 공유의 유일한 원본으로 삼지 않는다. 적용 기록에 사용자 홈 경로, 인증 정보, 원시 백업 내용을 기록하지 않는다. 상대 경로와 원본 commit, 필요 시 파일별 비교 근거를 사용한다. 상세 적용·복구 기록 형식은 15단계에서 결정한다.

.gitignore는 보안 경계가 아니며 이미 추적 중인 파일에는 소급 적용되지 않는다. 추가 전 추적 상태와 민감 정보 포함 여부를 확인한다. 사용자 기존 ignore 정책을 보존하고 필요한 변경만 승인받는다. 개인별 제외가 필요한 경우 Git의 로컬 exclude를 고려할 수 있지만 기존 추적 파일을 보호하는 대체 수단은 아니다. 비밀값은 하네스가 수집하지 않는 것이 우선이다.

## 6. 평가용 실행 공간

```text
<별도의 로컬 평가 루트>/             # ai-dev-kit 및 운영 프로젝트 밖
├── workspaces/
│   ├── <run-id>-baseline/          # 독립된 Git 작업 공간
│   └── <run-id>-harness/           # 동일 초기 코드 + 하네스 적용
├── judging/                       # 별도 복사한 외부 판정 자료
└── results/
    └── <run-id>/
        ├── environment.md
        ├── execution.jsonl        # 구조화 로그 수집 가능 시
        ├── evidence/              # diff 및 실제 검사 결과
        └── report.md
```

원본 evals/fixtures/에는 초기 코드 및 프로젝트 자체 테스트를 보관하고 evals/cases/에는 과제와 입력 조건을, evals/evaluators/에는 외부 판정표 및 평가 테스트를 보관한다. 외부 판정 기준은 대상 에이전트가 수정할 수 없는 실행 권한·작업 범위에서 별도 실행한다. 단순히 judging/을 다른 폴더에 둔 것만으로 접근 제한이 보장되지는 않는다.

각 평가 실행은 고정된 초기 코드와 별도 Git 저장소 루트 또는 동등한 격리 환경에서 시작한다. ai-dev-kit 아래에서 Codex를 시작하면 상위 지침과 Skills가 혼입될 수 있으므로 기본 평가 작업 공간을 원본 저장소 밖에 둔다. 전역 지침, 개인 Skills, 모델·권한·한도를 기록하고 두 조건에서 동일하게 유지한다. 새 세션에서 실제 로딩되는 지침과 Skill 차이를 확인한다. Baseline에 ai-dev-kit 구성이나 Harness의 작업 상태가 혼입되면 비교를 중단하고 조건을 바로잡는다. Git worktree를 쓰더라도 공유 Git 상태·원본 수정 권한을 별도 검토하며 폴더 분리를 보안 격리와 동일시하지 않는다.

평가 결과는 원시 증거와 공개 가능한 요약으로 분리한다. results/의 원시 내용은 기본적으로 Git에 올리지 않으며 evals/reports/에는 검토된 비교 보고서만 추가한다. 실행 공간을 정리할 때 평가 담당자가 생성한 작업 공간만 대상으로 하며 사용자 프로젝트를 삭제하지 않는다.

## 7. 파일명·경로·인코딩 정책

- 루트 지침과 Skill 파일은 제품의 실제 발견 규칙에 맞춰 AGENTS.md, SKILL.md라는 이름을 사용한다.
- 공통 디렉터리·Skill 이름은 소문자 kebab-case를 기본으로 한다. 프로젝트 문서 템플릿은 대문자 역할명과 .md를 사용하되 기존 프로젝트의 이름은 유지한다.
- 상대경로를 사용하며 Windows 예약 파일명·대소문자만 다른 이름·절대경로·사용자 이름 하드코딩을 피한다.
- 텍스트 원본은 UTF-8(BOM 없음)과 LF를 기본값으로 채택한다. 원본 저장소의 .gitattributes에서 해당 파일 유형을 명시하고 바이너리 파일 및 기존 프로젝트의 정책은 보호한다.
- .gitattributes 예시: *.md text eol=lf, *.java text eol=lf, *.py text eol=lf. 기존 대상 프로젝트에 이 규칙을 자동 적용하거나 전체 줄바꿈을 정규화하지 않는다.
- 적용된 Skill의 references/, scripts/, assets/는 실제 필요가 생길 때만 각 Skill 내부에 추가한다. 존재하지 않는 참조 경로를 문서에 기정사실로 적지 않는다.

원본 저장소 .gitignore의 후보는 .ai-dev-kit/local/, evals의 로컬 실행·원시 로그, Java 컴파일 출력, Python 캐시 등 실제 생성되는 파일로 한정한다. 평가 공간의 기본 경로는 저장소 외부이므로 무조건 evals/results/ 등을 생성하지 않는다. 대상 프로젝트에는 .ai-dev-kit/local/에 대한 Git 제외 규칙을 승인 후 반영한다.

## 8. 신규·기존 적용의 차이

| 단계 | 신규 프로젝트 | 기존 프로젝트 |
|---|---|---|
| 탐색 | Git 루트·기술스택·필요 문서 확인 | 기존 AGENTS.md/override·Skills·문서·설정·사용자 변경 탐색 |
| 미리보기 | 추가 예정 경로와 선택 구성 확인 | 추가/변경/충돌과 기존 문서 재사용 여부 확인 |
| 적용 | 승인된 필수 구성 및 필요한 문서만 생성 | 기존 파일 보존, 합의된 부분만 추가·수정 |
| 검증 | 실제 지침·Skill 발견, 대표 작업 실행 | 기존 기능 및 지침과 함께 정상 동작하는지 확인 |
| 복구 | 추가 파일의 변경 여부를 확인하고 해당 파일만 제거 | 백업과 적용 기록을 비교하고 하네스 변경만 복구, 사용자 수정 보존 |

.ai-dev-kit/가 이미 다른 목적으로 사용되거나 동일 이름의 Skill이 존재하면 임의 덮어쓰기·이름 변경하지 않는다. 합의된 대체 경로 또는 기존 구성 재사용을 결정하고 실제 참조와 기록을 일치시킨다. 적용 기록이 없거나 불일치하면 현재 상태를 확인하기 전 이전 설치라고 단정하지 않는다. 재적용은 같은 버전과 동일 구성에서 불필요한 변경이 없도록 한다.

## 9. 디렉터리 설계 확정

| ID | 결정 대상 | 확정 정책 |
|---|---|---|
| DD-01 | 원본 저장소 구성 | core/ + adapters/codex/ + docs/ + evals/, 실제 필요 시 생성 |
| DD-02 | Codex 적용 경로 | 루트 AGENTS.md와 .agents/skills/, 기존 유효 지침 및 Skill 보존 |
| DD-03 | 관리 경로 | .ai-dev-kit/에 공통 원칙·적용 기록, local/에 비공유 기록·백업 |
| DD-04 | 프로젝트 문서 | 기존 문서 재사용 우선, 신규 기본 docs/와 명시적 문서 색인 |
| DD-05 | 평가 자료 및 실행 | 추적된 evals/ 원본, 저장소 외부의 분리된 실행 공간과 원시 결과 |
| DD-06 | 파일 및 Git 정책 | UTF-8/LF·상대경로, 공유 문서 추적 및 로컬 자료 제외 |

사용자가 DD-01~06을 모두 확정했다. 기존 MVP·아키텍처·기술 선정 정책을 변경하지 않는다. 실제 저장 형식·파일별 세부 내용·복구 절차·접근 통제는 10~16단계에서 설계한다.

## 10. 추적 및 검증

| 요구사항 | 반영 및 검증 방향 |
|---|---|
| FR-01, FR-02, NFR-05-01~02 | 공통 원칙과 진입 지침 및 문서 색인, 기존 프로젝트 문서 단일 원본 |
| FR-03, FR-08, MV-01 | 원본 Skill과 실제 Codex 발견 경로 구분, 새 세션에서 로딩 검증 |
| FR-07, NFR-03-01~04, MV-02~03 | 파일 매핑·충돌·적용 기록·백업, 기존 파일과 이후 수정 보호 |
| NFR-04-03~04, NFR-09-01 | 공유/로컬 분리, 민감 정보 비저장 및 Git 제외 확인 |
| NFR-07-02, MV-08 | 한글·공백 경로, 인코딩·줄바꿈, 플랫폼별 파일 처리 확인 |
| FR-06, NFR-09-02~03, MV-09 | 고정 평가 자료, 독립 초기 상태, 외부 판정 보호 및 결과 분리 |

구현 단계에서 실제 경로 존재 여부, 상대 참조, 파일 충돌, Git 추적 상태, 새 세션의 지침·Skill 발견 여부 및 평가 격리를 확인한다. 현재는 설계 문서 작성 단계이며 검증 통과를 선언하지 않는다.

## 11. 후속 설계 및 참고

- 10: AGENTS.md의 공통/프로젝트 지침 구성, 충돌과 참조 방식.
- 11: Skill 명세 및 지원 파일.
- 12: 문서 색인, 결정 및 작업 인계의 내용과 수명주기.
- 13: 검증 계약과 증거의 파일명, 형식 및 유효성.
- 14: fixture·과제·외부 판정 및 평가 결과 구조.
- 15: 적용 기록·백업·수동 복구 및 버전 관리.
- 16: 로컬 기록 보호, 실제 샌드박스·승인·격리 정책.

공식 Codex 문서: [AGENTS.md](https://learn.chatgpt.com/docs/agent-configuration/agents-md), [Skills](https://learn.chatgpt.com/docs/build-skills). 2026-12-12 확인. 프로젝트 Skill 발견 위치와 지침 적용의 제품 규칙은 공식 문서에 근거한다. core/, .ai-dev-kit/, evals/ 등의 경로 및 Git 정책은 이 프로젝트의 확정 설계다. 실제 사용자 PC, 파일 배치, 인코딩, Codex 동작 및 평가 격리는 아직 검증하지 않았다.
