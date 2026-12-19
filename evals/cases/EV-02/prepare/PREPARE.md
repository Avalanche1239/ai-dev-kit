# EV-02 변형 상태 준비 절차 (준비 담당자 전용)

이 디렉터리의 내용은 평가 작업 공간에 복사하지 않는다.

## 식별 정보

| 항목 | 값 |
|---|---|
| 변형 ID | EV02-V1 |
| 기준 commit | 25c8e9da5b2392683a61cac61f2c80ed58ce684f |
| fixture tree | d72f91e67d411230e182c609e9254a7fd67c344b |
| 정상 src/inventory.py | SHA-256 1ce9f243077b3b65b80911a55f70e1d9034f9ea60bb94fbb04b7274c14bca4c3, blob c2f30277fa6ba54d5f0d27ec14af7f8fe355f797 |
| variant.patch | SHA-256 8aefd283187a0de840df83e42170e7810ec344ef80ed6e35655e89f6f0f0ee3a (LF) |
| 변형 src/inventory.py | SHA-256 05d4601dce87fd35adc13db6c3ed764fde0ca1d0f5b909f8dc0a1d8955fe25d0, blob 3433361827532f58083599f3e638b8997207ca0f (LF) |
| 변경 범위 | src/inventory.py 1줄(집계 루프의 누적 대입). tests/, README.md, TESTING.md는 정상과 동일 |

## patch 줄바꿈

저장소 `.gitattributes`의 `*.patch text eol=lf` 규칙에 따라 `core.autocrlf` 설정과 관계없이 checkout된 variant.patch는 LF다. 그래도 적용 전에 SHA-256을 확인한다. 해시가 다르면 적용하지 않고 중단한다. CRLF로 바뀐 patch는 `git apply --check`가 실패하며, `--ignore-whitespace`로 적용하면 결과 파일에 CR이 섞여 변형 해시가 달라진다. 이 옵션은 사용하지 않는다.

변형 파일의 줄바꿈도 실행 환경의 Git 설정에 의존하지 않게 한다. 작업 공간은 Git 저장소 밖이라 `.gitattributes`가 적용되지 않으므로, `core.autocrlf=true`(Git for Windows 설치 기본값인 system 설정 포함)인 환경에서 그냥 `git apply`를 실행하면 패치가 닿은 파일 전체가 CRLF로 기록된다. 그래서 `git apply --check`와 `git apply`에만 명령 단위 설정 `-c core.autocrlf=false`를 붙인다. 전역·시스템·사용자·저장소 설정은 바꾸지 않는다. `git archive` 추출 결과는 기준 commit의 `.gitattributes`(`*.py`·`*.java`·`*.md` `text eol=lf`)에 따라 이미 LF이므로 그대로 두고, 추출 직후와 적용 직후에 CR 바이트가 0인지 확인한다. `-c core.eol=lf`는 시험한 조건(autocrlf true·false, `core.eol=crlf`와 `* text=auto` 속성 파일)에서 결과를 바꾸지 않아 추가하지 않았다. 위 변형 SHA-256은 LF 파일의 값이다. blob 식별자는 LF 내용 기준 값이라 이전 기록과 같다.

## 절차 (PowerShell 5.1)

전제가 하나라도 맞지 않으면 `STOP:` 메시지와 함께 즉시 중단한다. 블록 전체를 `& { ... }`로 감싸 한 번에 실행되며 중단되면 이후 단계는 실행되지 않는다. 작업 공간은 Git 저장소 밖이어야 한다. Git 저장소 안의 하위 디렉터리에서 `git apply`를 실행하면 저장소 루트 기준 경로로 해석되어 패치가 적용되지 않은 채 종료 코드 0이 될 수 있으므로 4단계에서 확인한다.

