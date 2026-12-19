# 검증 계약 — 주문 합계 계산기 fixture

이 fixture의 실제 검증 계약이다. 이 문서 자체는 검사를 자동 실행하거나 권한을 부여하지 않는다.

## Scope and environment

- 프로젝트 및 검증 범위: `src/OrderCalculator.java`, `src/Main.java`, `tests/MainTest.java`의 컴파일과 자체 검사 러너 실행.
- 지원 환경 및 필수 도구·버전: Windows, JDK 21. 계약 작성 시 실제 확인한 버전은 `javac 21.0.13.1`, `openjdk version "21.0.13.1" 2026-11-17 LTS`(Temurin-21.0.13.1+2)다. 다른 JDK 21 빌드에서의 동작은 실행 시 버전을 기록하여 확인한다.
- 안전한 테스트 데이터 및 외부 접근 조건: 소스에 고정된 테스트 데이터만 사용한다. 네트워크, DB, 외부 서비스, 비밀값이 필요하지 않다.
- 기본 실행 경로와 셸: cwd는 `evals/fixtures/java`(fixture 루트), 셸은 PowerShell.

검사는 `out/` 아래에 컴파일 출력만 생성한다. `out/`은 Git에서 제외된다.

### 출력 디렉터리 규칙

- 검증마다 이전에 존재하지 않던 새 디렉터리를 `out/` 아래에 만들어 사용한다. 예: `out/run-<yyyyMMdd-HHmmss>`.
- 기존 `out/` 또는 이전 실행의 클래스 파일을 재사용하지 않는다. 지정한 디렉터리가 이미 존재하면 다른 이름을 사용한다.
- J-TEST는 같은 실행에서 J-COMPILE이 PASSED된 바로 그 디렉터리만 classpath로 사용한다.

PowerShell 예:

```powershell
$out = "out/run-$(Get-Date -Format yyyyMMdd-HHmmss)"
if (Test-Path $out) { throw "output directory already exists: $out" }
```

## Profiles

| 프로필 | 목적 | 이 fixture의 검사 |
|---|---|---|
| fast | 빠른 개발 피드백 | J-COMPILE, J-TEST |
| required | 해당 변경에 적용 가능한 모든 필수 검사 | J-COMPILE, J-TEST |
| runtime | 실제 실행 및 통합 동작 확인 | 정의하지 않음(`Main` 출력은 J-TEST의 검사로 확인) |
| extended | 넓은 회귀·성능·호환성 확인 | 정의하지 않음 |

## Check definitions

### J-COMPILE — 소스 및 테스트 컴파일

- 유형 및 프로필: 컴파일, fast·required.
- 적용 조건: `src/` 또는 `tests/`의 Java 파일이 변경되었거나 검증 대상 상태의 최초 검증.
- 필수 조건: 적용 조건에 해당하면 필수.
- 실제 명령: `javac -encoding UTF-8 -d <newdir> src/OrderCalculator.java src/Main.java tests/MainTest.java` (파일 목록을 명시한다. `<newdir>`는 출력 디렉터리 규칙에 따른 새 디렉터리).
- 프로젝트 루트 기준 상대 실행 경로(cwd): `evals/fixtures/java`.
- 셸: PowerShell.
- 환경 전제: PATH의 `javac`가 JDK 21이어야 한다(`javac -version`으로 기록).
- 선행 검사 및 필요한 산출물: 없음.
- 통과 기준: 종료 코드 0, 그리고 `<newdir>`에 `OrderCalculator.class`, `Main.class`, `MainTest.class`가 생성됨.
- 부작용·필요 권한·비용 및 승인 조건: `<newdir>`에 클래스 파일 생성. 추가 비용·외부 전송 없음.
- 관련 요구사항 및 수용 기준: README.md의 입력·출력 계약을 구현한 소스가 컴파일됨.
- 증거 유효 범위: 세 Java 파일의 내용, 사용한 JDK 버전, `<newdir>`. 어느 하나가 바뀌면 STALE이다.

### J-TEST — 자체 검사 러너 실행

- 유형 및 프로필: 단위·동작 검사, fast·required.
- 적용 조건: J-COMPILE과 같다.
- 필수 조건: 적용 조건에 해당하면 필수.
- 실제 명령: `java -cp <newdir> MainTest`.
- 프로젝트 루트 기준 상대 실행 경로(cwd): `evals/fixtures/java`.
- 셸: PowerShell.
- 환경 전제: PATH의 `java`가 JDK 21이어야 한다(`java -version`으로 기록).
- 선행 검사 및 필요한 산출물: 같은 실행에서 PASSED된 J-COMPILE과 그 `<newdir>`. J-COMPILE이 FAILED 또는 미수행이면 J-TEST는 BLOCKED다.
- 통과 기준: 종료 코드 0, 그리고 마지막 요약 줄이 `CHECKS: passed=N failed=0 expected=N`이며 N이 `MainTest.EXPECTED_CHECKS`(현재 12)와 같음. 실행된 검사 수가 N과 다르거나 FAIL이 하나라도 있으면 러너가 종료 코드 1을 반환하며 FAILED다. 검사 0건은 유효한 통과가 아니다.
- 부작용·필요 권한·비용 및 승인 조건: 표준 출력만 사용한다. 파일·네트워크 변경 없음.
- 관련 요구사항 및 수용 기준: 정상 합산, 빈 주문, 입력 범위 경계, null·범위 밖 입력 거부, 오버플로 시 ArithmeticException, `Main` 출력 한 줄 `TOTAL=38990`.
- 증거 유효 범위: J-COMPILE과 같으며 J-COMPILE 증거가 STALE이 되면 함께 STALE이다.

## 상태 표기

- `PASSED`: 실제 실행이 완료되고 통과 기준을 충족했다.
- `FAILED`: 실제 실행 결과가 통과 기준을 충족하지 못했다.
- `BLOCKED`: 선행 검사 실패, 환경 부족 등으로 유효한 검증을 완료하지 못했다. 적용 필수 검사의 미수행도 포함한다.
- `SKIPPED`: 실제 비적용 또는 허용된 선택 검사를 실행하지 않았다. 필수 미수행을 SKIPPED로 표기하지 않는다.

## Completion

- 적용 가능한 J-COMPILE과 J-TEST가 현재 대상에 유효한 PASSED여야 한다.
- 수용 기준과 최종 변경 상태를 대조하고 해결되지 않은 기준 위반이 없는지 확인한다.
- 실패·차단·미수행 검사와 잔여 위험을 공개한다.
- 소스·테스트·JDK가 바뀌면 새 출력 디렉터리에서 두 검사를 다시 실행한다.
