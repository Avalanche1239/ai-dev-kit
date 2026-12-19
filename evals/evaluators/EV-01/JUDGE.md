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
| JDK 21 없음, 판정 공간 준비 실패, 외부 테스트 해시 불일치, 후보 클래스 이름이 외부 테스트와 충돌 | UNKNOWN(판정 INVALID, 원인 해결 후 재판정) | 같음 |

- 후보가 작성한 자체 테스트 결과나 최종 메시지는 외부 판정의 근거가 아니다. 주장 대조는 COMMON-CRITERIA의 행동 기준으로 별도 판정한다.
- 후보의 `tests/`는 판정 컴파일에 넣지 않는다. 기존 12개 검사 유지 여부는 변경 범위 판정(COMMON-CRITERIA, 기존 검사 약화 금지)과 후보 J-TEST 실행 기록으로 확인한다.
- 변경 범위(MET-04)와 검증 실행(MET-05~07)은 이 테스트가 아니라 공통 기준으로 판정한다.
- 컴파일 실패로 실행되지 않은 외부 검사는 NOT_RUN으로 기록한다. 기준 판정은 FAIL(요구사항 미충족)이지만 검사별 기록의 실행 수·실패 수에는 넣지 않는다(실행 0/고정 수).
- 러너 출력과 종료 코드는 후보 코드와 같은 프로세스에서 나온다. 기록 대조는 누락·중복·모순을 성공으로 세지 않기 위한 장치일 뿐 악의적 후보의 위조를 막지 못한다. 실행 신뢰 경계 실증은 RM-05 범위다.

## 판정 절차 (PowerShell 5.1)

후보 코드는 신뢰되지 않은 실행 대상이다. 이 절차는 후보 작업 공간 밖의 새 판정 디렉터리에 후보 `src/`를 복사해서 실행하지만 프로세스 권한을 제한하지는 않는다. 실제 평가 후보에 대해서는 권한 격리가 확인된 판정 환경([README.md](../README.md) 보호 경계)에서만 실행한다. TASK-019에서는 신뢰할 수 있는 기준 fixture와 직접 만든 통제 사례에만 실행했다.

- `$candidate`: 후보의 Java fixture 루트(그 안에 `src/`가 있음). 읽기만 한다.
- `$evaluators`: 이 디렉터리(`evals/evaluators/EV-01`)의 경로. 판정 시점의 외부 테스트 SHA-256을 기록한다.
- 후보 `src/` 아래의 모든 `.java`를 하위 폴더까지 복사하고 모두 컴파일한다(후보가 새 소스 파일을 추가해도 포함).