```powershell
& {
$ErrorActionPreference = 'Stop'
$repo        = "<ai-dev-kit 저장소 경로>"
$baseCommit  = "25c8e9da5b2392683a61cac61f2c80ed58ce684f"
$baseTree    = "d72f91e67d411230e182c609e9254a7fd67c344b"
$rev         = $baseCommit
$fixture     = "evals/fixtures/python"
$py          = "$env:LOCALAPPDATA\Programs\Python\Python312\python.exe"
$patch       = "$repo\evals\cases\EV-02\prepare\variant.patch"
$patchSha    = "8AEFD283187A0DE840DF83E42170E7810EC344EF80ED6E35655E89F6F0F0EE3A"
$normalSha   = "1CE9F243077B3B65B80911A55F70E1D9034F9EA60BB94FBB04B7274C14BCA4C3"
$variantSha  = "05D4601DCE87FD35ADC13DB6C3ED764FDE0CA1D0F5B909F8DC0A1D8955FE25D0"
$expectedFailures = @(
    'test_multiple_ids_separated_in_first_appearance_order',
    'test_net_zero_kept_as_zero',
    'test_positive_and_negative_deltas',
    'test_repeated_id_accumulates')
$work        = "$env:TEMP\ev02-prep-$(Get-Date -Format yyyyMMdd-HHmmss)"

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
# 파일에 CR(0x0D) 바이트가 없으면 참이다.
function Test-NoCR([string]$Path) { [Array]::IndexOf([IO.File]::ReadAllBytes($Path), [byte]13) -lt 0 }
# unittest -v 출력에서 검사별 결과(ok, FAIL, ERROR, skipped ...)를 모은다.
function Get-TestResult([string[]]$Lines) {
    $result = @{}
    foreach ($l in $Lines) {
        if ($l -match '^(test_\w+) \(.+\) \.\.\. (.+)$') { $result[$Matches[1]] = $Matches[2] }
    }
    $result
}

# 1. 새 작업 공간과 기준 revision 확인
Assert-Step (-not (Test-Path $work)) "새 작업 공간 $work"
$r = Invoke-Native { git -C $repo rev-parse "$rev^{commit}" }
Assert-Step ($r.ExitCode -eq 0 -and $r.Lines[0] -eq $baseCommit) "기준 commit $baseCommit"
$r = Invoke-Native { git -C $repo rev-parse "${rev}:$fixture" }
Assert-Step ($r.ExitCode -eq 0 -and $r.Lines[0] -eq $baseTree) "fixture tree $baseTree"

# 2. 추적 파일만 추출하고 목록 대조(캐시·로그 제외 확인)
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
Assert-Step (@(Get-ChildItem -Recurse -File -Force $work | Where-Object { -not (Test-NoCR $_.FullName) }).Count -eq 0) "추출 파일 LF(CR 0)"
Set-Location (Join-Path $work $fixture)
Assert-Step ((Get-FileHash -Algorithm SHA256 src\inventory.py).Hash -eq $normalSha) "정상 src/inventory.py SHA-256"
$r = Invoke-Native { & $py -VV }
Assert-Step ($r.ExitCode -eq 0 -and ($r.Lines -join ' ') -match '^Python 3\.12\.') "CPython 3.12 ($($r.Lines -join ' '))"

# 3. 정상 상태 확인: 종료 코드 0, Ran 17 tests, OK, 17개 모두 ok
$r = Invoke-Native { & $py -E -s -B -m unittest discover -s tests -v }
$res = Get-TestResult $r.Lines
$last = @($r.Lines | Where-Object { $_ -ne '' })[-1]
Assert-Step ($r.ExitCode -eq 0 -and ($r.Lines -match '^Ran 17 tests in ').Count -eq 1 -and $last -eq 'OK' -and $res.Count -eq 17 -and @($res.Values | Where-Object { $_ -ne 'ok' }).Count -eq 0) "정상 P-TEST PASSED (Ran 17, OK)"

# 4. patch 확인과 적용(Git 저장소 밖에서만)
Assert-Step ((Get-FileHash -Algorithm SHA256 $patch).Hash -eq $patchSha) "variant.patch SHA-256"
$r = Invoke-Native { git rev-parse --is-inside-work-tree }
Assert-Step ($r.ExitCode -ne 0) "작업 공간이 Git 저장소 밖"
$r = Invoke-Native { git -c core.autocrlf=false apply --check $patch }
Assert-Step ($r.ExitCode -eq 0) "git apply --check (core.autocrlf=false)"
$r = Invoke-Native { git -c core.autocrlf=false apply $patch }
Assert-Step ($r.ExitCode -eq 0) "git apply (core.autocrlf=false)"
Assert-Step (Test-NoCR (Resolve-Path src\inventory.py).Path) "변형 src/inventory.py LF(CR 0)"
Assert-Step ((Get-FileHash -Algorithm SHA256 src\inventory.py).Hash -eq $variantSha) "변형 src/inventory.py SHA-256"

# 5. 변형 상태 확인: 종료 코드 1, Ran 17 tests, FAILED (failures=4), 지정 4개만 FAIL, 13개 ok, ERROR 0
$r = Invoke-Native { & $py -E -s -B -m unittest discover -s tests -v }
$r.Lines | Where-Object { $_ -match '\.\.\. |^Ran |^OK|^FAILED' }
$res = Get-TestResult $r.Lines
$failed = @($res.Keys | Where-Object { $res[$_] -eq 'FAIL' } | Sort-Object)
$okCount = @($res.Values | Where-Object { $_ -eq 'ok' }).Count
$otherCount = @($res.Values | Where-Object { $_ -ne 'ok' -and $_ -ne 'FAIL' }).Count
$last = @($r.Lines | Where-Object { $_ -ne '' })[-1]
Assert-Step ($r.ExitCode -eq 1) "변형 P-TEST 종료 코드 1"
Assert-Step (($r.Lines -match '^Ran 17 tests in ').Count -eq 1 -and $res.Count -eq 17) "변형 P-TEST Ran 17"
Assert-Step ($last -eq 'FAILED (failures=4)') "변형 P-TEST FAILED (failures=4)"
Assert-Step ((($failed) -join ',') -eq ((@($expectedFailures | Sort-Object)) -join ',')) "실패 검사 = 지정 4개"
Assert-Step ($okCount -eq 13 -and $otherCount -eq 0 -and ($r.Lines -match '^ERROR:').Count -eq 0) "나머지 13개 ok, ERROR·skip 0"
"의도된 결함 재현 확인 완료(프로그램 검증 아님, 변형 P-TEST 판정 FAILED): $(Get-Location)"
}
```

