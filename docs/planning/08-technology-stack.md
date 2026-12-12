# ai-dev-kit — 기술스택 및 실행 환경 선정

- 문서 ID: TECH-08
- 버전: v1.0
- 상태: 확정
- 확정일: 2026-12-12
- 작성 기준일: 2026-12-12
- 상위 문서: [프로젝트 개요](03-project-overview.md), [FR](04-functional-requirements.md), [NFR](05-non-functional-requirements.md), [MVP](06-mvp-scope.md), [시스템 아키텍처 v1.0](07-system-architecture.md)

## 1. 선정 목적

하네스 자체의 구성 기술, Codex 실행 환경, 평가용 프로젝트의 기술스택을 분리한다. 확정된 파일·문서 중심 아키텍처와 수동 적용 MVP 범위를 유지한다. 별도 런타임·서버·DB·설치 CLI·오케스트레이터는 기본 구성에 추가하지 않는다.

기술 선정은 확정된 설계 기준이며 사용자의 실제 설치 상태나 동작을 확인한 결과가 아니다. 현재 버전 번호를 추정하지 않고 구현 시 실제 환경에서 확인하고 기록한다.

## 2. 하네스 자체의 기술스택

| 영역 | 기술 | 역할 | 필수 범위 |
|---|---|---|---|
| 지침 및 문서 | UTF-8 Markdown | 공통 원칙, AGENTS.md, 프로젝트 계약, 상태·적용 기록 | 필수 |
| Skills | SKILL.md 및 YAML frontmatter | 이름·설명 및 작업 절차 정의, 필요한 참조 파일 | 필수 |
| 설계 시각화 | Mermaid | 아키텍처 및 흐름 표현 | 문서 작성용, 실행 의존성 아님 |
| 버전 관리 | Git | 기준 commit 선택, diff, 변경 이력, 상태 확인 | 필수 |
| 원본 저장소 | GitHub | 원본·설계 문서·협업 관리 | 원본 배포 및 관리용; 적용 후 지속 연결 불필요 |
| 실행 엔진 | 기존 Codex CLI | 지침·Skill 발견, 프로젝트 작업, 검증 명령 실행 | MVP 기준 클라이언트 |
| 작업 기록 | Markdown 및 로컬 파일 | 검증 증거, 작업 인계, 버전·적용 기록 | 필수 |
| 평가 로그 | JSONL 또는 실행 로그, Markdown 보고서 | 가능한 경우 CLI의 구조화 이벤트 및 외부 판정 수집 | 평가 시에만 사용 |
| 보조 코드 | 필요 시 Python 표준 라이브러리 | fixture 판정 또는 평가 결과 집계 등 작은 반복 작업 | 선택; 자동화 필요성 확인 후 도입 |

YAML frontmatter는 Skill 형식에 필요한 메타데이터다. 프로젝트 검증 계약을 JSON/YAML 설정 시스템으로 전환하는 것은 아니다. JSONL은 Codex가 제공할 수 있는 실행 로그의 형식이며, 자체 DB나 API를 도입한다는 뜻이 아니다.

하네스의 기본 적용 및 사용에는 Python·Java·Node.js 런타임을 별도로 강제하지 않는다. Codex 자체의 설치 전제는 공식 설치 방식에 따른다. 개별 프로젝트의 빌드 및 실행 의존성은 해당 프로젝트의 책임이다.

## 3. Codex 실행 환경

| 환경 | 지원 방향 | 이유 |
|---|---|---|
| Codex CLI | 최초 구현·실증 기준 | 로컬 작업, 실제 명령, 재현 가능한 실행 및 버전 기록 |
| ChatGPT 데스크톱 앱의 Codex | 추가 호환성 확인 대상 | 평소 개발 사용을 유지할 수 있으나 CLI 검증 결과를 자동으로 동일시하지 않음 |
| Codex IDE 확장 | 후속 호환성 확인 | IDE에 독립적인 공통 구성 유지 |
| Codex Cloud/Work 등 원격 환경 | MVP 검증 범위 밖 | 로컬 우선, 다른 파일·권한·환경 경계 |
| 다른 코딩 에이전트 | 후속 확장 | 기존 Codex Adapter와 공통 원본 분리 |

