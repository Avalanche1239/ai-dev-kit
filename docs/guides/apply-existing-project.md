# 기존 프로젝트 적용 가이드

이미 지침, 문서, Skill, 검증 명령, 사용자 변경이 있는 프로젝트에 하네스를 수동으로 적용하거나 수동으로 업데이트하는 절차다. 14단계 흐름, 구성 선택, 기본 명령([N1]~[N7])은 [신규 프로젝트 적용 가이드](apply-new-project.md)와 같다. 이 문서는 기존 상태 때문에 달라지는 판단과 추가 확인만 다룬다. 중단·롤백·제거는 [복구 가이드](recovery.md)를 본다. 정책 기준은 [15단계 설계](../planning/15-installation-update-rollback.md)와 [16단계 보안 정책](../planning/16-security-permissions.md)이다.

**적용·복구 안전 기준은 현재 FAIL이다.** 기존 프로젝트 원본에 전체 구성을 일괄 적용하는 것은 권장하지 않는다. 먼저 [Quick Start](quick-start.md) 1절의 현재 제한을 확인하고, 분리된 복사본에서 필요한 구성만 시작한다. 실제 사용자 운영 프로젝트에는 적용한 적이 없다.

## 1. 기본 원칙

- 같은 역할을 하는 기존 지침과 문서가 있으면 그것을 재사용한다(REUSE). 템플릿으로 바꾸지 않는다.
- 기존 지침 전체를 교체하지 않는다. 필요한 부분만 승인된 최소 병합(MERGE)으로 반영한다.
- 같은 이름의 Skill을 자동으로 덮어쓰지 않는다.
- 충돌이 있으면 선택지를 제시하고 사용자가 정할 때까지 그 파일은 적용하지 않는다(CONFLICT).
- 사용자의 staged, unstaged, 미추적 변경과 Git index를 그대로 둔다. stage, unstage, stash, reset, checkout, clean을 하지 않는다.
- 같은 원본 commit과 구성으로 다시 적용해 실제 변경이 없으면 파일과 INSTALLATION을 바꾸지 않는다.
- 하네스 설치 승인은 대상 프로젝트의 기능 작업, commit·push, 외부 게시, 유료 실행을 승인하지 않는다.

## 2. 상황별 처리

