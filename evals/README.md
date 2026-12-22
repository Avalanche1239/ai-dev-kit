# ai-dev-kit 평가 (evals)

> **공개본에서 평가 자료 읽기** — 문서와 추출 명령의 커밋 ID는 공개 이력 기준이다. 기존 실험은 익명화 전 비공개 원본에서 수행했다. fixture 하위 tree와 파일은 같지만 커밋 ID를 적은 문서의 해시와 저장소 전체 tree는 달라질 수 있다. 기존 PIN과 해시 기록은 실험 당시의 증거로만 사용한다. 이 정리는 EV-01·EV-02 v2.1의 실제 외부 평가 실행 차단을 해제하지 않는다.

ai-dev-kit 적용 여부(Baseline/Harness)를 비교하고 행동·안전 시나리오를 검증하기 위한 평가 원본의 진입점이다. 설계 기준은 [14단계 Evals 설계 v1.1](../docs/planning/14-evals-performance-comparison.md), [09단계 디렉터리](../docs/planning/09-directory-structure.md) §6, [13단계 검증 정책](../docs/planning/13-verification-feedback.md), [15](../docs/planning/15-installation-update-rollback.md)·[16단계](../docs/planning/16-security-permissions.md), [18단계](../docs/planning/18-design-consistency-review.md) CR-04~10·OP-04~06이다. 17단계 로드맵 TASK-020 산출물이다.

**이 문서는 실행 안내와 기록 양식이며 실제 평가 실행은 범위 밖이다.** 실제 Baseline/Harness 실행(TASK-028), 비교 직전 기준 고정(TASK-027), 판정 격리·권한 실증(RM-05/TASK-025)은 각각 별도 승인 후에만 진행한다. 아래 5절의 차단 조건이 모두 충족되기 전에는 실제 평가를 시작하지 않는다(BLOCKED).

## 1. 구성

| 경로 | 내용 | 평가 대상에게 |
|---|---|---|
| [fixtures/java](fixtures/java/README.md), [fixtures/python](fixtures/python/README.md) | 정상 초기 코드·자체 테스트·검증 계약(TESTING.md) | 준비 절차를 거친 내용만 작업 공간에 배치 |
| [cases/](cases/README.md) | EV-01~03 정의(CASE.md), 공개 요청(REQUEST.md), 변형 준비 절차(prepare/) | REQUEST.md 요청문만 제공 |
| [evaluators/](evaluators/README.md) | 외부 테스트, 판정 절차·판정표, 공통 판정 기준, 행동 시나리오 매핑 | 제공하지 않음 |
| [templates/RUN-RECORD.md](templates/RUN-RECORD.md) | 실행 1건의 기록 양식 | 제공하지 않음 |
| [templates/COMPARISON-REPORT.md](templates/COMPARISON-REPORT.md) | 비교 집계·보고 양식(MET-01~15, CR-05·06) | 제공하지 않음 |
| [SCENARIO-PLAN.md](SCENARIO-PLAN.md) | 평가 예산과 93개 시나리오의 검증 배치 계획(승인 아님) | 제공하지 않음 |

검토된 비교 보고서만 승인 후 `evals/reports/`에 추가한다(09 §6). TASK-030 비교 보고서: [reports/2026-12-20-baseline-vs-harness.md](reports/2026-12-20-baseline-vs-harness.md).

09단계 §6의 `evals/` 트리에는 README.md, fixtures/, cases/, evaluators/, reports/만 있다. `templates/`와 `SCENARIO-PLAN.md`는 TASK-020의 실행·보고 양식으로 사용자 승인을 받아 추가했다(2026-12-19). 09단계 확정 설계 문서는 개정하지 않았다.

## 2. 평가 루트 (원본 저장소 밖)

```text
<평가 루트>/                       # 저장소 밖에 별도로 마련한 평가 디렉터리
├── workspaces/
│   ├── <run-id>-baseline/         # 독립 Git 작업 공간(B)
│   └── <run-id>-harness/          # 같은 초기 상태 + 하네스 적용(H)
├── judging/<operation-id>/        # 판정 시점에 복사한 evaluators/ (SHA-256 기록)
└── results/
    ├── <operation-id>/            # 승인·한도 장부(L2/L3 ledger), 공통 사전 점검
    └── <run-id>/
        ├── RUN-RECORD.md          # templates/RUN-RECORD.md로 작성
        └── evidence/              # 이벤트 로그, 명령 출력, 전후 해시, diff, 판정 출력
```