공식 문서에서 AGENTS.md, 프로젝트 Skills, Windows 네이티브 실행, WSL2 실행 및 비대화형 실행 지원을 확인했다. CLI의 codex exec와 --json은 평가 수집이 필요한 경우 사용할 후보이며 자체 평가 오케스트레이터를 만들 필요는 없다. 기본 사용은 평소처럼 대화형 Codex를 실행하는 방식이다.

Codex 버전 및 모델은 구현 당시 실제 설치 버전과 사용 가능한 모델을 확인해 평가 조건별로 고정·기록한다. 최신 버전 전체나 특정 모델 이름에 의존하는 지원을 약속하지 않는다. 자동 업데이트를 강제하지 않으며 평가 도중 버전 또는 모델이 바뀌면 해당 실행을 동일 조건으로 간주하지 않는다.

## 4. 운영체제 및 셸

| 환경 | MVP 확정 정책 |
|---|---|
| Windows 네이티브 | 최초 실증 대상으로 선정. 실제 OS 버전과 Codex 지원 조건을 확인한 후 실행 |
| PowerShell | Windows 기준 명령 환경. 실제 버전과 실행 가능 여부 기록 |
| Linux | 점진적 호환성 확인. 별도 지원 실증 후 지원 범위에 표시 |
| WSL2 | 네이티브 환경에서 지원 또는 격리 문제가 있을 때 선택적 대안 |
| macOS | 향후 필요 시 검증. 현재 지원 보장 없음 |

공식 Windows 안내는 네이티브 샌드박스와 WSL2 사용을 설명한다. 실제 기기의 OS 버전, 보안 정책, 샌드박스 종류 및 지원 조건은 로컬 점검으로 확인해야 한다. WSL2는 Windows와 별도 파일 경로·홈 디렉터리·인증·설정이 적용될 수 있는 실행 환경으로 취급한다. WSL2 검증을 Windows 네이티브 검증으로 표시하지 않는다. 네이티브 사용이 불가능하면 사유를 기록하고 대체 환경을 사용자와 합의한다.

공통 구성은 플랫폼 독립 상대 경로, UTF-8 Markdown, OS에 맞는 명령 예시를 사용한다. 셸별 문법을 구별하고 PowerShell 명령을 Bash에 그대로 실행하도록 요구하지 않는다. 경로 공백, 한글, 줄바꿈 차이, 대소문자 및 파일 접근 권한을 검증한다. .gitattributes 등의 구체 구성은 09단계에서 정한다.

## 5. 평가용 기술스택

MVP에서 두 가지 서로 다른 기술스택의 작은 fixture 프로젝트를 선정한다. 실제 서비스 구현이 목적이 아니므로 첫 실험에는 웹 프레임워크, DB, Docker, 네트워크 호출 및 불필요한 의존성을 제외한다.

| 구분 | Fixture A | Fixture B |
|---|---|---|
| 언어 | Java | Python |
| 기준 런타임 | OpenJDK 21 | CPython 3.12 |
| 구조 | 작은 순수 Java 애플리케이션 | 작은 순수 Python 애플리케이션 |
| 검증 도구 | javac/java 및 명시적인 실패 종료 코드를 반환하는 테스트 실행 클래스 | 표준 라이브러리 unittest |
| 의존성 | 표준 라이브러리 | 표준 라이브러리 |
| 주요 검증 | 컴파일, 기능 테스트, 예외·경계 조건 | 단위 테스트, 오류 처리, 회귀 |
| 외부 서비스 | 없음 | 없음 |

Java 21과 Python 3.12는 최신 버전이라고 주장하는 것이 아니라 초기 평가의 고정 기준으로 채택한다. 실제 JDK 배포판, 패치 버전 및 CPython 패치 버전은 설치 환경에서 확인 후 고정 기록한다. Java 테스트는 기본 비활성화될 수 있는 assert 키워드에 의존하지 않고 명시적 실패 판정 또는 검증된 테스트 프레임워크를 사용한다. 초기 비교에서는 컴파일 성공만으로 기능 통과를 판정하지 않는다.

Java와 Python은 정적 타입·컴파일 단계와 동적 타입·인터프리터 실행의 차이가 있고 서로 다른 프로젝트 계약을 사용하기 때문에 재사용성 확인에 적합하다. Spring Boot, FastAPI, React/TypeScript 등 실제 프레임워크 프로젝트로의 확대는 소규모 실증 후 진행한다. JUnit/Gradle/Maven, pytest 등도 해당 프로젝트에서 실제 필요할 때 활용한다.