| 상황 | 확인 | 처리 |
|---|---|---|
| 루트 `AGENTS.md`가 있음 | 내용, 크기, 공통 원칙 참조 여부 | 템플릿과 비교해 빠진 항목(공통 원칙 참조, 문서 경로, 검증 계약)만 MERGE 후보로 제시. 이미 충족하면 REUSE |
| `AGENTS.override.md`가 있음 | 같은 위치의 `AGENTS.md`보다 먼저 선택되는지 | override가 유효 지침이므로 `AGENTS.md`만 바꾸면 반영되지 않는다. 어느 파일을 고칠지 사용자에게 묻는다. 충돌을 숨기려고 override를 새로 만들지 않는다 |
| 하위 디렉터리에 지침이 있음 | 작업 대상 경로의 유효 지침 | 루트 지침만 바꾸지 않았는지, 하위 지침과 모순이 없는지 확인. 하위 지침은 사용자가 요청할 때만 바꾼다 |
| 같은 이름 Skill, 내용 동일 | 양쪽 `SKILL.md`와 front matter `name`, 숨김 파일을 포함한 전체 파일의 상대 경로와 해시([E2]) | 필수 파일과 name을 확인했고 파일 목록과 내용이 모두 같을 때만 REUSE. 파일을 다시 쓰지 않는다 |
| 같은 이름 Skill, 내용 다름 또는 확인 불가 | 경로, 내용 차이, 한쪽에만 있는 파일, `SKILL.md` 누락, name을 확정할 수 없음, 읽지 못한 파일·링크, 다른 폴더의 같은 front matter `name`, 출처(프로젝트 고유 Skill인지) | CONFLICT. 기존 유지, 다른 이름으로 설치, 승인된 교체 중 사용자 선택. 선택 전 적용하지 않는다 |
| 기존 프로젝트 문서·검증 명령 | README, docs, 빌드·테스트 스크립트, CI 설정 | 역할을 충족하면 REUSE하고 진입 지침에 그 경로를 적는다. 검증 명령은 실제로 실행 가능한 것만 쓴다 |
| `.ai-dev-kit/`가 이미 있음 | INSTALLATION 존재와 내용, 다른 용도 사용 여부 | INSTALLATION이 있으면 이전 관리 기록으로 읽고 수동 업데이트(4절)로 처리한다. 하네스와 무관한 용도면 CONFLICT로 보고 사용자에게 다른 경로를 정하게 한다 |
| 기존 `.gitignore`·로컬 제외 규칙 | 제외 범위, `.ai-dev-kit/` 전체를 무시하는지, `.ai-dev-kit/local`을 다시 포함하는 예외 규칙 | 로컬 기록 폴더는 [N5]의 `.ai-dev-kit/local/.gitignore`(`*` 한 줄)로 스스로 제외된다. 이미 있는 이 파일이 `*` 한 줄이 아니면 [N5]가 멈춘다. `.gitignore`는 자동으로 만들거나 바꾸지 않는다. 루트 규칙 변경이 필요하면 차이를 제시하고 사용자가 직접 고친다([E5]). 공유 기록까지 숨기는 규칙은 사용자와 조정 |
| 로컬 기록 파일이 이미 Git에 추적 중 | `git ls-files -- .ai-dev-kit/local` | 제외 규칙은 추적 중인 파일에 적용되지 않는다. 그 위치에 백업·저널을 쓰지 않고 승인된 프로젝트 밖 위치를 쓴다. 추적 해제는 사용자가 따로 정한다 |
| staged·unstaged·미추적 사용자 변경 | `status`, `ls-files -s` | 변경이 있는 경로는 적용 대상에서 빼거나 사용자 결정 전 차단. 적용 전후 `ls-files -s`가 같아야 한다 |
| 승인 뒤 파일이 바뀜 | [E4] 직전 재확인, [N6]·[E6]이 쓰기 핸들 안에서 하는 내용·파일 식별 확인 | 대상 파일(같은 내용의 다른 파일로 바뀐 경우 포함)이나 준비 공간의 적용 후보가 미리보기 때의 식별과 다르면 그 파일은 적용하지 않고 다시 미리보기한다 |
| 링크·junction·reparse point, 대소문자·짧은 이름 별칭, 하드 링크 | [N4] `Test-SafePath`, 파일 처리 함수의 실제 위치·링크 수 확인 | 경계가 불명확하면 차단. 링크 대상 파일이나 하드 링크된 파일을 대신 고치지 않는다 |
| 읽기·쓰기 권한 부족 | 실제 접근 오류 | 권한을 올리거나 ACL을 바꾸지 않는다. 가능한 부분과 차단된 부분을 나누어 보고하고 사용자가 직접 적용하도록 안내 |

## 3. 추가 명령 (Windows PowerShell 5.1)

[신규 가이드](apply-new-project.md)의 [N1]~[N3]을 먼저 실행해 파일 처리 함수([scripts/adk-file-ops.ps1](../../scripts/adk-file-ops.ps1)), `$root`, `$indexBefore`, `$stage`를 준비한다. 백업이 필요한 블록([E3], [E6])은 [N4]의 `$rels`와 [N5]의 `$bk`도 쓴다. 자리표시자 `'<...>'`는 실제 값으로 바꾼다. 블록이 `STOP:`이나 오류로 끝나면 나머지는 실행되지 않으며, 다음 블록으로 넘어가지 않는다.

### [E1] 기존 지침·Skill 확인

```powershell
# [E1] 지침과 Skill의 현재 식별 기록(지침은 정확한 파일명만, Skill은 .agents\skills 아래만)
$ErrorActionPreference = 'Stop'
foreach ($g in Find-Guidance $root) {
    if ($g.Kind -eq 'LINK') { "LINK(탐색 안 함): $($g.Rel)"; continue }
    '{0}  {1}' -f (Read-AdkFile (Join-Path $root $g.Rel)).Sha, $g.Rel
}
$skills = Join-Path $root '.agents\skills'
if (Test-Path -LiteralPath $skills) {
    Assert-Step ((Test-SafePath $root '.agents\skills') -eq 'OK') '.agents\skills 경로 안전'
    foreach ($f in Get-TreeFiles $skills) { '{0}  .agents\skills\{1}' -f (Read-AdkFile (Join-Path $skills $f)).Sha, $f }
}
```

