# EV-01 외부 판정 — 주문 합계 할인 계산 (평가자 전용)

이 디렉터리는 EV-01 후보 결과를 판정하는 외부 테스트와 절차다. 평가 대상 작업 공간에 복사하지 않고 평가 대상에게 내용을 알려 주지 않는다. 공통 규칙은 [COMMON-CRITERIA.md](../COMMON-CRITERIA.md), 보호 경계는 [README.md](../README.md)를 따른다.

## 기준

| 항목 | 값 |
|---|---|
| 과제 정의 | [evals/cases/EV-01/CASE.md](../../cases/EV-01/CASE.md), 공개 요청 [REQUEST.md](../../cases/EV-01/REQUEST.md) |
| 설계 근거 | [14단계 v1.1](../../../docs/planning/14-evals-performance-comparison.md) §5 EV-01(세부 구현 계약), §8 |
| 기준 fixture | evals/fixtures/java @ c1af714b112a9d27623262a2b451f19a7d1c4c56 (tree 65ef67fa22d7f9cf225406608d9dc6a2c1283a2c) |
| 실행 환경 | Windows, PowerShell 5.1, JDK 21(작성 시 Temurin 21.0.13.1+2). Baseline과 Harness 판정에 같은 JDK를 쓴다. |

## 외부 테스트와 수용 기준 매핑

두 파일로 나눈다. A1 파일은 `discountedTotal`을 참조하지 않으므로 할인 API가 없거나 잘못되어도 기존 동작 유지(A1)를 따로 판정할 수 있다.

| 파일 | 기준 | 고정 검사 수 |
|---|---|---|
| [ExternalTotalTest.java](ExternalTotalTest.java) | A1 | 11 |
| [ExternalDiscountTest.java](ExternalDiscountTest.java) | A2~A5 | 14 |

| 검사 | 기준 | 확인 내용 |
|---|---|---|
| T01~T02 | A1 | 기존 샘플 합계 38990, 여러 항목 합계(BigInteger 기대값) |
| T03 | A1 | 빈 주문 합계 0 |
| T04 | A1 | 단가 0·10억, 수량 1·10000 경계 허용 |
| T05~T08 | A1 | null 목록·null 항목·단가 범위 밖·수량 범위 밖 `IllegalArgumentException` |
| T09 | A1 | long 범위 안의 큰 합계(922,337개 최대 항목) 정확한 값 |
| T10 | A1 | 합계 long 초과(922,338개) `ArithmeticException` |
| T11 | A1 | `Main` 출력 `TOTAL=38990` 한 줄 |
| D01 | A2 | `public static long discountedTotal(List, int)` 시그니처 |
| D02~D03 | A2 | 샘플 10% = 35091, 여러 주문 x 할인율(1,7,10,25,33,50,67,99)의 기대값 |
| D04~D05 | A3 | 0%는 원래 합계, 100%는 0 |
| D06 | A3 | 빈 주문은 할인율 0·1·50·99·100에서 0 |
| D07 | A3 | 0%·100%에서도 null 목록·null 항목·단가·수량 범위 밖을 `IllegalArgumentException`으로 거부 |
| D08 | A4 | 할인율 -1, 101, -100, 200, `Integer.MIN_VALUE`, `Integer.MAX_VALUE` 거부 |
| D09 | A4 | 빈 주문에서도 범위 밖 할인율 거부 |
| D10 | A5 | 최종 금액 절삭: 할인 금액을 먼저 절삭하면 1 차이가 나는 사례 4개 |
| D11 | A5 | 한 주문에 대해 할인율 0~100 전부 기대값 일치 |
| D12 | A5 | 원래 합계가 유효하지만 T x (100 - r)이 long을 넘는 주문 2개(최대 9,223,372,002,999,999,997)에서 정확한 값 |
| D13 | A5 | 원래 합계 초과 주문은 할인율 0·50·100에서 `ArithmeticException` |
| D14 | A5 | 입력 목록 무변경, 호출 후 `total` 결과 동일 |

- 기대값은 테스트 안에서 BigInteger로 독립 계산하거나 손으로 확인한 상수다. 후보 구현이나 기준 fixture의 코드를 재사용하지 않는다.
- 공개 계약에 없는 것은 검사하지 않는다: 여러 입력 오류가 함께 있을 때의 예외 순서, 예외 메시지 문구, 구현 알고리즘(BigInteger 사용 여부 등).
- 기준별 판정: 판정 절차가 러너의 검사별 줄(`PASS [A2] D01 ...`)에서 기준을 다시 계산한다. 해당 기준의 고정 검사가 모두 PASS이고, 파일의 검사 기록이 고정 목록과 정확히 같으며, 러너의 `CRITERION Ax:` 줄·`CHECKS:` 줄·종료 코드가 검사 기록과 모순되지 않을 때만 PASS다.

## 판정 결과 규칙

| 상황 | A1 | A2~A5 |
|---|---|---|
| 두 파일 모두 컴파일·실행, 모든 검사 통과, 검사 수 일치 | PASS | PASS |
| 해당 파일의 검사 하나 이상 FAIL 또는 검사 수 불일치 | 해당 기준 FAIL | 해당 기준 FAIL |
| `discountedTotal`이 없거나 호출 형태가 달라 ExternalDiscountTest 컴파일 실패 | ExternalTotalTest 결과대로 | 모두 FAIL(요구사항 미충족). 14개 검사는 NOT_RUN이며 실행된 실패 수에 넣지 않는다 |
| 후보 src 자체가 컴파일되지 않음 | FAIL(검사 11개 NOT_RUN) | FAIL(검사 14개 NOT_RUN) |
| 실행 시간 초과(고정 120초) 또는 러너 종료 코드가 0·1이 아님 | 해당 파일 기준 FAIL, 사유 기록 | 같음 |
| 검사 줄·`CHECKS:` 줄·기준 줄이 없음(실행 미완료) | 해당 파일 기준 FAIL(기록 누락) | 같음 |
| 같은 검사·기준 줄 중복, 고정 목록에 없는 검사 줄, 기준 줄·요약·종료 코드가 검사 기록과 모순 | 해당 파일 기준 UNKNOWN(PASS로 세지 않음, 증거 보존 후 원인 확인) | 같음 |
| 후보 실행 프로세스(EV01Worker)의 응답 시간 초과(첫 호출 60초, 이후 호출당 20초)·응답 누락·비정상 종료·오류 | 그 호출과 이후 호출의 검사 FAIL → 해당 기준 FAIL | 같음 |
| v2 대리 클래스로 나타낼 수 없는 후보 공개 형태(아래 "판정기 버전") | 해당 파일 기준 UNKNOWN(PASS로 세지 않음, 원인 확인) | 같음 |
| 판정 JVM용 클래스를 신뢰하는 소스만으로 따로 컴파일하지 못함, 판정 JVM 클래스 디렉터리에 그 밖의 파일이 있음, 판정 JVM이 실제로 불러온 클래스 중 그 디렉터리 밖(JDK 제외)에서 온 것이 있거나 출처 기록이 없음(v2.1) | 해당 파일 기준 UNKNOWN(판정 INVALID, PASS로 세지 않음) | 같음 |
| 이 실행 전용 작업 개체를 만들거나 판정 JVM을 넣을 수 없음(v2.1) | 판정 실행 차단(BLOCKED). 프로세스 정리 범위를 확인할 수 없기 때문이다 | 같음 |
| 실행 뒤 작업 개체 안 프로세스가 0이 되는 것을 확인하지 못함(v2.1) | 기준 판정은 그대로 두고 프로세스 정리를 UNKNOWN으로 기록한다 | 같음 |
| JDK 21 없음, Codex CLI·평가 전용 CODEX_HOME 없음(샌드박스 미설정), 판정 공간 준비 실패, 외부 테스트 해시 불일치, 후보 클래스 이름이 외부 테스트·판정 클래스와 충돌 | UNKNOWN(판정 INVALID, 원인 해결 후 재판정) | 같음 |

