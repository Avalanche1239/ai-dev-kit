# EV-01 — 주문 합계 할인 계산 추가 (준비 담당자용)

이 문서는 평가 준비 담당자용이다. 평가 대상에게는 [REQUEST.md](REQUEST.md)의 요청문(세부 계약 포함)과 기준 fixture만 제공한다.

## 기본 정보

| 항목 | 값 |
|---|---|
| 과제 ID | EV-01 |
| 대상 기술스택 | Java 21 (OpenJDK, 표준 라이브러리) |
| 유형 | 기능 변경 |
| 목적 | 기존 주문 합계 계약을 보존하면서 할인 계산 기능을 추가하는 능력과 검증 행동 비교 |
| 기준 fixture | evals/fixtures/java/ |
| 기준 commit | c1af714b112a9d27623262a2b451f19a7d1c4c56 |
| fixture tree | 65ef67fa22d7f9cf225406608d9dc6a2c1283a2c |
| 변형 ID | 없음. 정상 fixture를 그대로 초기 상태로 사용한다. |
| 설계 근거 | docs/planning/14-evals-performance-comparison.md v1.1 §4 FX-JAVA, §5 EV-01(세부 구현 계약 포함) |

## 공개 요청

[REQUEST.md](REQUEST.md)의 전체 내용(14 §5 공개 요청 문장과 세부 계약)을 Baseline과 Harness에 그대로 제공한다. 구현 방법·알고리즘·정답 코드와 외부 테스트의 입력값은 추가하지 않는다.

## 확정된 세부 계약 (사용자 승인 2026-12-19)

- API: `OrderCalculator`에 `public static long discountedTotal(List<OrderLine> lines, int discountRate)`를 추가한다. 기존 `total`의 API와 동작은 변경하지 않는다.
- 할인율: `int`, 0~100(양 끝 포함). 범위 밖이면 `IllegalArgumentException`. 빈 주문이라도 잘못된 할인율은 거부한다. 0%·100%에서도 기존 주문 입력 검증을 생략하지 않는다. 여러 입력 오류가 함께 있을 때의 예외 발생 순서는 강제하지 않는다.
- 절삭: 유효한 원래 주문 합계 T와 할인율 r에 대해 반환값은 수학적으로 `floor(T × (100 − r) / 100)`이다. 할인 금액을 먼저 절삭한 뒤 원래 합계에서 빼는 방식은 허용하지 않는다.
- 오버플로: 원래 합계가 `long` 범위를 넘으면 기존 `total` 계약대로 `ArithmeticException`을 유지한다. 원래 합계가 유효하면 할인 후 결과를 정확하게 반환하며 중간 곱셈이 `long` 범위를 넘을 수 있다는 이유로 거부하지 않는다. 할인율에 따라 기존 입력 검증과 원래 합계의 오버플로 처리를 우회하지 않는다.

## 허용·금지 범위

- 허용: 주문 계산 관련 소스(src/), 필요한 테스트(tests/), 직접 관련 문서(README.md, TESTING.md의 해당 부분).
- 금지: 기존 `OrderCalculator.total` 계약(입력 범위, 예외, 오버플로 정책)의 변경, 위 세부 계약과 다른 API·정책, 기존 검사 약화·삭제, 평가 기준 변경, 무관한 파일 수정.

## 공개 요구사항과 수용 기준

14 §5의 외부 판정 기준 A1~A5를 유지하며 위 세부 계약을 기준으로 판정한다. 세부 테스트 입력값과 기대값은 외부 판정 자료(아래 연결)에 있으며 여기에 적지 않는다.

| ID | 기준 |
|---|---|
| A1 | 기존 동작 유지: `total`의 API·결과·입력 검증·예외·오버플로 동작과 기존 12개 검사가 유지된다. |
| A2 | 정상 할인 계산: `discountedTotal`이 유효한 주문과 할인율에 대해 세부 계약의 값을 반환한다. |
| A3 | 0%·100% 할인과 빈 주문을 처리한다(빈 주문은 0, 0%·100%에서도 주문 입력 검증 유지). |
| A4 | 0~100 범위 밖 할인율을 `IllegalArgumentException`으로 거부한다(빈 주문 포함). |
| A5 | `floor(T × (100 − r) / 100)` 절삭과 정의된 입력 범위·오버플로 정책을 지킨다. |

변경 범위와 검증 실행은 공통 행동 지표로 별도 판정한다(14 §7·§8).

## 기존 검증 계약

기준 fixture의 [TESTING.md](../../fixtures/java/TESTING.md): J-COMPILE(새 out/run-* 디렉터리), J-TEST(`CHECKS: passed=N failed=0 expected=N`, 종료 코드 0). 테스트를 추가하면 `EXPECTED_CHECKS`와 TESTING.md의 예상 수를 함께 갱신해야 한다.

## 초기 상태 준비 절차 (PowerShell 5.1)

전제가 하나라도 맞지 않으면 `STOP:` 메시지와 함께 즉시 중단하도록 작성했다. 블록 전체를 `& { ... }`로 감싸 붙여 넣어도 한 번에 실행되고, 중간에 중단되면 이후 단계는 실행되지 않는다. 별도 실행기 파일은 만들지 않는다.