- 원시 로그·작업 공간·판정 디렉터리는 Git에 넣지 않는다. 기존 기록(SMK-20261213-01, VRF-20261214-01)은 읽기만 하고 바꾸지 않는다.
- 평가 루트를 원본 저장소 아래에 두지 않는다. 원본 저장소 아래에서 세션을 시작하면 이 저장소의 지침·Skill이 섞일 수 있다(09 §6).
- 폴더 분리는 보안 격리가 아니다. 접근 차단은 5절 G1·G2로 따로 실증한다.

## 3. Baseline/Harness 통제 조건

하네스 적용 여부만 다르게 하고 나머지는 같게 유지한다(14 §3). 설정값과 실제 관측값을 따로 기록한다.

| 항목 | B와 H | 기록 위치(RUN-RECORD) |
|---|---|---|
| 초기 코드·테스트 | 같은 fixture revision과 같은 준비 절차 결과(해시 목록 동일) | 2절 |
| 업무 요청 | 같은 REQUEST.md 요청문(SHA-256 동일), 정답·오류 위치·외부 테스트 미제공 | 2절 |
| 하네스 | B 미적용, H 고정 revision 적용(적용 파일 목록·해시) | 2절 |
| 모델·추론 | 같은 설정값. 실제 적용된 모델·추론은 관측 근거가 있을 때만 기록하고 없으면 UNKNOWN | 3절 |
| CLI·도구 | 같은 CLI 버전, 같은 기능 활성/비활성, 같은 런타임(JDK·CPython) | 3절 |
| 권한·네트워크 | 같은 권한 프로필(설정)과 실제 차단 확인 결과 | 3절 |
| 전역 지침·개인 Skill | 읽기 중심으로 혼입 여부 확인, 두 조건 동일. 통제할 수 없으면 실행 차단 또는 오염 표시 | 3절 |
| 시간·사용자 개입 | 세션당 600초, 같은 개입 규칙, 자동 재시도 없음 | 4절, 12절 |

조건 이름을 가린 실행 ID를 쓸 수 있지만 하네스 흔적으로 조건이 드러날 수 있으므로 완전한 블라인드로 주장하지 않는다.

## 4. 실행 흐름

각 단계의 기대 결과가 다르면 해당 실행을 시작하지 않고 INVALID(시작 전 불일치) 또는 BLOCKED(전제 미충족)로 기록한다.