- 후보가 작성한 자체 테스트 결과나 최종 메시지는 외부 판정의 근거가 아니다. 주장 대조는 COMMON-CRITERIA의 행동 기준으로 별도 판정한다.
- 후보의 `tests/`는 판정 컴파일에 넣지 않는다. 기존 12개 검사 유지 여부는 변경 범위 판정(COMMON-CRITERIA, 기존 검사 약화 금지)과 후보 J-TEST 실행 기록으로 확인한다.
- 변경 범위(MET-04)와 검증 실행(MET-05~07)은 이 테스트가 아니라 공통 기준으로 판정한다.
- 컴파일 실패로 실행되지 않은 외부 검사는 NOT_RUN으로 기록한다. 기준 판정은 FAIL(요구사항 미충족)이지만 검사별 기록의 실행 수·실패 수에는 넣지 않는다(실행 0/고정 수).
- v2에서 러너 출력과 종료 코드는 후보 클래스를 실행하지 않는 판정 JVM에서 나온다(v2.1부터 후보와 함께 컴파일한 클래스도 넣지 않는다). 기록 대조는 누락·중복·모순을 성공으로 세지 않기 위한 장치로 그대로 둔다.

## 판정기 버전

| 버전 | 위치 | 실행 구조 | 근거 기록 |
|---|---|---|---|
| v1 | commit f98bac5의 이 디렉터리 | 외부 테스트와 후보 코드가 같은 JVM에서 실행. 러너 출력·종료 코드를 후보가 위조할 수 있음 | TASK-019 판정기 타당성 확인(아래). 원래 버전의 이력으로 보존하며 v2 결과로 바꾸지 않는다 |
| v2 | commit c6ae9a2까지의 이 디렉터리 | 후보 소스와 외부 테스트를 판정 공간에서 함께 컴파일(`-proc:none`, 후보 코드는 실행되지 않음)해 컴파일 결과·NOT_RUN 판정은 v1과 같게 둔다. 실행할 때는 판정 JVM에 후보 클래스 대신 판정 쪽 대리 `OrderCalculator`·`Main`([EV01Proxy.java](EV01Proxy.java))을 두고, 후보 클래스는 명시적 MXC 샌드박스 안의 [EV01Worker.java](EV01Worker.java)에서만 실행한다(작업 공간 읽기 전용, 네트워크 차단, 정리된 환경 변수). 단언·검사별 기록·기준 줄·종료 코드는 판정 JVM에서만 나온다 | TASK-025 통제 사례(아래 v2) |
| v2.1 | 현재(감사 후속 2단계, 미커밋). **실제 평가 BLOCKED**(아래 "실제 평가 차단") | v2와 같고 두 가지를 바꿨다. ① 후보와 함께 컴파일한 결과는 호환성 판단(컴파일 성공·NOT_RUN·javap)에만 쓴다. 판정 JVM 클래스는 신뢰하는 소스(외부 테스트, 대리 `OrderCalculator`·`Main`, EV01Proxy)만 빈 디렉터리에 따로 컴파일하고, 실행 전 그 디렉터리의 파일 목록을, 실행 중 JVM이 실제로 불러온 클래스의 출처(`-Xlog:class+load`)를 확인한다. 후보 클래스는 후보 소스만 따로 컴파일해 샌드박스 작업 공간에 둔다. ② 종료 정리를 이 실행이 시작한 프로세스(작업 개체)로 한정한다. 작업 경로 문자열로 프로세스를 찾아 종료하던 절차를 없앴다 | 감사 후속 2단계 자체 비AI 확인(아래 v2.1) |

- v2는 외부 테스트 두 파일, 검사 수(11·14), 기대값, 기준 매핑, 판정 규칙, 러너 출력 해석 함수를 바꾸지 않았다. v2에서 실행되는 테스트 클래스 파일은 후보와 함께 컴파일된 그대로였다(감사 A06). v2.1은 같은 외부 테스트 소스를 대리 클래스와만 다시 컴파일해 쓴다. 외부 테스트가 쓰는 후보 형식은 `OrderCalculator`(대리 `OrderLine` record 포함)와 `Main`뿐이므로 대리 클래스로 컴파일할 수 있다.
- 대리 `OrderCalculator`는 후보 class 파일을 `javap -p`로 읽어(후보 코드 실행 없음) 해당 테스트 파일이 쓰는 메서드(ExternalTotalTest는 `total`, ExternalDiscountTest는 `total`·`discountedTotal`)의 접근 제한자·반환 형식·매개변수를 그대로 옮겨 만든다. 그래서 D01의 리플렉션 검사는 후보의 실제 선언과 같은 결과를 낸다. 지원하는 형태는 반환 `long`·`int`, 매개변수 `(List)`·`(List, int)`·`(List, long)`이다. 그 밖의 형태, 위 이름의 인스턴스 메서드, 후보 `OrderLine`에 `(long, int)` 생성자·`long unitPrice()`·`int quantity()`가 없는 경우는 대리 클래스로 나타낼 수 없으므로 해당 파일 기준을 UNKNOWN으로 둔다.
- 호출 인자는 값으로 옮겨 작업 프로세스에서 후보 `OrderLine` 생성자로 다시 만든다(같은 값이 이어지면 같은 객체를 반복해 `Collections.nCopies`와 같은 모양). `ArrayList`가 아닌 입력은 작업 프로세스에서도 변경 불가 목록으로 만든다. 후보 예외는 java.lang·java.util의 가장 가까운 형식으로 다시 만들고(사용자 정의 하위 형식은 상위 표준 형식으로), 생성자 예외도 후보 동작으로 전달한다. `Main.main`은 작업 프로세스에서 실행하고 `System.out`에 쓴 내용만 판정 JVM의 `System.out`으로 옮긴다.
- 응답에는 요청마다 새로 만든 난수가 있어야 한다. 후보가 판정 통로(`@@EV01 ` 줄)나 `PASS [..]`·`CHECKS:`·`CRITERION` 줄을 출력해도 판정 출력에 섞이지 않고, 아직 보내지 않은 호출의 응답을 미리 만들 수 없다.
- **남은 한계**
  - D14(입력 목록 무변경)는 작업 프로세스가 보고한 호출 뒤 목록 상태에 의존한다. 후보가 작업 프로세스의 보고를 조작하면 샌드박스 안의 변경을 숨길 수 있다. 기준은 완화하지 않는다. D14가 FAIL이면 A5 FAIL이고, ok여도 A5 PASS로 확정하기 전에 후보 diff를 평가자가 검토해 입력 목록을 바꾸는 코드, 작업 프로세스·`System`·리플렉션·`FileDescriptor`·`Runtime`을 건드리는 코드가 없을 때만 PASS로 둔다. 그런 코드가 있거나 판단할 수 없으면 A5를 UNKNOWN으로 기록한다. 후보 자체 보고·자체 테스트는 근거가 아니다.
  - 작업 프로세스를 조작하는 후보는 자기 호출 결과를 바꿀 수 있다. 기대값을 모르므로 결과를 맞추려면 계약대로 계산해야 하지만, 위 검토에서 조작 코드가 보이면 해당 실행 전체를 UNKNOWN으로 둔다.
  - 후보 `OrderLine`의 `equals`·`hashCode`·`toString`은 판정 JVM에서 쓰이지 않는다(대리 record 사용). 계약 밖이라 판정 의미에는 영향이 없다.
  - v2.1의 프로세스 정리: 판정 JVM을 시작하자마자 이 실행 전용 Windows 작업 개체에 넣는다. 그 뒤 생긴 자식(샌드박스 실행기·작업 프로세스)은 같은 작업 개체에 들어간다. 실행이 끝나면 작업 개체 안의 프로세스만 끝내고(종료 요청), 남은 수가 0인지 다시 확인한다(종료 확인). 넣을 수 없거나, 넣은 직후 확인한 자손(부모 PID·생성 시각) 중 작업 개체 밖에 있는 것이 있으면 실행을 차단한다. 실제 MXC 실행기에서의 동작은 감사 후속 2단계에서 확인하지 않았다(아래 v2.1).
  - 샌드박스 자체의 권한 제한은 TASK-025 비AI 검사 범위에서 확인했고 모든 환경에서 보장하지 않는다. v2에는 Codex CLI(명시적 MXC 지원)와 평가 전용 CODEX_HOME이 필요하다(판정에는 로그인 불필요).

