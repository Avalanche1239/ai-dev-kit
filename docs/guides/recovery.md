# 복구 가이드 — 중단, 롤백, 제거

하네스 적용 작업이 중간에 멈췄을 때, 특정 적용 작업 이전으로 되돌릴 때(롤백), 하네스 구성을 걷어낼 때(제거)의 수동 절차다. 적용 절차는 [신규 프로젝트 적용 가이드](apply-new-project.md)와 [기존 프로젝트 적용 가이드](apply-existing-project.md), 전체 입구는 [Quick Start](quick-start.md)를 본다. 상태·소유권·복구 표의 단일 기준은 [15단계 설계](../planning/15-installation-update-rollback.md) §3, §7, §10이고 경로·권한은 [16단계 보안 정책](../planning/16-security-permissions.md)을 따른다.

이 가이드는 자동 롤백 도구가 아니다. 복구도 적용과 같이 미리보기, 사용자 승인, 파일 하나 단위의 수동 작업, 기록 순서로 진행한다.

**이 버전의 지원 범위:** 가이드 명령은 대상 파일을 before 사본으로 되돌리거나 지우지 않는다. [R1]은 파일별 상태를, [R2]는 검증된 before 사본과 현재 파일의 차이를, [R3]은 제거 후보와 그 근거를 보여 줄 뿐이다. 실제 복원·삭제는 사용자가 그 결과를 보고 직접 판단해 처리한다. 파일을 열기 전의 교체나 소유권을 명령이 확정할 수 없기 때문이다(독립 재검토 반례). 이 제한은 복구 요구사항(FR-07-06 등)이 충족됐다는 뜻이 아니다. `git reset --hard`, `git clean`, 전체 checkout, 폴더 전체 덮어쓰기를 기본 복구 방법으로 쓰지 않는다.

## 1. 공통 준비

1. 대상 Git 루트와 사용자 변경을 확인한다([신규 가이드](apply-new-project.md) [N1], [N3]). [N2]가 불러온 파일 처리 함수([scripts/adk-file-ops.ps1](../../scripts/adk-file-ops.ps1))를 아래 블록이 쓴다. 복구 중에도 staged, unstaged, 미추적 사용자 변경과 Git index를 바꾸지 않는다.
2. 복구 대상 operation의 JOURNAL과 INSTALLATION을 읽는다. 기록은 판단 자료일 뿐이고 실제 파일과 대조해야 한다.
3. 복구 작업 자체에도 새 operation ID와 JOURNAL을 만든다. 복구가 지금 상태를 다시 바꾸므로 복구 전 현재 파일의 보호 사본을 필요한 범위에서 만든다([기존 가이드](apply-existing-project.md) [E3]).
4. 파일별 복구 계획을 미리보기로 보여 주고 승인받는다. 승인된 파일만 다룬다.

## 2. 중단·부분 실패 확인

JOURNAL에 적힌 마지막 진행 상태와 실제 파일을 비교해 파일마다 지금 어디에 있는지 정한다.

```powershell
# [R1] JOURNAL의 파일별 식별과 실제 파일 비교 (값은 JOURNAL에서 옮겨 적는다. 파일을 바꾸지 않음)
$ErrorActionPreference = 'Stop'
$files = @(
    @{ Rel = '<대상 상대 경로>'; Before = '<변경 전 SHA-256 또는 ABSENT>'; Applied = '<적용 후 SHA-256, 기록이 없으면 빈 값>'; AppliedId = '<CREATED·MERGED 줄의 파일 식별, 없으면 빈 값>' }
)
$id = '^([0-9A-Fa-f]{64}|ABSENT)$'
foreach ($f in $files) {
    $r = Test-SafePath $root $f.Rel
    if ($r -ne 'OK') { '{0}: UNKNOWN(경로 확인 실패: {1})' -f $f.Rel, $r; continue }
    $now = Get-AdkFileState (Join-Path $root $f.Rel)
    $nowSha = if ($now) { $now.Sha } else { 'ABSENT' }
    $state = if ("$($f.Before)" -notmatch $id) { 'UNKNOWN(변경 전 식별 없음 또는 형식 오류)' }
             elseif ($nowSha -eq "$($f.Before)".ToUpperInvariant()) { '변경 전 상태(내용 기준: 미실행 또는 되돌려짐)' }
             elseif ("$($f.Applied)" -notmatch $id) { 'UNKNOWN(변경 전과 다르나 적용 후 식별 없음)' }
             elseif ($nowSha -ne "$($f.Applied)".ToUpperInvariant()) { 'CONFLICT(기록과 다름: 사용자 수정 또는 부분 쓰기)' }
             elseif ("$($f.AppliedId)" -notmatch '^[0-9A-F]{8}-[0-9A-F]{16}$') { 'UNKNOWN(내용은 적용 직후와 같으나 파일 식별 기록 없음)' }
             elseif ($now.Id -ne $f.AppliedId) { 'UNKNOWN(내용은 적용 직후와 같으나 다른 파일: 교체 가능성)' }
             else { '적용 직후 상태(내용·파일 식별 일치)' }
    '{0}: {1}' -f $f.Rel, $state
}
```