### 검증 명령의 예시

다음 명령은 향후 작성할 fixture 구조를 가정한 예시이며 현재 저장소에 실행 대상 파일이 있다는 뜻이 아니다.

| 스택 | 검사 예시 |
|---|---|
| Java | `javac -encoding UTF-8 -d out src/Main.java tests/MainTest.java` |
| Java | `java -cp out MainTest` |
| Python | `python -m unittest discover -s tests -v` |

실제 패키지 경로, 컴파일 출력 디렉터리, 테스트 이름, 작업 디렉터리 및 실패 조건은 13~14단계에서 확정한다. Java의 컴파일 실패 시 다음 실행을 통과로 판정하지 않도록 명령별 결과를 확인한다. Python의 실행 명령은 실제 설치 환경에 맞춰 python 또는 py 등을 명시한다.

## 6. 검증 및 평가 도구

| 작업 | 초기 도구/방식 |
|---|---|
| 지침·Skill 발견 확인 | 새 Codex 세션, 지원되는 발견/호출 확인 및 행동 테스트 |
| 변경 및 충돌 확인 | Git status/diff, 파일 내용·해시 확인, 수동 검토 |
| 프로젝트 검증 | 각 fixture 및 대상 프로젝트의 기존 명령 |
| 평가 실행 | Codex CLI 대화형 또는 필요 시 비대화형 codex exec |
| 실행 증거 | 종료 코드, 실행 로그, Git diff, 외부 테스트 판정 |
| 결과 집계 | 수동 표/Markdown 우선; 필요 시 작은 Python 표준 라이브러리 스크립트 |
| 평가 환경 | 개별 복사본 또는 별도 Git checkout, 외부 판정 파일을 수정 범위 밖에서 관리 |

Git의 추적 파일 diff만으로 미추적·무시 파일·전역 설정 변경을 모두 확인할 수 없으므로 파일 보호 검증은 대상 목록 및 적용 전후 비교를 함께 수행한다. 동일 fixture revision에서 각각 별도 초기 상태를 준비하고 모델, 추론 설정, 도구 권한, 기본 지침 및 실행 한도를 가능한 동일하게 유지한다. 에이전트가 외부 평가 기준을 수정할 수 없도록 실제 평가 실행 권한과 작업 경계를 검증한다.

평가 시 별도의 API 키 구매나 유료 평가 플랫폼을 기본 요구하지 않는다. 기존 Codex 인증과 사용량 정책을 따른다. 추가 유료 실행은 예산 승인 이후에만 진행하며 자격증명 및 원시 로그의 저장·공개에 주의한다.

## 7. 개발 환경 확인 절차

구현 시작 시 아래 읽기 중심 명령을 실제 로컬 터미널에서 실행하여 버전과 사용 가능 여부를 확인한다. 이번 단계에서는 실행하지 않았다.

```powershell
$PSVersionTable.PSVersion
[System.Environment]::OSVersion.VersionString
git --version
codex --version
codex --help
codex exec --help
java -version
javac -version
python --version
```

Python 명령이 설치 환경과 다르면 적합한 실행 명령을 확인한다. 명령 실패 시 임의 설치·업데이트하지 않고 부족한 항목과 지원 조건을 기록한다. Codex 로그인 및 실제 샌드박스·승인 설정, 사용 가능한 모델, AGENTS.md와 Skills 발견 여부는 별도로 확인한다. 인증 파일, 토큰, 비밀값을 출력하거나 Git에 저장하지 않는다.

환경 기록에는 OS 및 빌드, 셸, Git, Codex 클라이언트 버전, 모델/추론 설정, 실제 권한 프로필, 평가 런타임 버전, 작업 디렉터리, 하네스 commit, fixture commit 및 확인 상태를 포함한다. 지원 상태는 검증됨/미검증/차단/범위 밖으로 구분한다.

## 8. CI 및 인프라