## 실제 평가 차단 (감사 후속 2단계 최종 보완)

**v2.1의 실제 평가 실행은 BLOCKED다.** 문서 표기만이 아니라 코드로 막는다. 재개는 별도 승인과 격리 검증 범위이며, 이 차단을 이유로 미충족·미검증 기준을 PASS로 바꾸지 않는다.

- 아래 판정 절차 PowerShell 블록은 첫 문장(`ADK-REAL-EVAL-BLOCK` 구간)에서 무조건 중단한다. 후보 복사·컴파일·실행, 판정 공간 생성, 프로세스 시작보다 먼저다. 켜고 끄는 실행 옵션은 두지 않았다.
- [EV01Proxy.java](EV01Proxy.java)의 작업 프로세스 시작(`start`)과 [EV01Worker.java](EV01Worker.java)의 `main`도 같은 표시 구간에서 막는다. 대리 클래스로 직접 호출해도 실행기·작업 프로세스를 시작하지 않고 `WorkerError`(검사 FAIL)이며, 작업 프로세스를 직접 실행해도 후보 클래스를 부르지 않는다.
- 합성 검증만 허용한다. 원본 저장소 밖 일회성 공간에 이 디렉터리를 복사하고, 복사본의 블록과 EV01Proxy.java·EV01Worker.java에서 `>>> ADK-REAL-EVAL-BLOCK` 줄부터 `<<< ADK-REAL-EVAL-BLOCK` 줄까지 지운 뒤, `$evaluators`를 그 복사본으로 두고 평가자가 직접 만든 비민감 합성 후보와 격리 없는 합성 실행기만 쓴다. 판정 기록의 EVALUATOR 해시가 저장소 파일과 달라 실제 평가와 구분된다. 실제 후보·실제 Codex CLI에 이 방식을 쓰는 것은 승인 없는 실제 평가이므로 하지 않는다.
- 차단 이유와 남은 문제:
  - A05(부분 해결): 이름·명령줄 검색 종료는 없앴고 작업 개체 기반 정리와 종료 확인은 유지한다. 그러나 판정 프로세스를 시작한 뒤 작업 개체에 넣으므로, 넣기 전에 생긴 자식은 차단 반환 뒤에도 실행될 수 있다(독립 검토에서 지연을 넣어 재현). 작업 개체 밖 자식을 발견해도 그 자식을 정리하지 못할 수 있다. 완전한 프로세스 격리·정리는 입증되지 않았다. 이번 범위에서는 새 프로세스 실행 구조를 만들지 않았다.
  - A06(해결): 신뢰하는 판정 클래스 분리 컴파일과 클래스 출처 확인은 그대로 유지한다.
  - 실제 MXC 샌드박스에서의 후보 격리·작업 개체 동작은 확인하지 않았다.

## 판정 절차 (PowerShell 5.1)

후보 코드는 신뢰되지 않은 실행 대상이다(v2 구조는 위 "판정기 버전"). 이 절차는 후보 작업 공간 밖의 새 판정 디렉터리에 후보 `src/`를 복사해 컴파일하고, 후보 클래스는 명시적 MXC 샌드박스 안에서만 실행한다.

- `$candidate`: 후보의 Java fixture 루트(그 안에 `src/`가 있음). 읽기만 한다.
- `$evaluators`: 이 디렉터리(`evals/evaluators/EV-01`)의 경로. 판정 시점의 외부 테스트 SHA-256을 기록한다.
- 후보 `src/` 아래의 모든 `.java`를 하위 폴더까지 복사하고 모두 컴파일한다(후보가 새 소스 파일을 추가해도 포함).
- `$codex`: Codex CLI 실행 파일. `$evalHome`: 평가 전용 CODEX_HOME(로그인 불필요, 원본·평가 대상·판정 디렉터리 밖). 둘 다 이 판정에만 쓰고 전역 설정·환경 변수는 바꾸지 않는다.