| 결과 | 판정 | 다음 |
|---|---|---|
| 모든 파일이 변경 전 상태 | 대상 무변경 | 작업을 다시 계획하거나 종료. INSTALLATION을 새로 쓰지 않음 |
| 내용은 적용 직후와 같으나 파일 식별이 없거나 다름 | UNKNOWN | 같은 파일이라고 보지 않음. 다른 작성자·편집기가 바꿔 넣은 파일일 수 있으므로 복원·제거 후보로 쓰지 않고 사용자가 확인 |
| 일부는 적용 직후, 나머지는 변경 전 | PARTIAL | 실제 바뀐 파일만 목록으로 만들고 재개 또는 복구를 사용자가 선택 |
| 변경 전·적용 후 식별이 모두 있고 현재가 둘 다와 다른 파일이 있음 | CONFLICT | 그 파일은 재개·복구 모두 멈추고 차이를 보고 |
| JOURNAL이 없거나, 변경 전 식별이 비어 있거나 형식이 맞지 않음 | UNKNOWN | 변경 전 상태로도 충돌로도 판단하지 않음. 자동 재개·복구를 차단하고 부족한 근거를 보고 |
| 현재가 변경 전과 다르지만 적용 후 식별이 비어 있음 | UNKNOWN | 적용 직후인지 사용자 수정인지 판단할 수 없음. 자동 재개·복구를 차단하고 부족한 근거를 보고 |

- 식별 값은 SHA-256 64자리 또는 `ABSENT`만 인정한다. 그 밖의 값이나 자리표시자가 남아 있으면 UNKNOWN이다.
- 경로가 안전하지 않으면(루트 밖, 링크·junction, 대소문자·짧은 이름 별칭) 그 파일은 UNKNOWN이다. 현재 파일을 읽지 못하면 [R1]이 멈추며, 그 파일을 ABSENT로 보지 않는다.
- [R1]의 "적용 직후 상태"는 내용과 파일 식별이 기록과 같다는 뜻이다. 그래도 그 파일을 이 작업이 만들었다는 소유권 확정은 아니다. 파일 식별이 기록에 없거나 다르면 내용이 같아도 UNKNOWN이다.
- UNKNOWN 파일이 하나라도 있으면 작업 전체를 "대상 무변경"이나 PARTIAL로 확정하지 않는다. 근거를 보완할지, 그 파일을 사용자가 직접 확인할지는 사용자가 정한다.

- 재개는 변경 전 상태인 파일이 승인 범위 안에 있고, 이미 적용한 파일이 적용 직후 상태이며, 백업 확인이 끝난 경우에만 한다. 하나라도 맞지 않으면 차단한다.
- 부분 복구는 실제로 바뀐 파일만 적용 순서의 역순으로 검토한다. 바뀌지 않은 파일은 건드리지 않는다.

## 3. 롤백 — 특정 작업 이전 상태로

롤백은 하나의 operation이 바꾼 파일만 그 작업 직전 상태로 돌린다. 저장소 전체를 이전 commit으로 돌리는 것이 아니다.

| 파일 | 조건 | 롤백 방법 |
|---|---|---|
| 그 작업에서 CREATE한 파일 | `CREATED` 기록의 SHA-256·파일 식별과 현재 파일이 같음 | [R3]이 제거 후보와 근거를 보여 줌. 참조를 확인한 뒤 삭제는 사용자가 직접 |
| 그 작업에서 CREATE한 파일 | 적용 후 사용자 수정, 또는 `CREATED` 기록·파일 식별 없음·불일치 | 제거 후보가 아님. 사용자 소유로 두거나 사용자가 직접 정리 |
| 그 작업에서 MERGE한 파일 | 현재 = 적용 직후(내용·파일 식별), before 사본 해시 확인 | [R2]가 복원 후보와 차이를 보여 줌. 되돌릴지와 방법은 사용자가 정함 |
| 그 작업에서 MERGE한 파일 | 적용 후 사용자 수정, 파일 교체, 부분 쓰기 | 복원 후보가 아님. [R2]의 차이로 하네스 변경만 빼는 후보를 만들고 승인 후 수동 편집 |
| REUSE한 파일 | - | 바꾸지 않음 |
| before 사본 누락·해시 불일치, 이전 형식 사본, 경로 불확실 | - | 그 파일은 [R2]가 멈춤. 사용자가 직접 비교·판단 |