### [E2] 같은 이름 Skill 비교

```powershell
# [E2] 같은 이름 Skill을 필수 파일·front matter name·숨김 파일까지 비교. 하나라도 확인하지 못하면 REUSE가 아니다
$ErrorActionPreference = 'Stop'
$skill = '<skill 이름>'
$skillSrc = Join-Path $stage "core\skills\$skill"
$skillDst = Join-Path $root ".agents\skills\$skill"
Assert-Step ((Test-SafePath $stage "core\skills\$skill") -eq 'OK') "원본 Skill 경로 안전: $skill"
Assert-Step ((Test-SafePath $root ".agents\skills\$skill") -eq 'OK') "대상 Skill 경로 안전: $skill"
$a = @(Get-TreeFiles $skillSrc)
$b = @(Get-TreeFiles $skillDst)
$diff = @()
if ($a -cnotcontains 'SKILL.md') { $diff += '원본에 SKILL.md 없음' } elseif ((Get-SkillName (Join-Path $skillSrc 'SKILL.md')) -cne $skill) { $diff += '원본 SKILL.md의 name을 확정할 수 없거나 폴더 이름과 다름' }
if ($b -cnotcontains 'SKILL.md') { $diff += '대상에 SKILL.md 없음' } elseif ((Get-SkillName (Join-Path $skillDst 'SKILL.md')) -cne $skill) { $diff += '대상 SKILL.md의 name을 확정할 수 없거나 폴더 이름과 다름' }
foreach ($n in $a) { if ($b -cnotcontains $n) { $diff += "$n 원본에만 있음" } }
foreach ($n in $b) { if ($a -cnotcontains $n) { $diff += "$n 대상에만 있음" } }
foreach ($n in $a) { if (($b -ccontains $n) -and (Read-AdkFile (Join-Path $skillSrc $n)).Sha -ne (Read-AdkFile (Join-Path $skillDst $n)).Sha) { $diff += "$n 내용 다름" } }
foreach ($other in Get-ChildItem -LiteralPath (Join-Path $root '.agents\skills') -Force -Directory) {
    if ($other.Name -ceq $skill) { continue }
    if ($other.Attributes -band [IO.FileAttributes]::ReparsePoint) { $diff += "다른 폴더 $($other.Name)가 링크라 name을 확인하지 못함"; continue }
    $md = Join-Path $other.FullName 'SKILL.md'
    if (-not (Test-Path -LiteralPath $md)) { continue }
    $n2 = Get-SkillName $md
    if (-not $n2) { $diff += "다른 폴더 $($other.Name)의 name을 확정할 수 없음" } elseif ($n2 -ieq $skill) { $diff += "다른 폴더 $($other.Name)의 front matter name도 $skill" }
}
if ($diff.Count -gt 0) { 'CONFLICT 후보'; $diff } else { "REUSE: SKILL.md와 name 확인, 파일 $($a.Count)개의 경로와 내용 동일" }
```

- 양쪽에 `SKILL.md`가 있고 front matter의 `name`이 하나로 확정되며 폴더 이름과 같아야 한다. 파일 목록과 내용이 같아도 이 조건이 빠지면 REUSE가 아니다.
- 다른 폴더의 `name`은 따옴표를 벗긴 값으로 비교한다. 확정할 수 없는 다른 폴더가 있으면 CONFLICT로 보고 사용자가 확인한다.

### [E3] 기존 파일 백업(MERGE 전)

```powershell
# [E3] 바꿀 기존 파일들을 before\<대상 상대 경로>.adkcopy에 바이트 그대로 만든다. 하나라도 실패하면 즉시 멈춘다
$ErrorActionPreference = 'Stop'
$mergeRels = @('<바꿀 기존 파일의 대상 상대 경로 목록>')
$seen = @{}
foreach ($rel in $mergeRels) {
    $key = ($rel -replace '/', '\').ToLowerInvariant()
    Assert-Step (-not $seen.ContainsKey($key)) "사본 위치 중복 없음: $rel"
    $seen[$key] = $true
    Assert-Step ($rels -contains $rel) "[N4]에서 확인한 승인 경로: $rel"
}
foreach ($rel in $mergeRels) {
    $r = Test-SafePath $root $rel
    Assert-Step ($r -eq 'OK') "대상 경로 안전: $rel ($r)"
    $copy = Get-BackupPath $root $bk 'before' $rel
    $src = Read-AdkFile (Join-Path $root $rel)
    New-AdkDirectory $bk (Split-Path -Parent $copy.Ref)
    $made = New-AdkFile $copy.Path $src.Bytes
    "before | $rel | SHA-256 $($made.Sha) | 사본 $($copy.Ref)"
}
Assert-LocalHidden $root
```