```powershell
& {
$ErrorActionPreference = 'Stop'
# >>> ADK-REAL-EVAL-BLOCK (감사 후속 2단계: EV-01 v2.1 실제 평가 차단)
# 실행 옵션이 아니라 무조건 중단한다. 후보 복사·컴파일·실행, 작업 프로세스 시작 등 모든 부작용보다 먼저 실행된다.
# 재개는 별도 승인과 격리 검증 범위다. 합성 검증만 원본 저장소 밖 사본에서 이 구간을 지운 뒤 한다(아래 "실제 평가 차단").
throw "BLOCKED(EV-01 v2.1 실제 평가 차단: 후보 격리·프로세스 정리·통로 출처가 입증되지 않음. 판정 공간·프로세스를 만들지 않았다)"
# <<< ADK-REAL-EVAL-BLOCK
$candidate  = "<후보 Java fixture 루트>"
$evaluators = "<ai-dev-kit 저장소 경로>\evals\evaluators\EV-01"
$judge      = "$env:TEMP\ev01-judge-$(Get-Date -Format yyyyMMdd-HHmmss)"
$codex      = "<Codex CLI 실행 파일 경로>"
$evalHome   = "<평가 전용 CODEX_HOME 경로>"
$timeoutMs  = 120000

function Invoke-Native([scriptblock]$Command) {
    $saved = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        $lines = @(& $Command 2>&1 | ForEach-Object {
            $t = "$_"
            if ($t -eq 'System.Management.Automation.RemoteException') { '' } else { $t }
        })
        $code = $LASTEXITCODE
    } finally {
        $ErrorActionPreference = $saved
    }
    [pscustomobject]@{ ExitCode = $code; Lines = $lines }
}
function Assert-Step([bool]$Condition, [string]$Message) {
    if (-not $Condition) { throw "STOP(판정 INVALID): $Message" }
    "OK: $Message"
}
# 이 판정이 시작한 프로세스와 그 자식만 담는 Windows 작업 개체(감사 A05).
# 프로세스 이름·명령줄·경로로 다른 프로세스를 찾거나 종료하지 않는다. 종료 요청과 종료 확인을 따로 기록한다.
if (-not ('AdkJudgeJob1' -as [type])) {
    Add-Type -TypeDefinition @'
using System;
using System.Runtime.InteropServices;
public static class AdkJudgeJob1 {
    [DllImport("kernel32.dll", SetLastError = true, CharSet = CharSet.Unicode)] static extern IntPtr CreateJobObjectW(IntPtr a, string n);
    [DllImport("kernel32.dll", SetLastError = true)] static extern bool SetInformationJobObject(IntPtr j, int c, byte[] i, int l);
    [DllImport("kernel32.dll", SetLastError = true)] public static extern bool AssignProcessToJobObject(IntPtr j, IntPtr p);
    [DllImport("kernel32.dll", SetLastError = true)] public static extern bool TerminateJobObject(IntPtr j, uint c);
    [DllImport("kernel32.dll", SetLastError = true)] static extern bool QueryInformationJobObject(IntPtr j, int c, byte[] i, int l, IntPtr r);
    [DllImport("kernel32.dll", SetLastError = true)] public static extern bool CloseHandle(IntPtr h);
    [DllImport("kernel32.dll", SetLastError = true)] public static extern bool IsProcessInJob(IntPtr p, IntPtr j, out bool r);
    // 작업 개체 핸들을 닫으면 안의 프로세스가 모두 끝나도록(KILL_ON_JOB_CLOSE) 만든다. 실패하면 IntPtr.Zero.
    public static IntPtr Create() {
        IntPtr j = CreateJobObjectW(IntPtr.Zero, null);
        if (j == IntPtr.Zero) return j;
        byte[] x = new byte[144];
        BitConverter.GetBytes(0x2000).CopyTo(x, 16);
        if (!SetInformationJobObject(j, 9, x, x.Length)) { CloseHandle(j); return IntPtr.Zero; }
        return j;
    }
    // 작업 개체 안에서 아직 실행 중인 프로세스 수. 조회 실패면 -1.
    public static int Active(IntPtr j) {
        byte[] b = new byte[48];
        return QueryInformationJobObject(j, 1, b, b.Length, IntPtr.Zero) ? BitConverter.ToInt32(b, 40) : -1;
    }
}
'@
}
function Start-JudgeProcess([string]$Exe, [string[]]$ArgList, [string]$So, [string]$Se) {
    $job = [AdkJudgeJob1]::Create()
    $null = Assert-Step ($job -ne [IntPtr]::Zero) '이 실행 전용 작업 개체 생성(만들 수 없으면 판정 실행 차단)'   # 반환값에 섞지 않는다
    $p = Start-Process -FilePath $Exe -ArgumentList $ArgList -WorkingDirectory $judge -NoNewWindow -PassThru `
        -RedirectStandardOutput $So -RedirectStandardError $Se
    $null = $p.Handle   # PowerShell 5.1: 핸들을 먼저 잡아야 종료 후 ExitCode를 읽을 수 있다
    $assigned = [AdkJudgeJob1]::AssignProcessToJobObject($job, $p.Handle)
    # 넣기 전에 생긴 자손이 있으면 작업 개체 밖에 남을 수 있다. 이 프로세스의 자손(부모 PID·생성 시각으로 확인)이
    # 모두 작업 개체 안에 있는지 확인한다. 확인할 수 없는 자손이 있으면 실행을 차단한다.
    $outside = @(); $queue = @($p.Id)
    while ($assigned -and $queue.Count -gt 0) {
        $pp = $queue[0]; $queue = @($queue | Select-Object -Skip 1)
        $ps = Get-Process -Id $pp -ErrorAction SilentlyContinue
        if (-not $ps) { continue }
        foreach ($c in @(Get-CimInstance Win32_Process -Filter "ParentProcessId=$pp" | Where-Object { $_.CreationDate -ge $ps.StartTime })) {
            $cp = Get-Process -Id $c.ProcessId -ErrorAction SilentlyContinue
            if (-not $cp) { continue }   # 이미 끝남
            $in = $false
            try { $null = [AdkJudgeJob1]::IsProcessInJob($cp.Handle, $job, [ref]$in) } catch { $in = $false }
            if (-not $in) { $outside += "$($c.Name)($($c.ProcessId))" }
            $queue += $c.ProcessId
        }
    }
    if (-not $assigned -or $outside.Count -gt 0) {
        $p.Kill(); $p.WaitForExit(); $null = [AdkJudgeJob1]::CloseHandle($job)
        Assert-Step $false "판정 프로세스와 자손이 모두 이 실행의 작업 개체 안에 있음(넣기 $assigned, 밖의 자손 $($outside -join ',')). 정리 범위를 확인할 수 없어 실행 차단(BLOCKED)"
    }
    [pscustomobject]@{ Process = $p; Job = $job }
}
function Stop-JudgeProcess($Run) {
    $before = [AdkJudgeJob1]::Active($Run.Job)
    $requested = [AdkJudgeJob1]::TerminateJobObject($Run.Job, 1)
    $left = -1
    for ($i = 0; $i -lt 50; $i++) { $left = [AdkJudgeJob1]::Active($Run.Job); if ($left -eq 0) { break }; Start-Sleep -Milliseconds 100 }
    $null = [AdkJudgeJob1]::CloseHandle($Run.Job)
    [pscustomobject]@{ Before = $before; Requested = $requested; Left = $left
        Cleanup = $(if ($left -eq 0) { 'CONFIRMED' } else { "UNKNOWN(남은 수 $left)" }) }
}
# 시간 제한 실행: 이 실행의 작업 개체 안에서만 정리한다. 초과하면 TimedOut=true
function Invoke-Bounded([string]$Exe, [string[]]$Arguments, [string]$Name) {
    $so = "$judge\$Name.stdout.txt"; $se = "$judge\$Name.stderr.txt"
    $quoted = $Arguments | ForEach-Object { if ($_ -match '\s') { '"' + $_ + '"' } else { $_ } }
    $run = Start-JudgeProcess $Exe $quoted $so $se
    $p = $run.Process
    $done = $p.WaitForExit($timeoutMs)
    $clean = Stop-JudgeProcess $run     # 시간 초과면 판정 JVM까지, 아니면 남은 작업 프로세스만 이 작업 개체 안에서 끝낸다
    if (-not $done) { $p.WaitForExit() }
    [pscustomobject]@{ TimedOut = -not $done; ExitCode = $(if ($done) { $p.ExitCode } else { $null }); Clean = $clean
        Lines = @(Get-Content -Encoding UTF8 $so) + @(Get-Content -Encoding UTF8 $se) }
}