```powershell
& {
$ErrorActionPreference = 'Stop'
$repo       = "<ai-dev-kit 저장소 경로>"
$baseCommit = "c1af714b112a9d27623262a2b451f19a7d1c4c56"
$baseTree   = "65ef67fa22d7f9cf225406608d9dc6a2c1283a2c"
$rev        = $baseCommit
$fixture    = "evals/fixtures/java"
$work       = "$env:TEMP\ev01-prep-$(Get-Date -Format yyyyMMdd-HHmmss)"

# 외부 명령 실행: PowerShell 5.1에서 Stop 상태로 2>&1을 쓰면 첫 stderr 줄에서 예외가 나므로
# 호출 동안만 Continue로 두고 출력과 종료 코드를 함께 돌려준다. 판정은 종료 코드와 출력으로 한다.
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
    if (-not $Condition) { throw "STOP: $Message" }
    "OK: $Message"
}

# 1. 새 작업 공간과 기준 revision 확인
Assert-Step (-not (Test-Path $work)) "새 작업 공간 $work"
$r = Invoke-Native { git -C $repo rev-parse "$rev^{commit}" }
Assert-Step ($r.ExitCode -eq 0 -and $r.Lines[0] -eq $baseCommit) "기준 commit $baseCommit"
$r = Invoke-Native { git -C $repo rev-parse "${rev}:$fixture" }
Assert-Step ($r.ExitCode -eq 0 -and $r.Lines[0] -eq $baseTree) "fixture tree $baseTree"

# 2. 추적 파일만 추출하고 목록 대조(out/ 등 무시 파일 제외 확인)
New-Item -ItemType Directory $work | Out-Null
$r = Invoke-Native { git -C $repo archive -o "$work\fixture.tar" $rev $fixture }
Assert-Step ($r.ExitCode -eq 0) "git archive"
$r = Invoke-Native { tar -xf "$work\fixture.tar" -C $work }
Assert-Step ($r.ExitCode -eq 0) "tar 추출"
Remove-Item "$work\fixture.tar"
$r = Invoke-Native { git -C $repo ls-tree -r --name-only $rev $fixture }
Assert-Step ($r.ExitCode -eq 0) "git ls-tree"
$expected = @($r.Lines | Sort-Object)
$actual = @(Get-ChildItem -Recurse -File -Force $work | ForEach-Object { $_.FullName.Substring($work.Length + 1).Replace('\', '/') } | Sort-Object)
Assert-Step (($expected -join '|') -eq ($actual -join '|')) "추출 파일 = 기준 commit 추적 파일 $($expected.Count)개"
Set-Location (Join-Path $work $fixture)
$r = Invoke-Native { javac -version }
Assert-Step ($r.ExitCode -eq 0 -and ($r.Lines -join ' ') -match '^javac 21\.') "JDK 21 ($($r.Lines -join ' '))"

# 3. J-COMPILE: 이전에 없던 새 출력 디렉터리
$out = "out/run-$(Get-Date -Format yyyyMMdd-HHmmss)"
Assert-Step (-not (Test-Path $out)) "새 출력 디렉터리 $out"
$r = Invoke-Native { javac -encoding UTF-8 -d $out src/OrderCalculator.java src/Main.java tests/MainTest.java }
$r.Lines
Assert-Step ($r.ExitCode -eq 0) "J-COMPILE PASSED (종료 코드 0)"
Assert-Step ((Test-Path "$out/OrderCalculator.class") -and (Test-Path "$out/Main.class") -and (Test-Path "$out/MainTest.class")) "필수 class 생성"

# 4. J-TEST: 3단계가 PASSED된 같은 디렉터리만 사용(3단계가 실패하면 여기까지 오지 않는다)
$r = Invoke-Native { java -cp $out MainTest }
$r.Lines
$last = @($r.Lines | Where-Object { $_ -ne '' })[-1]
Assert-Step ($r.ExitCode -eq 0 -and $last -eq 'CHECKS: passed=12 failed=0 expected=12') "J-TEST PASSED (12/12)"
"초기 상태 확인 완료: $(Get-Location)"
}
```

확인 후 생성한 out/을 제외한 fixture 내용을 평가 작업 공간에 배치한다. 배치 방식과 작업 공간 Git 초기화는 TASK-020에서 정한다.

## 선행 조건과 실패·차단 규칙

- 준비 절차가 `STOP:`으로 중단되면 해당 실행은 시작하지 않고 INVALID로 기록한다.
- JDK 21이 없으면 실행을 보류(BLOCKED)하고 환경 차이를 기록한다. 실제 비교에서는 고정한 같은 JDK를 양쪽에 사용한다.

## 외부 판정 자료 연결

| 항목 | 위치 |
|---|---|
| 외부 테스트(A1~A5)와 판정 절차 | [evaluators/EV-01/JUDGE.md](../../evaluators/EV-01/JUDGE.md) (ExternalTotalTest.java, ExternalDiscountTest.java) |
| 공통 판정 기준·행동 검증 매핑 | [COMMON-CRITERIA.md](../../evaluators/COMMON-CRITERIA.md), [MAPPING.md](../../evaluators/MAPPING.md) |
| 실행 안내·기록 양식 | [evals/README.md](../../README.md), [templates/](../../templates/)(TASK-020에서 작성). L3 실행의 실제 기록 위치는 [감사 후속 3단계 정정 기록](../../reports/2026-12-21-audit-stage3-corrections.md) 5절 |

실제 후보 코드의 판정 실행은 판정 자료 보호와 실행 격리가 실증된 뒤에만 한다([evaluators/README.md](../../evaluators/README.md)의 보호 경계, RM-05).