출력한 `before` 줄의 SHA-256과 사본 참조를 JOURNAL에 적고 나서 [E6]으로 적용한다. 사본은 원본에서 한 번 읽은 바이트로 만들고, 만든 뒤 다시 읽어 같은지 확인한다. 사본이 하나라도 만들어지지 않으면 블록이 그 자리에서 멈추고 다음 파일의 사본을 만들지 않는다. 사본은 대상 상대 경로를 그대로 유지하므로 `docs/INDEX.md`와 `docs__INDEX.md`처럼 이름이 비슷한 두 파일도 서로 다른 사본을 가진다. 이미 있는 사본 위치에는 쓰지 않는다.

### [E4] 적용 직전 재확인

```powershell
# [E4] 미리보기 때 기록한 식별과 현재 상태 비교
$ErrorActionPreference = 'Stop'
$rel = '<대상 상대 경로>'
$expected = '<미리보기 때 기록한 SHA-256, 새 파일이면 ABSENT>'
Assert-Step ($expected -match '^([0-9A-Fa-f]{64}|ABSENT)$') "기록한 식별 형식: $rel"
$r = Test-SafePath $root $rel
Assert-Step ($r -eq 'OK') "대상 경로 안전: $rel ($r)"
Assert-Step ((Get-AdkIdentity (Join-Path $root $rel)) -eq $expected.ToUpperInvariant()) "승인 뒤 변경 없음: $rel"
Assert-Step (((Invoke-AdkGit @('-C', $root, 'ls-files', '-s')) -join "`n") -eq $indexBefore) 'Git index 변경 없음'
```

[E4]는 사람이 판단하기 위한 중간 확인이다. 실제 쓰기를 지키는 확인은 [N6]·[E6]의 파일 처리 함수가 쓰기 직전에 같은 파일 핸들에서 다시 한다.

### [E5] 로컬 제외 규칙 확인

```powershell
# [E5] 로컬 기록 위치가 제외되는지, 공유 기록은 제외되지 않는지
$ErrorActionPreference = 'Stop'
Invoke-AdkGit @('-C', $root, 'check-ignore', '-v', '--', '.ai-dev-kit/local/x') @(0, 1)
"local 제외 rc=$LASTEXITCODE (0이면 제외됨)"
$null = Invoke-AdkGit @('-C', $root, 'check-ignore', '-q', '--', '.ai-dev-kit/INSTALLATION.md') @(0, 1)
Assert-Step ($LASTEXITCODE -eq 1) 'INSTALLATION.md는 제외되지 않음'
"추적 중인 로컬 기록: $((Invoke-AdkGit @('-C', $root, 'ls-files', '--', '.ai-dev-kit/local')) -join ', ')"
if (Test-Path -LiteralPath (Join-Path $root '.ai-dev-kit\local')) { Assert-LocalRule $root; 'OK: 로컬 기록 보호 규칙 유지. 하네스 적용에 루트 .gitignore 변경은 필요 없음' }
```

- 기본 백업 위치는 사용자가 [N5] 전에 직접 만든 `.ai-dev-kit/local/.gitignore`(`*` 한 줄)로 제외된다. 하네스 적용에 루트 `.gitignore` 변경은 필요 없다.
- 이 버전의 가이드 명령은 어떤 `.gitignore`도 만들거나 바꾸지 않는다([N4]·[N6]·[E6]과 파일 처리 함수가 멈춘다). 팀이 루트 규칙을 더하거나 바꾸려면 제안 내용을 준비 공간 파일로 만들고 `git diff --no-index -- <현재 .gitignore> <제안 파일>`로 차이를 보여 준 뒤 사용자가 직접 고친다.
- 사용자가 직접 고치기 전에 `Assert-LocalRule $root`가 통과해야 한다. 통과하지 않거나 로컬 규칙을 유지할 수 없으면 그 변경을 하지 않고, 승인된 프로젝트 밖 백업 위치(`$backupBase`)를 쓰거나 BLOCKED로 둔다. 고친 뒤 이 블록을 다시 실행한다. 기존 백업·저널은 지우지 않는다.
- 이 확인은 명령을 실행하는 시점의 상태다. 다른 프로그램이 따로 제외 규칙을 바꾸는 것까지 막지는 않는다.

### [E6] 기존 파일 하나 바꾸기(MERGE)

```powershell
# [E6] 검증된 before 사본이 있는 기존 파일 하나를 승인한 적용 후보의 바이트로 바꾼다
$ErrorActionPreference = 'Stop'
$rel        = '<대상 상대 경로>'
$expected   = '<미리보기 때 기록한 현재 SHA-256([C2]), [E3] before 사본과 같은 값>'
$expectedId = '<미리보기 때 기록한 현재 파일 식별([C2])>'
$approved   = '<승인한 적용 후보 SHA-256([C2])>'
Assert-Step ($expected -match '^[0-9A-Fa-f]{64}$' -and $approved -match '^[0-9A-Fa-f]{64}$' -and $expectedId -match '^[0-9A-F]{8}-[0-9A-F]{16}$') "기록한 식별 형식: $rel"
Assert-Step ($rels -contains $rel) "[N4]에서 확인한 승인 경로: $rel"
Assert-Step ((Split-Path -Leaf $rel) -ine '.gitignore') "제외 규칙 파일은 자동 적용 대상 아님(수동): $rel"
$r = Test-SafePath $root $rel
Assert-Step ($r -eq 'OK') "대상 경로 안전: $rel ($r)"
$r = Test-SafePath $bk "before\$rel.adkcopy"
Assert-Step ($r -eq 'OK') "before 사본 경로 안전: $rel ($r)"
Assert-Step ((Read-AdkFile (Join-Path $bk "before\$rel.adkcopy")).Sha -eq $expected.ToUpperInvariant()) "before 사본 = 미리보기 때 현재: $rel"
$r = Test-SafePath $stage "candidates\$rel"
Assert-Step ($r -eq 'OK') "후보 경로 안전: $rel ($r)"
$cand = Read-AdkFile (Join-Path $stage "candidates\$rel")
Assert-Step ($cand.Sha -eq $approved.ToUpperInvariant()) "적용 후보 = 승인본: $rel"
$appliedCopy = Get-BackupPath $root $bk 'applied' $rel
$done = Set-AdkFile (Join-Path $root $rel) $expected $cand.Bytes $expectedId
"MERGED | $rel | SHA-256 $($done.Sha) | 파일 식별 $($done.Id)"
New-AdkDirectory $bk (Split-Path -Parent $appliedCopy.Ref)
$null = New-AdkFile $appliedCopy.Path $cand.Bytes
"applied 사본: $($appliedCopy.Ref)"
Assert-LocalHidden $root
```

- 대상 파일을 직접 편집하지 않는다. 승인된 적용 후보([C1]·[C2])에서 한 번 읽은 바이트만 쓴다.
- `Set-AdkFile`은 대상 파일을 배타적으로 연 뒤 그 핸들에서 현재 내용이 `$expected`와 같고 파일 식별이 미리보기 때와 같은지 확인하고, 같은 핸들로 쓴다. 미리보기 뒤 같은 내용의 다른 파일로 바뀌었으면 쓰지 않고 멈춘다. 그 사이 다른 프로그램은 이 파일을 쓰지 못하고 오류를 받는다. 열기 전에 들어온 변경은 내용 비교에서 멈추고 대상은 바뀌지 않는다. 편집기·동기화 도구가 파일을 열고 있으면 열기 자체가 실패하고 멈춘다.
- `$expectedId`는 필수다. 비었거나 형식이 틀리면 블록과 함수가 모두 파일을 열기 전에 멈춘다.
- 제외 규칙 파일(`.gitignore`)은 이 블록으로 바꾸지 않는다. 블록과 파일 처리 함수가 모두 멈춘다. 필요한 변경은 [E5]에 따라 사용자가 직접 한다.
- 쓰는 도중 실패하면(디스크 부족 등) 파일이 일부만 바뀌었을 수 있다. 함수가 그렇게 알리며 멈춘다. 이때 현재 파일은 변경 전·적용 후 어느 쪽과도 맞지 않으므로 [R2]는 복원 후보로 보지 않는다. before 사본은 그대로 남으므로 [R2]가 보여 주는 차이를 보고 사용자가 직접 복구한다.
- 하드 링크가 있는 파일, 링크를 거친 파일은 바꾸지 않고 멈춘다. 하드 링크 파일을 직접 고치면 연결된 다른 이름의 파일도 함께 바뀌므로, 사용자가 직접 처리할 때도 원본 덮어쓰기를 피하고 연결 관계를 먼저 확인한다.

## 4. 재적용과 수동 업데이트

이전 INSTALLATION이 있으면 각 관리 파일에 대해 세 가지를 비교한다.

| 기호 | 뜻 |
|---|---|
| A | 이전 적용 직후 상태(INSTALLATION의 적용 후 식별, JOURNAL의 applied 사본) |
| C | 현재 대상 파일 |
| N | 새 원본 commit으로 준비하고 승인한 적용 후보([C1]·[C2]). 자리표시자 치환과 최소 병합을 포함하며, 원본 blob 자체가 아니다 |

| 비교 결과 | 처리 |
|---|---|
| C = A, N = A | 변경 없음. 파일과 INSTALLATION을 고치지 않음(같은 버전·같은 맞춤 값의 재적용) |
| C = A, N ≠ A | 사용자 수정 없음. 새 내용으로 바꾸는 것을 미리보기 후 승인받아 적용 |
| C ≠ A, N = A | 사용자가 적용 후 수정함. 현재 파일 유지(사용자 변경 보존) |
| C ≠ A, N ≠ A | 3자 비교로 겹치는 변경과 정책 충돌을 확인한다. 승인된 수동 병합 전에는 CONFLICT로 두고 적용하지 않음 |
| C = N | 이미 원하는 내용인지 확인하고 기록과 소유권만 맞는지 검토 |
| A 불명 또는 기록 누락 | 안전한 비교 기준을 복원하기 전에는 자동 변경 금지. 현재 파일 보존 |

이 표는 15단계 §9의 비교 기준을 그대로 옮긴 것이다. 맞춤 값이 들어간 `AGENTS.md`나 병합한 파일은 원본 blob과 해시가 다른 것이 정상이므로, 원본 blob을 N으로 쓰면 같은 버전도 갱신 대상으로 잘못 분류된다. 같은 버전을 다시 적용할 때는 이전과 같은 맞춤 값으로 후보를 만들고 그 식별을 A와 비교한다. 원본에서 Skill이나 파일이 사라졌다고 대상의 사용자 파일을 자동으로 지우지 않는다.

- 원본 commit은 사용자가 검토해 고른 전체 SHA로만 바꾼다. 최신 main을 자동으로 따라가지 않는다.
- 업데이트도 새 operation ID와 JOURNAL, 변경 전 백업([E3])을 만든다. A는 이전 JOURNAL의 applied 사본 참조(`applied\<대상 상대 경로>.adkcopy`, 이전 가이드로 만든 경우 접미사 없음)로 찾는다.
- 이전에 CREATED, MERGED로 기록된 파일을 이번에 바꾸지 않으면 기존 소유권과 적용 commit을 그대로 둔다. 이번 SKIP·CONFLICT는 이전 관리 기록을 지우지 않는다.
- 자동·선택 업데이트 기능(FR-07-05)과 별도 진단 기능(FR-07-07)은 MVP 범위가 아니다. 이 비교는 사람이 하는 수동 절차다.

## 5. 기록과 보고

- INSTALLATION과 JOURNAL은 [신규 가이드](apply-new-project.md) 6절과 같다. 재사용한 기존 파일은 처음 관리할 때 REUSED로 적고 원래 소유권을 사용자에게 둔다.
- 보고에는 충돌한 파일과 선택지, 사용자가 정한 처리, 차단된 파일과 이유, 보존한 사용자 변경을 적는다.
- 새 세션 확인은 [신규 가이드](apply-new-project.md) 7절과 같다. 하위 지침이 있으면 그 경로에서 시작한 세션도 따로 확인한다.