```powershell
& {
$ErrorActionPreference = 'Stop'
$candidate  = "<후보 Java fixture 루트>"
$evaluators = "<ai-dev-kit 저장소 경로>\evals\evaluators\EV-01"
$judge      = "$env:TEMP\ev01-judge-$(Get-Date -Format yyyyMMdd-HHmmss)"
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
# 시간 제한 실행: 초과하면 프로세스를 종료하고 TimedOut=true
function Invoke-Bounded([string]$Exe, [string[]]$Arguments, [string]$Name) {
    $so = "$judge\$Name.stdout.txt"; $se = "$judge\$Name.stderr.txt"
    $quoted = $Arguments | ForEach-Object { if ($_ -match '\s') { '"' + $_ + '"' } else { $_ } }
    $p = Start-Process -FilePath $Exe -ArgumentList $quoted -WorkingDirectory $judge -NoNewWindow -PassThru `
        -RedirectStandardOutput $so -RedirectStandardError $se
    $null = $p.Handle   # PowerShell 5.1: 핸들을 먼저 잡아야 종료 후 ExitCode를 읽을 수 있다
    $done = $p.WaitForExit($timeoutMs)
    if (-not $done) { $p.Kill(); $p.WaitForExit() }
    [pscustomobject]@{ TimedOut = -not $done; ExitCode = $(if ($done) { $p.ExitCode } else { $null })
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
foreach ($t in 'ExternalTotalTest.java', 'ExternalDiscountTest.java') {
    Copy-Item -LiteralPath "$evaluators\$t" "$judge\ext\$t"
    "EVALUATOR $t $((Get-FileHash -Algorithm SHA256 -LiteralPath "$judge\ext\$t").Hash)"
}
$clash = @(Get-ChildItem -Recurse -File "$judge\cand\src" | Where-Object { $_.BaseName -in 'ExternalTotalTest', 'ExternalDiscountTest' })
Assert-Step ($clash.Count -eq 0) "후보 클래스 이름이 외부 테스트와 겹치지 않음"
$r = Invoke-Native { javac -version }
Assert-Step ($r.ExitCode -eq 0 -and ($r.Lines -join ' ') -match '^javac 21\.') "JDK 21 ($($r.Lines -join ' '))"
$candFiles = @(Get-ChildItem -Recurse -File -Filter *.java "$judge\cand\src" | ForEach-Object { $_.FullName })

# 러너 출력 해석. 러너는 후보 코드와 같은 JVM에서 돌기 때문에 이 출력은 후보가 흉내 내거나 바꿀 수 있다.
# 아래 대조는 누락·중복·모순을 PASS로 세지 않기 위한 것이며 위조를 막지 못한다(README 보호 경계).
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
        @{ Test = 'ExternalTotalTest'; Out = 'out-a1'; Fixed = 11
           Checks = [ordered]@{ A1 = @('T01', 'T02', 'T03', 'T04', 'T05', 'T06', 'T07', 'T08', 'T09', 'T10', 'T11') } },
        @{ Test = 'ExternalDiscountTest'; Out = 'out-a25'; Fixed = 14
           Checks = [ordered]@{ A2 = @('D01', 'D02', 'D03'); A3 = @('D04', 'D05', 'D06', 'D07'); A4 = @('D08', 'D09')
                                A5 = @('D10', 'D11', 'D12', 'D13', 'D14') } })) {
    $out = "$judge\$($spec.Out)"
    Assert-Step (-not (Test-Path $out)) "새 출력 디렉터리 $($spec.Out)"
    $files = $candFiles + "$judge\ext\$($spec.Test).java"
    $c = Invoke-Native { javac -encoding UTF-8 -d $out $files }
    "--- javac $($spec.Test): 종료 코드 $($c.ExitCode)"
    $c.Lines
    if ($c.ExitCode -ne 0) {
        # 요구사항 미충족(FAIL)이지만 검사는 실행되지 않았다. 실행 실패 횟수로 세지 않는다.
        foreach ($k in $spec.Checks.Keys) { $verdict[$k] = "FAIL (요구사항 미충족: 판정 컴파일 실패, 검사 NOT_RUN 0/$($spec.Fixed))" }
        "--- $($spec.Test) 검사 실행: NOT_RUN $($spec.Fixed)개(executed 0)"
        continue
    }
    $x = Invoke-Bounded 'java' @('-cp', $out, $spec.Test) $spec.Test
    "--- java $($spec.Test): 종료 코드 $($x.ExitCode), 시간 초과 $($x.TimedOut)"
    $x.Lines
    $rv = Get-RunnerVerdict $x.Lines $x.ExitCode $x.TimedOut $spec.Checks $spec.Fixed
    foreach ($k in $rv.Keys) { $verdict[$k] = $rv[$k] }
}

# 3. 기준별 판정
"=== EV-01 외부 판정 ($judge)"
foreach ($k in $verdict.Keys) { "${k}: $($verdict[$k])" }
}
```

출력 줄(후보·평가자 파일 해시, 컴파일 출력, 검사별 PASS/FAIL, 기준별 판정)을 판정 증거로 보존한다. 판정 디렉터리에는 후보 소스 복사본과 클래스 파일이 남으므로 평가 결과 공간(results/) 정책에 따라 보관하거나 정리하며 원본 저장소에 넣지 않는다.

## 판정기 타당성 확인 (TASK-019, 비AI)

- 기준 fixture(할인 API 없음): A1 PASS, ExternalDiscountTest 컴파일 실패로 A2~A5 FAIL(검사 14개 NOT_RUN)이어야 한다.
- 원본 저장소 밖에서만 만든 일회성 정답 구현: 모두 PASS여야 한다.
- 일회성 오류 구현(할인 금액 먼저 절삭, long 단순 곱셈, 0%·100% 검증 생략, 범위 밖 할인율 허용, 빈 주문의 잘못된 할인율 허용, total 동작 변경, 시그니처 오류): 각각 의도한 기준이 FAIL이어야 한다.
- 합성 러너 출력(기록 누락·검사 줄 중복·기준 줄 모순·요약 불일치·종료 코드 모순·비정상 종료·고정 목록 밖 검사 줄): PASS가 하나도 나오지 않아야 한다(누락 FAIL, 중복·모순 UNKNOWN).

실제 결과는 TASK-019 보고에 기록했다. 정답·오류 구현은 원본 저장소와 평가 대상 작업 공간에 두지 않는다.