- 여러 번 적용한 경우 롤백 기준은 그 operation의 직전 상태다. 오래된 작업의 백업을 최신 파일에 바로 덮어쓰지 않는다.
- 공유 INSTALLATION도 관리 파일이다. 롤백 뒤 실제 상태에 맞게 고치고, 롤백한 작업은 History에 롤백 결과로 남긴다.
- 로컬 제외 규칙을 바꾼 작업을 롤백할 때는 로컬 기록이 남아 있는지 먼저 확인한다(5절).

```powershell
# [R2] MERGE 파일 하나의 복원 후보 확인: 검증된 before 사본과 현재 파일의 차이를 보여 준다. 파일을 바꾸지 않는다
$ErrorActionPreference = 'Stop'
$targetOp    = '<복구 대상 operation ID>'
$opBase      = '<복구 대상 operation의 백업 기준 폴더. 기본 위치면 빈 문자열>'
$rel         = '<대상 상대 경로>'
$copyRel     = '<JOURNAL의 before 사본 참조, 예: before\docs\INDEX.md.adkcopy>'
$beforeHash  = '<JOURNAL의 변경 전 SHA-256>'
$appliedHash = '<JOURNAL의 MERGED 줄 SHA-256>'
$appliedId   = '<JOURNAL의 MERGED 줄 파일 식별>'
Assert-Step ($targetOp -match '^[A-Za-z0-9][A-Za-z0-9._-]{0,63}$' -and $targetOp -notmatch '\.\.') "operation ID 형식: $targetOp"
Assert-Step ($beforeHash -match '^[0-9A-Fa-f]{64}$' -and $appliedHash -match '^[0-9A-Fa-f]{64}$') "기록한 식별 형식: $rel"
Assert-Step ($copyRel -match '^before[\\/].+\.adkcopy$') "현행 형식 before 사본 참조(이전 형식은 자동 처리 안 함): $copyRel"
if ($opBase) { $bkBase = [IO.Path]::GetFullPath($opBase).TrimEnd('\'); $opRel = $targetOp } else { $bkBase = $root; $opRel = ".ai-dev-kit\local\backups\$targetOp" }
$r = Test-SafePath $bkBase $opRel
Assert-Step ($r -eq 'OK') "백업 위치 경로 안전 ($r)"
$opBk = Join-Path $bkBase $opRel
$r = Test-SafePath $opBk $copyRel
Assert-Step ($r -eq 'OK') "before 사본 경로 안전: $copyRel ($r)"
$r = Test-SafePath $root $rel
Assert-Step ($r -eq 'OK') "대상 경로 안전: $rel ($r)"
$copy = Read-AdkFile (Join-Path $opBk $copyRel)
Assert-Step ($copy.Sha -eq $beforeHash.ToUpperInvariant()) "before 사본 = 변경 전: $rel"
$now = Get-AdkFileState (Join-Path $root $rel)
$why = if (-not $now) { '현재 파일 없음' }
       elseif ($now.Sha -ne $appliedHash.ToUpperInvariant()) { '현재 내용이 적용 직후와 다름(사용자 수정 또는 부분 쓰기)' }
       elseif ($appliedId -notmatch '^[0-9A-F]{8}-[0-9A-F]{16}$') { '적용 직후 파일 식별 기록 없음' }
       elseif ($now.Id -ne $appliedId) { '내용은 같으나 다른 파일(교체 가능성)' }
       elseif ($now.Links -ne 1) { '하드 링크가 있는 파일' }
       else { '' }
if ($now) { Invoke-AdkGit @('--no-pager', 'diff', '--no-index', '--no-color', '--', (Join-Path $opBk $copyRel), (Join-Path $root $rel)) @(0, 1) }
if ($why) { "MANUAL | $rel | 복원 후보 아님: $why | 사용자가 직접 비교·판단" }
else { "RESTORE-CANDIDATE | $rel | 현재 = 적용 직후(내용·파일 식별) | 검증된 before 사본 $copyRel | 되돌릴지는 사용자가 판단" }
```