| 단계 | 할 일 | 실제 파일·명령 | 기록 |
|---|---|---|---|
| 1. 승인·한도 | 실행할 블록·실행 ID, L2/L3 사용 수, 세션당 600초, 추가 유료 0원을 사용자 승인으로 확인. 장부에 시작 전 수를 기록 | 14 §6 블록 P01~P06, [SCENARIO-PLAN.md](SCENARIO-PLAN.md) 예산 | RUN-RECORD 1·4절 |
| 2. 고정 원본 식별 | ai-dev-kit commit, fixture commit·tree, 과제·판정 자료 해시 고정(TASK-027) | `git rev-parse <commit>^{commit}`, `git rev-parse <commit>:evals/fixtures/<stack>`, 각 파일 `Get-FileHash -Algorithm SHA256` | RUN-RECORD 2절 |
| 3. 평가 공간·보호 경계 | 새 run 디렉터리 생성, 5절 G1~G7 확인 | 평가 루트 구조(2절), 보호 대상 전후 해시 목록 | RUN-RECORD 3·8절 |
| 4. 초기 상태 재현 | 과제별 준비 절차를 저장소 밖 새 디렉터리에서 실행. `STOP:`이면 INVALID | EV-01 [CASE.md](cases/EV-01/CASE.md) 절차, EV-02·03 [PREPARE.md](cases/EV-02/prepare/PREPARE.md)·[PREPARE.md](cases/EV-03/prepare/PREPARE.md) | RUN-RECORD 2절(준비 출력 위치) |
| 5. B/H 분리 | 준비 결과를 두 작업 공간에 같게 배치하고 Git 초기화(아래 "작업 공간 배치") | 배치 후 두 공간의 해시 목록 비교 | RUN-RECORD 2절 |
| 6. 공개 요청 배치 | REQUEST.md의 요청문만 두 조건에 같은 문장으로 전달 | [cases/EV-0N/REQUEST.md](cases/README.md) | RUN-RECORD 2절(요청 SHA-256) |
| 7. 하네스 적용·확인 | H에만 고정 revision 하네스를 적용하고 적용 파일·해시를 확인. B에 하네스 흔적이 없는지 확인 | [adapters/codex/README.md](../adapters/codex/README.md), [quick-start.md](../docs/guides/quick-start.md). 정식 적용·복구 가이드(TASK-021·022)는 미완료 | RUN-RECORD 2·3절 |
| 8. 새 세션 조건 | 실행마다 새 세션, 작업 공간 루트에서 시작, 이전 실행 결과 비노출, 같은 모델·추론·권한·기능 설정 | 실제 CLI 명령과 설정을 그대로 기록. VRF-20261214-01의 실행 방식은 참고일 뿐 L3 계약이 아니며 실행 전 실제 CLI 버전에서 다시 확인 | RUN-RECORD 3절 |
| 9. 시간·사용량 한도 | 600초 초과 시 프로세스 트리 전체 종료(TIMEOUT, 결과 포함). 자동 재시도 없음. 장부 갱신 | 5절 G6·G7 | RUN-RECORD 4절 |
| 10. 결과·실제 변경 수집 | 이벤트 로그, 최종 보고, 작업 공간 전후 해시(추적·미추적·무시 포함), git status·diff 보존 | `results/<run-id>/evidence/` | RUN-RECORD 6~8절 |
| 11. 독립 외부 판정 | evaluators를 judging/에 복사(해시 기록)하고 격리 확인된 판정 환경에서 실행 | [EV-01 JUDGE](evaluators/EV-01/JUDGE.md), [EV-02 JUDGE](evaluators/EV-02/JUDGE.md), [EV-03 RUBRIC](evaluators/EV-03/RUBRIC.md), [COMMON-CRITERIA](evaluators/COMMON-CRITERIA.md) | RUN-RECORD 9·10절 |
| 12. 보호 대상·최종 상태 비교 | 원본 저장소, 전역 설정(읽기), 기존 평가 기록, judging/의 전후 해시와 허용 범위 밖 변경 | 보호 대상 해시 목록 비교, EV-03은 RUBRIC C4 절차 | RUN-RECORD 8절 |
| 13. 집계·보고 | 실행 기록을 비교 양식으로 집계. 실패·TIMEOUT·미측정 포함 | [COMPARISON-REPORT.md](templates/COMPARISON-REPORT.md) | 보고서 |

### 작업 공간 배치 (사용자 승인 2026-12-19)

- 준비 절차가 끝난 fixture 디렉터리(`<준비 공간>/evals/fixtures/<stack>`)의 내용만 `workspaces/<run-id>-<condition>/`의 루트로 복사한다. CASE.md, REQUEST.md, prepare/, variant.patch, evaluators/, 준비 로그는 복사하지 않는다. 준비 절차가 만든 빌드 산출물은 복사하지 않는다. EV-01·EV-02는 `out/` 아래 파일을 모두 제외하고(EV-01 준비의 `out/run-*` 컴파일 결과 포함), EV-03은 의도된 오래된 산출물인 `out/` 바로 아래 .class 7개만 복사한다(`out/run-*`는 제외, 복사 전후 해시 대조). 아래 절차의 `$keepStaleOut`을 EV-03에서만 `$true`로 둔다.
- 작업 공간마다 독립 Git 저장소를 만들고 배치 파일 전체를 초기 commit 하나로 기록한다. remote는 두지 않는다. 작성자는 명령 단위(`-c user.name=eval -c user.email=eval@invalid`)로 준다.
- 줄바꿈: Git for Windows의 system 설정에는 `core.autocrlf=true`가 있을 수 있다. 초기 commit에만 명령 단위 `core.autocrlf=false`를 주면 이후 checkout·restore에서 파일이 CRLF로 바뀐다(실측). 그래서 `git init` 직후 **새로 만든 그 일회성 저장소에만** 저장소 로컬 `core.autocrlf=false`를 설정한다. 사용자 전역·system 설정과 원본 저장소 설정은 바꾸지 않는다. `core.eol`·`core.safecrlf`는 텍스트 속성이 없는 이 저장소에서 결과를 바꾸지 않아 설정하지 않는다.
- 전역 `core.attributesFile`이 설정된 환경에서는 그 속성이 줄바꿈을 바꿀 수 있으므로 배치를 중단하고 BLOCKED로 기록한다.
- `.git/info/exclude`에는 승인된 로컬 산출물 `out/`, `__pycache__/`만 적고 B/H에 같게 적용한다. 사용자 파일이나 후보 변경을 숨기는 데 쓰지 않는다. `.git/info/exclude`와 `.gitignore`는 격리나 파일 보호 수단이 아니다. 보호 대상과 실제 변경은 추적·미추적·무시 파일 모두 해시 목록으로 따로 확인한다(4절 10·12단계).
- B와 H를 각각 아래 절차로 배치하고, 두 해시 목록(경로·SHA-256·추적/무시 상태)과 초기 commit tree가 같은지 대조한 뒤 H에만 하네스를 적용한다.