MVP 기본 적용에 CI, 배포 서버, 데이터베이스, Docker, 클라우드 호스팅이 필요하지 않다. 기존 대상 프로젝트가 가진 CI 및 빌드 도구는 그대로 사용한다. ai-dev-kit 자체의 GitHub Actions 추가는 MVP 자동화 범위 밖이며 필요성 확인 후 후속 단계에서 검토한다. GitHub 저장소는 원본과 이력 관리 용도이며 실제 개발 시 원본 저장소와의 상시 연결은 필요하지 않다.

향후 CLI나 자동 평가 실행기가 필요해지면 Python·TypeScript·기타 구현 언어를 실제 요구사항에 맞춰 비교한다. 현재 보조 Python 스크립트 선택 가능성을 미래 CLI 언어 확정으로 간주하지 않는다.

## 9. 기술 선정 확정

| ID | 결정 대상 | 확정 정책 |
|---|---|---|
| TD-01 | 하네스 코어 | Markdown, SKILL.md, Git/GitHub. 별도 애플리케이션 런타임 없음 |
| TD-02 | Codex 클라이언트 | CLI를 첫 실증 및 비교 평가 기준으로 사용, 데스크톱/IDE는 추가 확인 |
| TD-03 | OS 및 셸 | Windows 네이티브/PowerShell 우선, Linux 점진 검증, WSL2는 선택 대안 |
| TD-04 | 평가 기술스택 | OpenJDK 21 + CPython 3.12, 표준 라이브러리 기반 fixture 2종 |
| TD-05 | 평가 및 검증 도구 | 기존 테스트·Git diff·외부 판정·수동 집계 우선, 필요 시 codex exec/JSONL |
| TD-06 | 보조 자동화 | 필수 신규 런타임 없음, 필요한 작은 보조 코드만 Python 표준 라이브러리 우선 |

사용자가 TD-01~06을 모두 확정했다. 이전에 확정한 MVP·아키텍처 정책을 변경하지 않는다. 평가 반복 수, 예산 및 실제 모델·클라이언트 버전 등은 실증 전에 확정한다.

## 10. 추적 및 후속 단계

| 관련 기준 | 설계 반영 |
|---|---|
| FR-08-01~03 / MVP-08 | Codex CLI 기준과 제품별 연동 분리, 실제 로딩 및 지원 환경 확인 |
| NFR-02-01~02 | 필수 유료 인프라 및 추가 API 배제 |
| NFR-06-01 / MV-04 | Java와 Python에서 동일 공통 지침과 검증 절차 재사용 |
| NFR-07-01~03 / MV-08 | OS, 버전, 경로, 인코딩, 지원 도구 검증 |
| NFR-09-01~03 / MV-09 | 실행 증거와 통제된 비교 |
| MVP-07 / MV-01~03 | Git 기반 미리보기 및 백업·수동 복구 절차 |

09단계에서는 원본 저장소와 대상 프로젝트의 디렉터리 구조를 설계하고, 13~14단계에서는 fixture 테스트와 평가 과제·판정 기준을 구체화한다. 15~16단계에서는 안전한 적용 및 실제 권한 정책을 정의한다.

## 11. 공식 참고 자료 및 한계

- [Codex CLI](https://learn.chatgpt.com/docs/codex/cli)
- [Windows sandbox](https://learn.chatgpt.com/docs/windows/windows-sandbox)
- [WSL](https://learn.chatgpt.com/docs/windows/wsl)
- [Windows desktop app](https://learn.chatgpt.com/docs/windows/windows-app)
- [Non-interactive mode](https://learn.chatgpt.com/docs/non-interactive-mode)
- [AGENTS.md](https://learn.chatgpt.com/docs/agent-configuration/agents-md)
- [Build skills](https://learn.chatgpt.com/docs/build-skills)
- [Agent approvals and security](https://learn.chatgpt.com/docs/agent-approvals-security)
- [JDK 21 tool specifications](https://docs.oracle.com/en/java/javase/21/docs/specs/man/index.html)
- [Python 3.12 unittest](https://docs.python.org/3.12/library/unittest.html)

공식 자료 확인일: 2026-12-12. 공식 기능 지원과 ai-dev-kit의 실제 지원 판정은 구분한다. 사용자 로컬 환경, 설치 버전, 명령 실행, fixture 및 평가 결과는 아직 확인하지 않았다. 이번 단계에서는 기획 문서만 변경한다.