`$root`와 파일 처리 함수는 [신규 가이드](apply-new-project.md) [N2], [N3]에서 준비한다. 복구 대상 operation의 백업이 프로젝트 밖에 있으면 `$opBase`에 그 기준 폴더(그 작업의 [N5] `$backupBase`)를 준다.

- [R2]는 파일을 쓰지 않는다. 위의 diff는 before 사본(앞)과 현재 파일(뒤)의 차이다. `RESTORE-CANDIDATE`도 "자동 복원해도 된다"는 뜻이 아니라 기록과 현재 파일이 맞는다는 뜻이다.
- 되돌리기로 정했으면 사용자가 직접 처리한다. 가이드 명령으로 처리하려면 되돌린 내용을 새 적용 후보로 만들어([C1]·[C2], before 사본 내용을 후보에 옮김) 새 operation으로 미리보기·승인·[E3]·[E6]을 거친다. 이때 [E6]이 현재 내용과 파일 식별을 쓰기 핸들 안에서 다시 확인한다.
- before 사본은 JOURNAL에 적힌 사본 참조로 찾는다. 대상 경로에서 사본 이름을 다시 계산하지 않는다.
- 이전 가이드로 만든 백업(접미사 없는 사본, 경로 구분자를 `__`로 바꾼 이름 등)은 [R2]가 다루지 않고 멈춘다. 이 사본을 변환하거나 지우지 않는다. 사용자가 직접 열어 비교한다. 같은 operation의 서로 다른 파일이 같은 이름을 썼다면 한쪽 사본이 다른 쪽으로 덮어써졌을 수 있다.
- 현재 내용이 적용 직후와 같아도 파일 식별이 기록과 다르면, 다른 작성자나 편집기가 같은 내용의 파일로 바꿔 넣은 것일 수 있다. 복원 후보로 보지 않는다.
- 하드 링크가 있는 파일은 후보로 보지 않는다. 직접 고치면 연결된 다른 이름의 파일도 함께 바뀌므로 원본 덮어쓰기를 피한다.

## 4. 제거 — 하네스 구성 걷어내기

제거는 최초 설치 뒤의 모든 관리 작업 이력(INSTALLATION History, 각 JOURNAL)을 검토해 하네스가 추가한 구성과 변경을 뺀다.

| 소유권 | 처리 |
|---|---|
| CREATED | [R3]이 제거 후보와 근거를 보여 준다. 삭제는 사용자가 참조를 확인하고 직접 한다. 적용 후 수정됐으면 후보가 아니며 사용자 소유로 넘길지 묻는다 |
| MERGED | 하네스가 넣은 부분만 검토해 빼는 후보를 만들고 승인 후 수동 편집. 사용자가 그 뒤 고친 부분은 보존 |
| REUSED | 바꾸지 않음. 원래 사용자 파일이다 |
| 관리 기록 밖 사용자 파일 | 바꾸지 않음 |

- 근거(before 사본, 적용 후 식별, JOURNAL)가 부족하면 그 파일의 제거를 차단하고 UNKNOWN과 부족한 근거를 보고한다. 기록이 모두 있는데 현재 파일이 기록과 다르면 CONFLICT로 보고한다.
- `.ai-dev-kit/` 폴더에 사용자 파일, 백업, 인계·검증 기록이 남아 있으면 폴더 전체를 지우지 않는다.
- CREATED 파일 하나의 제거 후보 확인(롤백·제거 공통)은 아래 [R3]으로 한다. [R3]은 파일을 지우지 않는다.

```powershell
# [R3] CREATED 파일 하나의 제거 후보 확인: JOURNAL의 CREATED 줄과 현재 파일을 대조한다. 파일을 지우지 않는다
$ErrorActionPreference = 'Stop'
$createdLine = '<JOURNAL에 적은 CREATED 줄 전체, 예: CREATED | docs/a.md | SHA-256 … | 파일 식별 …>'
$m = [regex]::Match($createdLine, '^CREATED \| (.+?) \| SHA-256 ([0-9A-Fa-f]{64}) \| 파일 식별 ([0-9A-F]{8}-[0-9A-F]{16})$')
Assert-Step $m.Success 'CREATED 기록 형식(MERGED 등 다른 기록은 제거 근거가 아님)'
$rel = $m.Groups[1].Value; $appliedHash = $m.Groups[2].Value.ToUpperInvariant(); $createdId = $m.Groups[3].Value
$r = Test-SafePath $root $rel
Assert-Step ($r -eq 'OK') "대상 경로 안전: $rel ($r)"
$now = Get-AdkFileState (Join-Path $root $rel)
$why = if (-not $now) { '현재 파일 없음' }
       elseif ($now.Sha -ne $appliedHash) { '현재 내용이 적용 직후와 다름(사용자 수정)' }
       elseif ($now.Id -ne $createdId) { '파일 식별이 CREATED 기록과 다름(다른 작성자·교체 가능성)' }
       elseif ($now.Links -ne 1) { '하드 링크가 있는 파일' }
       else { '' }
if ($why) { "KEEP | $rel | 제거 후보 아님: $why" }
else { "REMOVE-CANDIDATE | $rel | 내용·파일 식별이 CREATED 기록과 같음 | 소유권은 기록 기준이며 확정 아님 | 삭제는 사용자가 직접" }
```