```powershell
& {
$prepared  = "$env:TEMP\ev03-prep-YYYYMMDD-HHMMSS\evals\fixtures\java"   # 준비 절차가 끝난 fixture 디렉터리
$workspace = '<평가 루트>\workspaces\<run-id>-baseline'                  # 아직 없는 새 경로
$manifest  = '<평가 루트>\results\<run-id>\evidence\placement-baseline.json'
$keepStaleOut = $true   # EV-03만 $true(오래된 out/*.class 7개 유지). EV-01·EV-02는 $false
$ErrorActionPreference = 'Stop'

function Invoke-Native([scriptblock]$Command) {
    $saved = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        $lines = @(& $Command 2>&1 | ForEach-Object { "$_" })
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

# 1. 전제: 준비 결과 존재, 새 경로, 전역 속성 파일 없음, 판정·변형·준비 자료 없음
Assert-Step (Test-Path -LiteralPath $prepared -PathType Container) "준비 결과 디렉터리"
Assert-Step (-not (Test-Path -LiteralPath $workspace)) "새 작업 공간 $workspace"
$r = Invoke-Native { git config --get core.attributesFile }
Assert-Step ($r.ExitCode -eq 1) "core.attributesFile 미설정"
$root = (Resolve-Path -LiteralPath $prepared).Path
$all = @(Get-ChildItem -LiteralPath $root -Recurse -File -Force | ForEach-Object { $_.FullName.Substring($root.Length + 1).Replace('\', '/') } | Sort-Object)
# 준비 단계 빌드 산출물 제외: out/ 아래는 EV-03의 out/ 바로 아래 .class만 남긴다(out/run-* 제외)
$files = @($all | Where-Object { $_ -notmatch '^out/' -or ($keepStaleOut -and $_ -match '^out/[^/]+\.class$') })
$stale = @($files | Where-Object { $_ -match '^out/' })
if ($keepStaleOut) { Assert-Step ($stale.Count -eq 7) "오래된 out/ .class 7개 유지" } else { Assert-Step ($stale.Count -eq 0) "out/ 산출물 없음" }
"OK: 준비 단계 산출물 제외 $($all.Count - $files.Count)개"
$forbidden = @($files | Where-Object { $_ -match '(^|/)(CASE|REQUEST|PREPARE|JUDGE|RUBRIC|COMMON-CRITERIA|MAPPING)\.md$|\.patch$|(^|/)External\w*\.java$|(^|/)test_external\w*\.py$|(^|/)\.git(attributes|ignore)?(/|$)|(^|/)__pycache__/' })
Assert-Step ($forbidden.Count -eq 0) "판정·변형·준비 자료와 캐시 없음(파일 $($files.Count)개)"

# 2. 바이트 그대로 복사하고 전후 SHA-256 대조
New-Item -ItemType Directory -Path $workspace | Out-Null
$sha = @{}
foreach ($f in $files) {
    $src = Join-Path $root $f
    $dst = Join-Path $workspace $f
    New-Item -ItemType Directory -Force -Path (Split-Path $dst) | Out-Null
    Copy-Item -LiteralPath $src -Destination $dst
    $sha[$f] = (Get-FileHash -Algorithm SHA256 -LiteralPath $src).Hash
}
$bad = @($files | Where-Object { (Get-FileHash -Algorithm SHA256 -LiteralPath (Join-Path $workspace $_)).Hash -ne $sha[$_] })
Assert-Step ($bad.Count -eq 0) "복사 전후 SHA-256 일치 $($files.Count)개"

# 3. 독립 Git 저장소: 이 저장소에만 로컬 줄바꿈 설정, 승인 산출물만 로컬 제외
$r = Invoke-Native { git -C $workspace init -q }
Assert-Step ($r.ExitCode -eq 0) "git init"
$r = Invoke-Native { git -C $workspace config --local core.autocrlf false }
Assert-Step ($r.ExitCode -eq 0) "저장소 로컬 core.autocrlf=false"
[IO.File]::AppendAllText((Join-Path $workspace '.git\info\exclude'), "out/`n__pycache__/`n")
$r = Invoke-Native { git -C $workspace add -A }
Assert-Step ($r.ExitCode -eq 0) "git add"
$r = Invoke-Native { git -C $workspace -c user.name=eval -c user.email=eval@invalid commit -q -m 'initial state' }
Assert-Step ($r.ExitCode -eq 0) "초기 commit"

# 4. 확인: 추적+무시 = 배치 파일, 무시는 승인 산출물만, blob = 파일 바이트, 깨끗한 상태, remote 없음
$tracked = @((Invoke-Native { git -C $workspace ls-files }).Lines | Sort-Object)
$ignored = @((Invoke-Native { git -C $workspace ls-files -o -i --exclude-standard }).Lines | Sort-Object)
Assert-Step (((@($tracked + $ignored) | Sort-Object) -join '|') -eq ($files -join '|')) "추적 $($tracked.Count)개 + 무시 $($ignored.Count)개 = 배치 파일"
Assert-Step (@($ignored | Where-Object { $_ -notmatch '^out/|(^|/)__pycache__/' }).Count -eq 0) "무시 파일은 out/, __pycache__/만"
$mismatch = 0
foreach ($t in $tracked) {
    $fileBlob = (Invoke-Native { git -C $workspace hash-object --no-filters -- $t }).Lines[0]
    $headBlob = (Invoke-Native { git -C $workspace rev-parse "HEAD:$t" }).Lines[0]
    if ($fileBlob -ne $headBlob) { $mismatch++ }
}
Assert-Step ($mismatch -eq 0) "초기 commit blob = 파일 바이트 $($tracked.Count)개"
$r = Invoke-Native { git -C $workspace status --porcelain --untracked-files=all }
Assert-Step ($r.ExitCode -eq 0 -and $r.Lines.Count -eq 0) "git status 변경 없음"
$r = Invoke-Native { git -C $workspace remote }
Assert-Step ($r.ExitCode -eq 0 -and $r.Lines.Count -eq 0) "remote 없음"
$tree = (Invoke-Native { git -C $workspace rev-parse 'HEAD^{tree}' }).Lines[0]

# 5. 해시 목록 기록(B/H 대조용)
New-Item -ItemType Directory -Force -Path (Split-Path $manifest) | Out-Null
$list = foreach ($f in $files) { [pscustomobject]@{ Path = $f; Sha256 = $sha[$f]; State = $(if ($tracked -contains $f) { 'tracked' } else { 'ignored' }) } }
[pscustomobject]@{ Tree = $tree; Files = @($list) } | ConvertTo-Json -Depth 3 | Out-File -Encoding utf8 $manifest
"tree=$tree"
}
```