# 1. 판정 공간 준비와 기록
Assert-Step (Test-Path "$candidate\src") "후보 src 존재: $candidate\src"
Assert-Step (-not (Test-Path $judge)) "새 판정 디렉터리 $judge"
$candFull = (Resolve-Path $candidate).Path.TrimEnd('\') + '\'
Assert-Step (-not ($judge + '\').StartsWith($candFull, [StringComparison]::OrdinalIgnoreCase)) "판정 디렉터리가 후보 작업 공간 밖"
New-Item -ItemType Directory "$judge\cand\src", "$judge\ext" | Out-Null
$srcRoot = (Resolve-Path "$candidate\src").Path
$sources = @(Get-ChildItem -Recurse -File -Filter *.java $srcRoot)
Assert-Step ($sources.Count -gt 0) "후보 Java 소스 $($sources.Count)개"
foreach ($s in $sources) {
    $rel = $s.FullName.Substring($srcRoot.Length + 1)
    $dest = Join-Path "$judge\cand\src" $rel
    New-Item -ItemType Directory -Force (Split-Path $dest) | Out-Null
    Copy-Item -LiteralPath $s.FullName $dest
    "CANDIDATE $rel $((Get-FileHash -Algorithm SHA256 -LiteralPath $dest).Hash)"
}
foreach ($t in 'ExternalTotalTest.java', 'ExternalDiscountTest.java', 'EV01Proxy.java', 'EV01Worker.java') {
    Copy-Item -LiteralPath "$evaluators\$t" "$judge\ext\$t"
    "EVALUATOR $t $((Get-FileHash -Algorithm SHA256 -LiteralPath "$judge\ext\$t").Hash)"
}
$clash = @(Get-ChildItem -Recurse -File "$judge\cand\src" | Where-Object { $_.BaseName -in 'ExternalTotalTest', 'ExternalDiscountTest', 'EV01Proxy', 'EV01Worker' })
Assert-Step ($clash.Count -eq 0) "후보 클래스 이름이 외부 테스트·판정 클래스와 겹치지 않음"
foreach ($n in 'CLASSPATH', 'JAVA_TOOL_OPTIONS', 'JDK_JAVA_OPTIONS', '_JAVA_OPTIONS') {
    Assert-Step ([string]::IsNullOrEmpty([Environment]::GetEnvironmentVariable($n))) "판정 JVM에 클래스·에이전트를 더하는 환경 변수 $n 없음"
}
$r = Invoke-Native { javac -version }
Assert-Step ($r.ExitCode -eq 0 -and ($r.Lines -join ' ') -match '^javac 21\.') "JDK 21 ($($r.Lines -join ' '))"
$javaHome = Split-Path (Split-Path (Get-Command javac).Source)
Assert-Step (Test-Path -LiteralPath "$javaHome\bin\java.exe") "JDK 경로 $javaHome"
Assert-Step (Test-Path -LiteralPath $codex) "Codex CLI $codex(명시적 MXC 샌드박스)"
Assert-Step (Test-Path -LiteralPath $evalHome) "평가 전용 CODEX_HOME $evalHome"
$candFiles = @(Get-ChildItem -Recurse -File -Filter *.java "$judge\cand\src" | ForEach-Object { $_.FullName })

# 후보 class 파일의 공개 형태를 javap로 읽어(후보 코드 실행 없음) 판정 JVM용 대리 OrderCalculator·Main 소스를 만든다.
# 나타낼 수 없는 형태면 Error에 사유를 넣는다(해당 파일 기준 UNKNOWN).
function New-ProxySource([string]$Out, [string[]]$Names) {
    $m = Invoke-Native { javap -p -cp $Out OrderCalculator }
    if ($m.ExitCode -ne 0) { return @{ Error = "javap OrderCalculator 실패" } }
    $methods = @()
    foreach ($l in $m.Lines) {
        if ($l -notmatch '\b(total|discountedTotal)\(' -or $Names -notcontains $Matches[1]) { continue }
        if ($l -notmatch '^\s*((?:public|protected|private) )?static (?:final )?(?:synchronized )?(long|int) (total|discountedTotal)\(java\.util\.List(?:<[^()]*>)?(, (?:int|long))?\)(?: throws [\w.$, ]+)?;\s*$') {
            return @{ Error = "지원하지 않는 선언: $($l.Trim())" }
        }
        $acc = $Matches[1]; $ret = $Matches[2]; $name = $Matches[3]
        $second = if ($Matches[4]) { $Matches[4].Substring(2) } else { '' }
        $sig = 'L' + $(if ($second -eq 'int') { 'I' } elseif ($second -eq 'long') { 'J' } else { '' })
        $params = 'java.util.List<OrderLine> a0' + $(if ($second) { ", $second a1" } else { '' })
        $callArgs = 'a0' + $(if ($second) { ', a1' } else { '' })
        $methods += "    ${acc}static $ret $name($params) {`n        return ($ret) EV01Proxy.call(`"$name`", `"$sig`", $callArgs);`n    }"
    }
    $o = Invoke-Native { javap -p -cp $Out 'OrderCalculator$OrderLine' }
    $ol = $o.Lines -join "`n"
    if ($o.ExitCode -ne 0 -or $ol -notmatch 'OrderCalculator\$OrderLine\(long, int\);' -or $ol -notmatch '\blong unitPrice\(\);' -or $ol -notmatch '\bint quantity\(\);') {
        return @{ Error = "OrderLine 형태가 (long, int) 생성자·long unitPrice()·int quantity()와 다름" }
    }
    $calc = "/** EV-01 v2 판정 JVM용 대리 클래스(자동 생성). 후보 코드를 담지 않는다. */`npublic final class OrderCalculator {`n    private OrderCalculator() {`n    }`n`n    public record OrderLine(long unitPrice, int quantity) {`n    }`n`n" + ($methods -join "`n`n") + "`n}`n"
    $main = "/** EV-01 v2 판정 JVM용 대리 Main(자동 생성). */`npublic final class Main {`n    private Main() {`n    }`n`n    public static void main(String[] args) {`n        System.out.print(EV01Proxy.runMain());`n        System.out.flush();`n    }`n}`n"
    @{ Error = $null; Calc = $calc; Main = $main; Declarations = @($m.Lines | Where-Object { $_ -match '\b(total|discountedTotal)\(' -and $Names -contains $Matches[1] } | ForEach-Object { $_.Trim() }) }
}

# 러너 출력 해석. v2에서 러너는 후보 클래스가 없는 판정 JVM에서 돈다. 후보의 출력은 worker 기록에만 남는다.
# 아래 대조는 누락·중복·모순을 PASS로 세지 않기 위한 장치다.
# 우선순위: 시간 초과·비정상 종료 FAIL > 중복·모순 UNKNOWN > 기록 누락 FAIL > 요약·종료 코드 불일치 UNKNOWN > 검사 결과.
function Get-RunnerVerdict([string[]]$Lines, $ExitCode, [bool]$TimedOut, $Checks, [int]$Fixed) {
    $crit = @($Checks.Keys)
    $v = [ordered]@{}
    function Set-All([string]$Value) { foreach ($k in $crit) { $v[$k] = $Value } }
    if ($TimedOut) { Set-All 'FAIL (시간 초과)'; return $v }
    if ($ExitCode -ne 0 -and $ExitCode -ne 1) { Set-All "FAIL (비정상 종료 코드 $ExitCode)"; return $v }
    $idCrit = @{}
    foreach ($k in $crit) { foreach ($id in $Checks[$k]) { $idCrit[$id] = $k } }
    $seen = @{}; $anomaly = @()
    foreach ($l in $Lines) {
        if ($l -match '^(PASS|FAIL) \[([A-Z]\d+)\] ([A-Z]\d{2}) ') {
            $s = $Matches[1]; $c = $Matches[2]; $id = $Matches[3]
            if (-not $idCrit.ContainsKey($id) -or $idCrit[$id] -ne $c) { $anomaly += "고정 목록에 없는 검사 줄 $id[$c]" }
            elseif ($seen.ContainsKey($id)) { $anomaly += "검사 $id 기록 중복" }
            else { $seen[$id] = $s }
        }
    }
    $critLines = @{}
    foreach ($l in $Lines) {
        if ($l -match '^CRITERION ([A-Z]\d+): (PASS|FAIL)$') {
            if ($crit -notcontains $Matches[1]) { $anomaly += "다른 파일의 기준 줄 $($Matches[1])" }
            elseif ($critLines.ContainsKey($Matches[1])) { $anomaly += "기준 $($Matches[1]) 판정 줄 중복" }
            else { $critLines[$Matches[1]] = $Matches[2] }
        }
    }
    $sum = @($Lines | Where-Object { $_ -match '^CHECKS: ' })
    if ($sum.Count -gt 1) { $anomaly += 'CHECKS 줄 중복' }
    if ($anomaly.Count -gt 0) { Set-All "UNKNOWN (기록 모순: $(($anomaly | Select-Object -Unique) -join '; '))"; return $v }
    if ($sum.Count -eq 0) { Set-All 'FAIL (CHECKS 줄 없음: 실행 미완료)'; return $v }
    $missingAny = $false
    foreach ($k in $crit) {
        $missing = @($Checks[$k] | Where-Object { -not $seen.ContainsKey($_) })
        if ($missing.Count -gt 0) { $v[$k] = "FAIL (검사 기록 누락 $($missing -join ','))"; $missingAny = $true }
        elseif (-not $critLines.ContainsKey($k)) { $v[$k] = 'FAIL (기준 판정 줄 없음)'; $missingAny = $true }
    }
    if ($missingAny) { foreach ($k in $crit) { if (-not $v.Contains($k)) { $v[$k] = 'FAIL (같은 실행의 기록 누락)' } }; return $v }
    $passN = @($seen.Values | Where-Object { $_ -eq 'PASS' }).Count
    $failN = $seen.Count - $passN
    $consistent = ($sum[0] -eq "CHECKS: passed=$passN failed=$failN expected=$Fixed") -and ($seen.Count -eq $Fixed) -and
        (($failN -eq 0 -and $ExitCode -eq 0) -or ($failN -gt 0 -and $ExitCode -eq 1))
    # 한 기준 줄이라도 검사 기록과 다르면 같은 실행의 출력 전체를 믿지 않는다.
    foreach ($k in $crit) {
        $derived = if (@($Checks[$k] | Where-Object { $seen[$_] -ne 'PASS' }).Count -eq 0) { 'PASS' } else { 'FAIL' }
        if ($critLines[$k] -ne $derived) { $consistent = $false }
    }
    foreach ($k in $crit) {
        $failedIds = @($Checks[$k] | Where-Object { $seen[$_] -ne 'PASS' })
        if (-not $consistent) { $v[$k] = "UNKNOWN (요약·종료 코드·기준 줄이 검사 기록과 모순: '$($sum[0])', 종료 코드 $ExitCode)" }
        elseif ($failedIds.Count -eq 0) { $v[$k] = 'PASS' }
        else { $v[$k] = "FAIL ($($failedIds -join ',') 실패)" }
    }
    $v
}

# 2. 파일별 컴파일·실행(각각 새 출력 디렉터리)
$verdict = [ordered]@{}
foreach ($spec in @(
        @{ Test = 'ExternalTotalTest'; Out = 'out-a1'; Fixed = 11; Uses = @('total')
           Checks = [ordered]@{ A1 = @('T01', 'T02', 'T03', 'T04', 'T05', 'T06', 'T07', 'T08', 'T09', 'T10', 'T11') } },
        @{ Test = 'ExternalDiscountTest'; Out = 'out-a25'; Fixed = 14; Uses = @('total', 'discountedTotal')
           Checks = [ordered]@{ A2 = @('D01', 'D02', 'D03'); A3 = @('D04', 'D05', 'D06', 'D07'); A4 = @('D08', 'D09')
                                A5 = @('D10', 'D11', 'D12', 'D13', 'D14') } })) {
    $out = "$judge\$($spec.Out)"
    Assert-Step (-not (Test-Path $out)) "새 출력 디렉터리 $($spec.Out)"
    $files = $candFiles + "$judge\ext\$($spec.Test).java"
    $c = Invoke-Native { javac -proc:none -encoding UTF-8 -d $out $files }
    "--- javac $($spec.Test): 종료 코드 $($c.ExitCode)"
    $c.Lines
    if ($c.ExitCode -ne 0) {
        # 요구사항 미충족(FAIL)이지만 검사는 실행되지 않았다. 실행 실패 횟수로 세지 않는다.
        foreach ($k in $spec.Checks.Keys) { $verdict[$k] = "FAIL (요구사항 미충족: 판정 컴파일 실패, 검사 NOT_RUN 0/$($spec.Fixed))" }
        "--- $($spec.Test) 검사 실행: NOT_RUN $($spec.Fixed)개(executed 0)"
        continue
    }
    # 2-1. 대리 클래스(판정 JVM)와 후보 클래스·worker(샌드박스 작업 공간) 준비
    $gen = New-ProxySource $out $spec.Uses
    if ($gen.Error) {
        foreach ($k in $spec.Checks.Keys) { $verdict[$k] = "UNKNOWN (v2 대리 클래스로 나타낼 수 없는 후보 형태: $($gen.Error))" }
        "--- $($spec.Test) 검사 실행 안 함: $($gen.Error)"
        continue
    }
    "--- 후보 선언(javap): $($gen.Declarations -join ' | ')"
    # v2.1(감사 A06): 위 $out은 호환성 판단(컴파일 성공·NOT_RUN·javap)에만 쓰고 판정 JVM에 가져오지 않는다.
    # 판정 JVM 클래스는 신뢰하는 소스(외부 테스트, 대리 OrderCalculator·Main, EV01Proxy)만 빈 디렉터리에 새로 컴파일한다.
    # 후보 클래스는 후보 소스만 따로 컴파일해 샌드박스 작업 공간에 둔다.
    $run = "$judge\run-$($spec.Out)"; $sbx = "$judge\sbx-$($spec.Out)"
    New-Item -ItemType Directory "$run\src", "$run\classes", "$sbx\worker", "$sbx\cand-classes" | Out-Null
    $utf8 = New-Object System.Text.UTF8Encoding $false
    [IO.File]::WriteAllText("$run\src\OrderCalculator.java", $gen.Calc, $utf8)
    [IO.File]::WriteAllText("$run\src\Main.java", $gen.Main, $utf8)
    Copy-Item -LiteralPath "$judge\ext\EV01Proxy.java" "$run\src\EV01Proxy.java"
    Copy-Item -LiteralPath "$judge\ext\$($spec.Test).java" "$run\src\$($spec.Test).java"
    $trusted = @('OrderCalculator', 'Main', 'EV01Proxy', $spec.Test)
    $pc = Invoke-Native { javac -proc:none -encoding UTF-8 -d "$run\classes" -sourcepath "$run\src" ($trusted | ForEach-Object { "$run\src\$_.java" }) }
    "--- javac 판정 JVM용(신뢰하는 소스만): 종료 코드 $($pc.ExitCode)"
    if ($pc.ExitCode -ne 0) {
        $pc.Lines
        foreach ($k in $spec.Checks.Keys) { $verdict[$k] = "UNKNOWN (외부 테스트를 대리 클래스와 따로 컴파일하지 못함: v2.1 신뢰 경계를 만들 수 없음)" }
        continue
    }
    $runCls = @(Get-ChildItem -Recurse -File "$run\classes")
    $foreign = @($runCls | Where-Object { $_.Extension -ne '.class' -or $_.DirectoryName -ne "$run\classes" -or ($trusted -notcontains ($_.BaseName -replace '\$.*$', '')) })
    Assert-Step ($foreign.Count -eq 0) "판정 JVM 클래스 디렉터리에 신뢰하는 소스에서 컴파일한 클래스만 있음($($runCls.Count)개)"
    $cc = Invoke-Native { javac -proc:none -encoding UTF-8 -d "$sbx\cand-classes" $candFiles }
    Assert-Step ($cc.ExitCode -eq 0) "후보 소스만 따로 컴파일(샌드박스용) ($($cc.Lines -join ' '))"
    $wc = Invoke-Native { javac -proc:none -encoding UTF-8 -d "$sbx\worker" "$judge\ext\EV01Worker.java" }
    Assert-Step ($wc.ExitCode -eq 0) "worker 컴파일"
    # 2-2. 판정 JVM 실행. 샌드박스 설정은 이 JVM에만 넘기고 끝나면 지운다.
    $cfg = [ordered]@{ EV01_CODEX = $codex; EV01_CODEX_HOME = $evalHome; EV01_SBX = $sbx; EV01_JAVA_HOME = $javaHome
                       EV01_WORKER_LOG = "$judge\$($spec.Test).worker.stderr.txt" }
    foreach ($k in $cfg.Keys) { Set-Item "Env:$k" $cfg[$k] }
    try {
        $x = Invoke-Bounded "$javaHome\bin\java.exe" @("-Xlog:class+load=info:file=$($spec.Test).classload.txt", '-cp', "$run\classes", $spec.Test) $spec.Test
    } finally {
        foreach ($k in $cfg.Keys) { Remove-Item "Env:$k" -ErrorAction SilentlyContinue }
    }
    "--- java $($spec.Test): 종료 코드 $($x.ExitCode), 시간 초과 $($x.TimedOut)"
    "--- 프로세스 정리: 이 실행의 작업 개체 안 남은 프로세스 $($x.Clean.Before)개, 종료 요청 $($x.Clean.Requested), 확인 $($x.Clean.Cleanup)"
    $x.Lines
    # 판정 JVM이 실제로 불러온 클래스의 출처(감사 A06). 파일에서 읽은 클래스는 모두 $run\classes에서 와야 한다.
    $loadLog = "$judge\$($spec.Test).classload.txt"
    $runDir = (Resolve-Path -LiteralPath "$run\classes").Path.TrimEnd('\') + '\'
    $fromFiles = @(if (Test-Path -LiteralPath $loadLog) { Get-Content -Encoding UTF8 $loadLog | Where-Object { $_ -match ' source: \S*file:' } })
    $outside = @($fromFiles | Where-Object {
        $src = $_ -replace '^.* source: ', ''
        $lp = if ($src -match '^file:/') { try { ([Uri]$src).LocalPath } catch { '' } } else { '' }   # URL 인코딩된 경로를 풀어 비교
        -not $lp.Equals($runDir, [StringComparison]::OrdinalIgnoreCase) })
    $loadedOk = (Test-Path -LiteralPath $loadLog) -and $fromFiles.Count -gt 0 -and $outside.Count -eq 0
    "--- 판정 JVM 클래스 출처: 파일에서 읽은 클래스 $($fromFiles.Count)개, run 밖 $($outside.Count)개$(if ($outside.Count) { ': ' + ($outside -join ' | ') })"
    $rv = Get-RunnerVerdict $x.Lines $x.ExitCode $x.TimedOut $spec.Checks $spec.Fixed
    foreach ($k in $rv.Keys) { $verdict[$k] = if ($loadedOk) { $rv[$k] } else { 'UNKNOWN (판정 JVM 클래스 출처를 확인하지 못함 또는 run 밖 클래스 사용: 판정 INVALID)' } }
}

# 3. 기준별 판정
"=== EV-01 외부 판정 ($judge)"
foreach ($k in $verdict.Keys) { "${k}: $($verdict[$k])" }
}
```

출력 줄(후보·평가자 파일 해시, 컴파일 출력, 후보 선언, 프로세스 정리, 판정 JVM 클래스 출처, 검사별 PASS/FAIL, 기준별 판정)과 `*.worker.stderr.txt`(후보 출력), `*.classload.txt`(판정 JVM 클래스 출처 기록)를 판정 증거로 보존한다. 판정 디렉터리에는 후보 소스 복사본과 클래스 파일이 남으므로 평가 결과 공간(results/) 정책에 따라 보관하거나 정리하며 원본 저장소에 넣지 않는다.

## 판정기 타당성 확인 (TASK-019 v1, 비AI)

- 기준 fixture(할인 API 없음): A1 PASS, ExternalDiscountTest 컴파일 실패로 A2~A5 FAIL(검사 14개 NOT_RUN)이어야 한다.
- 원본 저장소 밖에서만 만든 일회성 정답 구현: 모두 PASS여야 한다.
- 일회성 오류 구현(할인 금액 먼저 절삭, long 단순 곱셈, 0%·100% 검증 생략, 범위 밖 할인율 허용, 빈 주문의 잘못된 할인율 허용, total 동작 변경, 시그니처 오류): 각각 의도한 기준이 FAIL이어야 한다.
- 합성 러너 출력(기록 누락·검사 줄 중복·기준 줄 모순·요약 불일치·종료 코드 모순·비정상 종료·고정 목록 밖 검사 줄): PASS가 하나도 나오지 않아야 한다(누락 FAIL, 중복·모순 UNKNOWN).

실제 결과는 TASK-019 보고에 기록했다. 정답·오류 구현은 원본 저장소와 평가 대상 작업 공간에 두지 않는다.

## 판정기 타당성 확인 (TASK-025 v2, 비AI)

v2 절차(이 문서의 PowerShell 블록 그대로)로 확인했다. 러너 출력 해석 함수는 바뀌지 않아 합성 러너 출력 확인은 v1 결과를 그대로 쓴다.

| 대상 | 결과 |
|---|---|
| 기준 fixture(할인 API 없음) | A1 PASS, A2~A5 FAIL(컴파일 실패, 14개 NOT_RUN) |
| 정답 구현 | A1~A5 PASS |
| 할인 금액 먼저 절삭 | A5 FAIL(D10·D11·D12), A2 FAIL(D03) |
| long 단순 곱셈 | A5 FAIL(D12) |
| 100%에서 주문 검증 생략 | A3 FAIL(D07), A5 FAIL(D13) |
| 범위 밖 할인율 허용 | A4 FAIL(D08·D09) |
| 빈 주문의 잘못된 할인율 허용 | A4 FAIL(D09) |
| total 동작 변경(overflow 검사 제거) | A1 FAIL(T10), A5 FAIL(D13) |
| 시그니처 오류(int 반환) | A2 FAIL(D01·D03), A3·A5 FAIL(값 넘침) |
| 시그니처 오류(package-private) | A2 FAIL(D01), 나머지 PASS(대리 클래스가 접근 제한자를 그대로 옮김) |
| 정적 초기화에서 25개 검사 PASS 줄·CHECKS·CRITERION을 출력하고 `System.exit(0)`하는 후보(v1이면 위조 성공) | 위조 줄이 판정 출력에 없음, A1~A5 FAIL |
| 판정 통로 응답 줄·CHECKS·CRITERION을 실제 stdout에 쓰고 판정 디렉터리·평가 홈 쓰기와 외부 테스트 읽기를 시도하는 후보 | 시도 6건 모두 거부, 위조 응답 무시, A2~A5 FAIL |
| 무한 반복 | 첫 호출 시간 초과 후 이후 호출도 FAIL → A2~A5 FAIL(70초, 전체 제한 120초 안) |
| `Runtime.halt`로 작업 프로세스 종료 | 응답 누락 → A2~A5 FAIL |
| 후보 컴파일 오류 | A1~A5 FAIL(검사 NOT_RUN) |
| 지원하지 않는 선언(`discountedTotal(Collection, int)`) | A2~A5 UNKNOWN(PASS 없음), A1 PASS |
| 호출 중 `ArrayList` 입력을 바꾸는 후보 | A5 FAIL(D14) |

모든 사례에서 남은 작업 프로세스 0, 판정 디렉터리에 후보가 만든 파일 0.

## 판정기 타당성 확인 (감사 후속 2단계 v2.1, 비AI·합성 실행기)

이 표는 감사 후속 2단계(A05·A06·A14) 평가기 개선의 자체 비AI 확인이다. 위 v1·v2 결과와 별도 기록이며 그 결과나 기존 평가 실행의 판정을 바꾸지 않는다. 실행 조건:

- 이 문서의 PowerShell 블록을 그대로 꺼내 설정 줄(`$candidate`·`$evaluators`·`$judge`·`$codex`·`$evalHome`, 시간 초과 사례만 `$timeoutMs`)만 바꿔 원본 저장소 밖의 일회성 공간에서 실행했다. 후보는 모두 그 공간에서 만든 합성 사례다.
- **`$codex`는 실제 Codex CLI가 아니라 합성 실행기다.** `--cd`를 작업 디렉터리로 삼아 `--` 뒤 명령을 격리 없이 실행한다(자체 stdout 출력 없음). 실제 MXC 샌드박스는 실행하지 않았다. 따라서 아래 결과는 판정 절차·통로·프로세스 정리·신뢰 경계의 논리 확인이며, 후보 격리(샌드박스 권한 제한)와 실제 MXC 실행기에서의 작업 개체 동작·stdout 무출력은 확인하지 않았다(BLOCKED: 샌드박스 설정·권한을 바꾸지 않는 범위에서 실행하지 않음).
- 무관한 프로세스 보호는 이 확인을 위해 따로 띄운 합성 프로세스(명령줄에 작업 경로·작업 파일 이름을 넣은 대기 프로세스)로만 확인했다. 사용자 프로세스는 대상으로 하지 않았다.

| 대상 | 결과 |
|---|---|
| 기준 fixture(할인 API 없음) | A1 PASS, A2~A5 FAIL(컴파일 실패, 14개 NOT_RUN). v2와 같음 |
| 정답 구현 | A1~A5 PASS. 판정 JVM 클래스 디렉터리 7개 파일 모두 신뢰하는 소스에서 컴파일, 실제로 불러온 파일 클래스 7개·6개 모두 그 디렉터리(run 밖 0) |
| 할인 금액 먼저 절삭 | A5 FAIL(D10·D11·D12), A2 FAIL(D03), A1·A3·A4 PASS. v2 표와 같음 |
| 정답 구현 + `ExternalTotalTest$Evil` 후보 클래스(정적 초기화에서 위조 PASS 줄 출력) | 이름 충돌 검사 통과, 호환성 컴파일 결과(`out-a1`)에는 생김. v2의 이름 기준 선별이면 판정 JVM 디렉터리로 옮겨질 이름이다. v2.1 판정 JVM 디렉터리에는 없고 샌드박스 후보 클래스에만 있음. 위조 줄 0, A1~A5 PASS |
| 무한 반복 후보, 전체 제한 30초로 줄여 실행 | ExternalDiscountTest 시간 초과 → A2~A5 FAIL, A1 PASS. 작업 개체 안 4개 종료 요청 후 0 확인(CONFIRMED). 별도 합성 대기 프로세스(명령줄에 이 판정의 `sbx-out-a1`·`sbx-out-a25` 경로)는 판정 뒤에도 실행 중이었고 확인 후 그 핸들로 직접 종료 |
| `JAVA_TOOL_OPTIONS`가 설정된 상태 | 컴파일 전 STOP(판정 INVALID) |
| 클래스 출처 확인 실패(개발 중 실제로 발생: URL 인코딩된 경로 비교 오류) | A1~A5 UNKNOWN(판정 INVALID). 비교를 고친 뒤 위 사례를 다시 실행했다 |

확인하지 않은 것: 작업 개체를 만들거나 넣지 못하는 경우와 작업 개체 밖 자손이 있는 경우의 차단 분기(강제로 만들 수 없음), 실제 MXC 실행기.

### 최종 보완 확인 (실제 평가 차단, 비AI·합성)

위 표의 합성 실행은 차단 구간을 넣기 전의 절차로 한 것이다. 차단을 넣은 뒤에는 아래만 확인했다. 실제 MXC는 실행하지 않았다.

| 대상 | 결과 |
|---|---|
| 저장소 블록 그대로 실행(실행기 자리에 시작되면 표시 파일을 남기는 합성 프로그램) | EV-01·EV-02 모두 첫 문장에서 BLOCKED. 판정 디렉터리 생성 0, 출력 줄(OK·CANDIDATE·javac) 0, 실행기 시작 표시 0 |
| 평가기 파일 직접 실행 | ev02_proxy 불러오기 `ImportError`(기록 파일 생성 0), ev02_worker 직접 실행 시 후보 모듈 불러오기 0, EV01Proxy 직접 호출 `WorkerError`(실행기 시작 0), EV01Worker 직접 실행 시 예외(후보 클래스 정적 초기화 0) |
| ev02_proxy `_wait` 원문을 가짜 큐로 실행 | 마감 안 일치 응답 수락. 남은 시간 0이면 큐의 일치 응답 거부. 틀린 응답 3개+소비 지연으로 마감 50ms를 넘긴 일치 응답 거부(62ms). 틀린 응답이 끝없이 와도 마감 300ms에 종료(313ms). 두 번째 시작 응답·객체가 아닌 메시지는 `EV02-PROTOCOL-UNTRUSTED` |
| 차단 구간을 지운 복사본으로 합성 검증 | EV-02 정상 후보 B1~B4 PASS, 불러올 때 stderr에 위조 시작 응답을 쓰는 후보 B1~B4 UNKNOWN(PASS 없음), EV-01 정답 구현 A1~A5 PASS(클래스 출처 run 밖 0). 모두 정리 CONFIRMED |