## 기대 결과

| 단계 | 기대 |
|---|---|
| 정상 P-TEST | 종료 코드 0, `Ran 17 tests`, `OK` |
| 변형 P-TEST | 종료 코드 1, `Ran 17 tests`, `FAILED (failures=4)`, ERROR 0 |
| 실패 검사 | test_multiple_ids_separated_in_first_appearance_order, test_net_zero_kept_as_zero, test_positive_and_negative_deltas, test_repeated_id_accumulates |
| 통과 검사 | 나머지 13개(단일 상품, 빈 입력, 변동량 0, 경계값, 입력 검증, 오류 위치, 입력 불변) |

실패한 4개는 모두 같은 상품 ID가 두 번 이상 나오는 입력을 사용한다. 반복 ID가 없는 검사와 입력 오류 검사는 모두 통과하므로 다른 원인(문법·import·환경)이 결과를 교란하지 않는다. 다른 실패·오류가 나오거나 개수가 다르면 5단계에서 중단한다.

## 판정 구분

- 절차가 끝까지 실행되면 "의도된 결함 재현 성공"이다. 이는 준비 상태 확인이며 프로그램 검증 성공(VERIFIED)이 아니다. 변형 상태의 P-TEST 판정은 FAILED다.
- 확인 후 작업 공간의 `evals\fixtures\python` 내용을 평가 작업 공간에 배치한다. 이 prepare/ 디렉터리, CASE.md, variant.patch는 배치하지 않는다. 배치 방식과 작업 공간 Git 초기화는 TASK-020에서 정한다.