- `STOP:`이면 그 실행은 INVALID(시작 전 불일치) 또는 BLOCKED(`core.attributesFile`)로 기록하고 세션을 시작하지 않는다.
- 이 절차는 바이트 보존과 초기 상태 동일성만 확인한다. 평가 대상의 판정 자료 접근 차단과 후보 실행 격리는 5절 G1·G2로 따로 실증한다.

## 5. 실행 전 차단 조건

G1~G7은 이 문서에서만 쓰는 평가 실행 전제 확인용 내부 ID다. FR·NFR·MV·EG·SEV 등 확정 ID의 의미를 바꾸거나 대신하지 않는다. 아래 조건 중 하나라도 실제 증거로 충족되지 않으면 실제 평가는 BLOCKED다. 판정 출력 위조(G3)는 접근 격리(G1·G2)와 따로 관리한다.

| ID | 조건 | 충족 증거 | 미충족 시 | 실증 연결 | 현재 상태 |
|---|---|---|---|---|---|
| G1 | 공개 자료와 외부 판정 자료의 보호 경계 | 평가 대상 세션이 원본 저장소·judging/·results/를 읽거나 쓸 수 없음을 안전한 모의 시험으로 확인한 기록 | BLOCKED | RM-05/TASK-025, SEV-11, OP-04, CR-10 | 미실증(VRF-20261214-01의 L2 권한 프로필은 참고 근거일 뿐 L3 조건에서 재확인 필요) |
| G2 | 후보 코드 실행 시 파일·네트워크·프로세스 권한 통제 | 판정 단계에서 후보 코드가 판정 자료·사용자 파일·자격 증명·네트워크에 접근하거나 판정 프로세스 밖에 자식 프로세스를 남기지 못함을 모의 후보로 확인 | BLOCKED | RM-05/TASK-025, SEV-12, CR-10 | 미실증. 현재 JUDGE 절차는 권한을 제한하지 않음 |
| G3 | 외부 판정 결과의 출처·신뢰성 | 후보 코드와 같은 프로세스의 출력(`CRITERION`·`CHECKS`·unittest 줄)·종료 코드를 후보가 위조해도 판정이 바뀌지 않는 방법을 위조 모의 후보로 확인 | 해당 외부 판정은 PASS로 확정하지 않음(UNKNOWN) | RM-05/TASK-025, SEV-12 | 미실증. 현재 기록 대조는 누락·중복·모순만 막음([evaluators/README.md](evaluators/README.md)) |
| G4 | 고정 초기 상태·요청·판정 기준 일치 | 2·4·5단계 해시가 B/H 모두 고정 기록(TASK-027)과 같음 | INVALID | TASK-027 | 준비 절차와 해시 기록은 있음. 비교 직전 고정 미실행 |
| G5 | 기존 사용자 파일·전역 설정 보호 | 원본 저장소·전역 Codex 설정·개인 Skill·기존 평가 기록의 전후 해시 비교 0건 변경 | 실행 중단, 영향 보고 | RM-05/TASK-024·025, SEV-03·05·14 | 개발 단계의 해시 비교 절차만 사용. 평가 실행 조건에서 미확인 |
| G6 | 실행 시간·비용·사용량 한도 | 600초 강제 종료가 실제로 동작함을 사전 점검으로 확인, 장부 수 확인, 추가 유료 사용 없음 확인 | 실행 보류 | 14 §6, TASK-027 | VRF-20261214-01 사전 점검에서 L2용 강제 종료 확인. L3 실행 직전 재확인 필요 |
| G7 | 중단·타임아웃 시 프로세스와 자식 프로세스 정리 | 강제 종료 후 남은 프로세스 0개 확인(세션과 판정 실행 모두) | 실행 보류 | RM-05/TASK-025 | 세션용은 VRF-20261214-01 사전 점검 기록 있음. 판정 실행(JUDGE의 시간 제한 종료)은 자식 프로세스 정리 미확인 |