- [R3]은 파일을 지우지 않는다. 이 버전의 파일 처리 함수에는 삭제 기능이 없으며, 다른 블록으로 대신 지우지 않는다.
- `$createdLine`은 [N6]이 출력해 JOURNAL에 적은 `CREATED` 줄 그대로여야 한다. `MERGED` 줄이나 값 두 개만 옮겨 적은 입력은 받지 않는다. 함께 JOURNAL·INSTALLATION에서 그 파일의 작업 종류가 CREATE이고 변경 전 상태가 ABSENT인지 사용자가 확인한다.
- 내용과 파일 식별이 같아도 소유권을 확정하지 않는다. 사용자가 그 파일을 쓰고 있는지, 다른 파일이 참조하는지 확인하고 직접 지운다.
- JOURNAL에 `CREATED` 줄(SHA-256과 파일 식별)이 없으면 그 파일은 생성 여부와 소유권을 확인할 수 없으므로 제거 후보가 아니다. 이전 가이드로 적용해 파일 식별이 없는 파일도 같다.
- 편집기가 다른 이름으로 저장한 뒤 바꿔치기하는 방식으로 고친 파일은 내용이 같아도 파일 식별이 달라진다. 이때도 후보가 아니며 사용자에게 넘긴다.
- 진입 지침에서 공통 원칙 참조를 빼는 것과 `.ai-dev-kit/principles.md` 삭제를 함께 검토한다. 한쪽만 하면 깨진 참조가 남는다.
- 제거 뒤 승인된 새 세션에서 지침·Skill·참조가 실제로 빠졌는지 확인해야 REMOVED로 기록한다. 확인 전에는 REMOVED로 적지 않는다.

## 5. 기록과 백업 보존

- 백업과 JOURNAL은 복구나 제거가 끝나고 결과를 확인하기 전에 지우지 않는다.
- 로컬 기록이 남아 있는 동안 `.ai-dev-kit/local/.gitignore`(`*` 한 줄)를 지우거나 바꾸지 않는다. 바뀌면 루트 규칙에 따라 백업·저널이 Git에 보일 수 있다.
- 루트 등 `.gitignore`를 되돌리거나 지우는 일은 사용자가 직접 하더라도, 먼저 `Assert-LocalRule $root`로 로컬 보호 규칙이 그대로인지 확인한다. 아니면 그 변경을 하지 않는다. 바꾼 뒤 보이는지 확인하는 것만으로는 보호 조건을 충족하지 않는다. 이 버전의 가이드 명령과 파일 처리 함수는 `.gitignore`를 되돌리거나 바꾸지 않는다. 로컬 규칙을 유지할 수 없으면 그 변경을 하지 않고 BLOCKED로 둔다.
- 이전 가이드로 만든 작업에는 `.ai-dev-kit/local/.gitignore`가 없을 수 있다. 그 상태에서 루트 `.gitignore`를 바꾸지 않는다. 먼저 사용자가 이 파일을 `*` 한 줄로 직접 만들고 `Assert-LocalRule`을 확인한다.
- 복구 보고와 공유 INSTALLATION에 백업 원문, 사용자 파일 내용, 비밀값, 절대 경로를 넣지 않는다.
- 백업·저널의 최종 삭제나 보관은 사용자가 따로 승인한다.

## 6. 보고

복구 작업마다 다음을 보고한다: 대상 operation, 파일별 판정과 처리, 차단된 파일과 이유, 보존한 사용자 변경, 복구 후 Git index와 status 비교 결과, 새 세션 확인 여부, 남은 기록과 보존 위치. 복구하지 못한 항목이 남으면 정상 복구나 REMOVED로 표시하지 않는다.