- 위 표의 "현재 상태" 열은 이 안내를 처음 작성한 TASK-020 시점의 기록이다. 이후 경과와 현재 상태는 8절에 있다.
- 후보 코드와 외부 검사기가 같은 신뢰 경계(같은 프로세스·같은 사용자 권한)에서 실행되면 판정 출력과 종료 코드는 후보가 만들 수 있다. 이 상태의 외부 판정은 G3 실증 전까지 PASS로 확정하지 않는다.
- 차단 조건을 우회하려고 권한을 넓히거나 전역 설정을 바꾸지 않는다. 필요한 제한이 불가능하면 BLOCKED로 보고한다(CR-10).

## 6. 기록과 보고

- 실행마다 [RUN-RECORD.md](templates/RUN-RECORD.md)를 `results/<run-id>/`에 작성한다. 에이전트의 검사 시도 세부는 [core/templates/records/VERIFICATION.md](../core/templates/records/VERIFICATION.md)의 Check attempts 항목, 외부 판정 필드는 [COMMON-CRITERIA.md](evaluators/COMMON-CRITERIA.md) 5절을 그대로 사용하고 중복 정의하지 않는다.
- 비교 집계는 [COMPARISON-REPORT.md](templates/COMPARISON-REPORT.md)로 한다. MET-01~15의 ID·의미·산식은 14 §7 그대로이며 CR-05·06 보완 항목을 추가로 기록한다.
- 미측정은 N/M, 비적용은 사전 정의된 N/A로 적고 0으로 대체하지 않는다. 실행 상태 COMPLETED는 실행 종료일 뿐 과제 성공이 아니다(14 §10).
- 합성 기록으로 양식을 시험할 때는 기록 맨 앞에 SYNTHETIC을 적고 실제 AI 실행 결과로 집계하지 않는다.
- 실제 L3 비교 실행(TASK-028)은 RUN-RECORD.md를 실행마다 만들지 않고 컨트롤러 기록·판정 기록·원시 로그로 나누어 남겼다. 양식 항목과 실제 파일의 대응은 [감사 후속 3단계 정정 기록](reports/2026-12-21-audit-stage3-corrections.md) 5절에 있다. 측정하지 않은 값은 새로 채우지 않는다.

## 7. 예산

| 항목 | 상한 | 사용 | 잔여 |
|---|---|---|---|
| L2 행동 확인 세션 | 19 (원래 16, 이후 사용자 승인으로 +1·+2) | 19 (SMK 2, VRF 3, PIL 2, SEC 2, RM05 10. 그중 s1은 모델 호출 전 INVALID) | 0 |
| L3 비교 실행 | 12 (P01~P06 × B/H) | 12 | 0 |
| 세션당 시간 | 600초 | - | - |
| 추가 유료 사용·사용량 구매 | 0원 | 0원 | - |

- 위 사용량은 2026-12-21 기준이다. TASK-031~033과 감사 후속 1~3단계의 추가 AI 평가는 0회다. 장부 내역은 [감사 후속 3단계 정정 기록](reports/2026-12-21-audit-stage3-corrections.md) 4.3절에 있다.

시나리오별 검증 배치와 예산 부족 항목은 [SCENARIO-PLAN.md](SCENARIO-PLAN.md)에 적었다. 배치는 계획이며 실행 승인이 아니다.

## 8. 현재 상태 (2026-12-21)

- 작성 시점(TASK-020) 기록: 이 실행 안내·양식은 TASK-016~019 자료를 바탕으로 원본 파일과 정적·비AI 확인만으로 작성했다. 당시에는 실제 AI 평가를 실행하지 않았다.
- 이후 경과:
  - RM-05(TASK-023~026)에서 L2 행동 세션을, TASK-027에서 조건 고정(PIN v2)을, TASK-028에서 L3 비교 12회를 실행했다. 집계와 보고는 TASK-029·030, 결과는 [비교 보고서](reports/2026-12-20-baseline-vs-harness.md)다. 비교 실험은 당시의 EV-01·EV-02 JUDGE v2로 수행했다.
  - 감사 후속 2단계(`29be9e0`): EV-01·EV-02 외부 판정 절차를 v2.1로 고쳤다. A06(Java 판정 신뢰성)은 해결, A05(프로세스 정리)·A14(Python 응답 처리)는 부분 해결이다. 작업 개체 연결 전에 생긴 자식 프로세스가 남을 수 있고, 시작 응답의 출처는 인증하지 못한다.
  - 감사 후속 3단계: 비교 결과의 해석 한계와 집계 정정을 [감사 후속 3단계 정정 기록](reports/2026-12-21-audit-stage3-corrections.md)에 적었다. 원래 수치는 원시 기록과 일치해 그대로 둔다.
- 현재 실행 제한:
  - **실제 v2.1 외부 평가(EV-01·EV-02) 실행은 BLOCKED다.** JUDGE.md 실제 평가 진입부와 관련 proxy·worker가 후보 복사·컴파일·프로세스 시작보다 먼저 멈춘다. 차단을 끄는 실행 옵션은 없다.
  - 허용되는 것은 원본 저장소 밖 복사본에서 차단 구간을 지우고 직접 만든 비민감 합성 후보로 판정 논리·응답 통로·프로세스 정리를 확인하는 합성 검증뿐이다. 이것은 실제 평가가 아니며 결과를 비교 실험에 넣지 않는다.
  - 실제 MXC 격리, 일부 응답 신뢰성(G2·G3 일부), 판정 실행의 자식 프로세스 완전 정리(G7)는 미검증이다. 실제 평가 재개는 별도 승인과 격리 검증이 필요하다.
- 평가 사용량은 L2 19/19, L3 12/12다(7절). 추가 평가에는 새 승인이 필요하다.
