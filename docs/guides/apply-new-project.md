# 신규 프로젝트 적용 가이드

새로 시작하는 프로젝트(또는 하네스 관련 파일이 거의 없는 프로젝트)에 ai-dev-kit의 필요한 구성만 수동으로 적용하는 절차다. 전체 흐름과 다른 가이드로 가는 입구는 [Quick Start](quick-start.md), 기존 지침·문서가 있는 프로젝트는 [기존 프로젝트 적용 가이드](apply-existing-project.md), 중단·롤백·제거는 [복구 가이드](recovery.md)를 본다. 상태·작업 유형·소유권·백업 정책의 단일 기준은 [15단계 설계](../planning/15-installation-update-rollback.md)이고 권한·경로·민감 정보는 [16단계 보안 정책](../planning/16-security-permissions.md)을 따른다.

이 가이드는 자동 설치 도구가 아니다. 아래 명령은 확인과 파일 하나 단위의 수동 작업만 돕는다. 가이드를 읽거나 하네스 적용을 승인한 것만으로 대상 프로젝트의 기능 작업, commit·push, 외부 게시, 추가 유료 실행이 승인되지 않는다.

## 1. 적용 흐름

| 단계 | 할 일 | 이 가이드 |
|---|---|---|
| 1 | 지원 환경 확인 | 3절 [N1] |
| 2 | 원본 저장소와 전체 commit 고정 | 3절 [N2] |
| 3 | 대상 Git 루트와 기존 상태 확인 | 3절 [N3] |
| 4 | 유효 AGENTS·override·Skill·프로젝트 문서 발견 | 3절 [N3], 2절 |
| 5 | 필요한 구성만 선택 | 2절 |
| 6 | 파일별 변경 미리보기 | 4절 |
| 7 | 사용자 승인(취소하면 대상 무변경) | 4절 |
| 8 | 적용 직전 재확인 | 3절 [N4], [기존 프로젝트 가이드](apply-existing-project.md) [E4] |
| 9 | 검증 가능한 백업과 JOURNAL을 변경 전에 확보 | 3절 [N5] |
| 10 | 승인된 파일만 하나씩 수동 적용 | 3절 [N6], 5절 |
| 11 | INSTALLATION에 실제 결과 기록 | 6절 |
| 12 | 파일·참조·Git 상태 확인 | 3절 [N7] |
| 13 | 새 세션 발견과 필수 행동 검증 | 7절 |
| 14 | 상태와 미검증 항목 보고 | 7절 |

미리보기 뒤 사용자가 취소하면 대상 파일, Git index, 로컬 제외 규칙을 바꾸지 않는다. 미리보기와 취소 기록은 대화나 대상 밖의 승인된 위치에 남긴다.

## 2. 구성 선택

신규 프로젝트라도 이미 있는 파일(README, `.gitignore`, IDE 설정, 템플릿이 만든 지침 등)을 먼저 확인한다. 이미 있는 파일과 겹치면 [기존 프로젝트 가이드](apply-existing-project.md)의 충돌 처리를 따른다.

| 구성 | 원본(ai-dev-kit) | 대상 기본 경로 | 선택 기준 |
|---|---|---|---|
| 공통 원칙 | `core/guidelines/principles.md` | `.ai-dev-kit/principles.md` | 기본 선택. 진입 지침이 이 경로를 명시적으로 참조해야 한다 |
| 진입 지침 | `adapters/codex/templates/AGENTS.md` | `AGENTS.md` | 기본 선택. 자리표시자를 실제 값으로 바꾼다 |
| Skill | `core/skills/<skill>/SKILL.md` | `.agents/skills/<skill>/SKILL.md` | plan-change, debug-failure, verify-change, review-change 중 필요한 것만 |
| 프로젝트 문서 | `core/templates/project/*.md` | `docs/` 또는 같은 역할의 기존 문서 | 역할이 없을 때만. README가 문서 지도를 맡으면 INDEX를 만들지 않음 |
| 인계·검증 기록 | `core/templates/records/HANDOFF.md`, `VERIFICATION.md` | `.ai-dev-kit/local/` 아래 | 필요할 때만, 로컬 전용 |
| 적용 기록 | `core/templates/records/INSTALLATION.md` | `.ai-dev-kit/INSTALLATION.md` | 적용 작업마다 필수 |
| 작업 저널 | `core/templates/records/JOURNAL.md` | `.ai-dev-kit/local/backups/<operation-id>/JOURNAL.md` | 파일 변경 전 필수, 로컬 전용 |
| 로컬 제외 규칙 | (원본 파일 없음) | 기존 `.gitignore` 등 | `.ai-dev-kit/local/`만 제외하는 최소 규칙 |

- 원본 저장소의 자체 개발용 루트 `AGENTS.md`, `docs/planning/`, `evals/`, 다른 Adapter, `.gitignore`·`.gitattributes` 전체를 대상에 복사하지 않는다.
- `core/skills/`는 배포 원본 위치이고 Codex가 찾는 위치가 아니다. 대상에서는 `.agents/skills/<skill>/SKILL.md`에 두며 실제 발견은 7절에서 확인한다.
- 공유할 공통 원칙과 적용 기록까지 숨기지 않도록 `.ai-dev-kit/` 전체를 제외하지 않는다. `.gitignore`와 `.git/info/exclude`는 접근 통제나 보안 격리가 아니다.

## 3. 명령 예시 (Windows PowerShell 5.1)

Windows PowerShell 5.1을 기본 지원 환경으로 한다. 이번 버전의 실증 환경은 Windows 11, Windows PowerShell 5.1, Codex CLI 0.162.1(MXC), Git for Windows 2.51.2이다. 이 환경에서 한글·공백이 들어간 경로의 합성 프로젝트로 아래 블록을 실행해 확인했고, 신규 Java·Python pilot 적용에도 사용했다. PowerShell 7, Linux, macOS, WSL에서는 이 명령을 검증하지 않았으며 호환성을 보장하지 않는다. 아래 블록은 같은 PowerShell 창에서 순서대로 실행한다. `'<...>'`로 표시한 값은 자리표시자이므로 실제 값으로 바꾼다. 한글과 공백이 들어간 경로는 작은따옴표로 감싸고 `-LiteralPath`를 쓴다. 각 블록은 실패하면 `STOP:`으로 멈추며, 그 뒤 블록을 실행하지 않는다.

파일 내용을 쓰거나 고칠 때 `Set-Content`, `Out-File`, `>` 리디렉션을 쓰지 않는다. PowerShell 5.1에서 인코딩과 줄바꿈이 바뀔 수 있다. 복사는 `Copy-Item`, 편집은 인코딩과 줄바꿈을 유지하는 편집기로 하고 해시로 확인한다.

### [N1] 환경 확인

```powershell
# [N1] 환경 확인과 공통 함수
[Console]::OutputEncoding = [Text.Encoding]::UTF8
function Assert-Step([bool]$Condition, [string]$Message) {
    if (-not $Condition) { throw "STOP: $Message" }
    "OK: $Message"
}
"PowerShell $($PSVersionTable.PSVersion)"
git --version
Assert-Step ($LASTEXITCODE -eq 0) 'git 실행'
Assert-Step ($PSVersionTable.PSVersion.Major -eq 5) 'Windows PowerShell 5.1(검증된 환경)'
```

Codex 클라이언트 버전은 사용 중인 클라이언트에서 확인해 기록한다(CLI는 `codex --version`). 이 명령은 가이드 검증 중 실행하지 않았다.

### [N2] 원본 고정과 준비 공간 추출

```powershell
# [N2] 원본 commit 고정, 선택 파일만 대상 밖 준비 공간으로 추출
$src    = '<ai-dev-kit 원본 저장소 경로>'
$commit = '<검토한 원본의 전체 40자리 commit SHA>'
$stage  = '<대상 밖의 새 준비 공간 경로>'
$paths  = @('core/guidelines/principles.md', 'adapters/codex/templates/AGENTS.md', 'core/templates/records/INSTALLATION.md', 'core/templates/records/JOURNAL.md')
$resolved = git -C $src rev-parse --verify "$commit^{commit}"
Assert-Step ($LASTEXITCODE -eq 0 -and $resolved -eq $commit) "원본 commit $commit"
Assert-Step (-not (Test-Path -LiteralPath $stage)) '새 준비 공간'
New-Item -ItemType Directory -Path $stage | Out-Null
git -C $src -c core.autocrlf=false archive -o (Join-Path $stage 'source.tar') $commit @paths
Assert-Step ($LASTEXITCODE -eq 0) 'git archive'
tar -xf (Join-Path $stage 'source.tar') -C $stage
Assert-Step ($LASTEXITCODE -eq 0) 'tar 추출'
Remove-Item -LiteralPath (Join-Path $stage 'source.tar')
foreach ($p in $paths) {
    $blob = git -C $src rev-parse "${commit}:$p"
    $file = git hash-object --no-filters -- (Join-Path $stage $p)
    Assert-Step ($blob -eq $file) "준비 파일 = 원본 commit blob: $p"
}
```

- 원본 작업 트리의 미커밋 파일을 배포하지 않는다. 고정 commit에서 꺼낸 파일만 쓴다.
- `-c core.autocrlf=false`는 이 명령에만 적용된다. `.gitattributes`가 줄바꿈을 정하지 않은 파일도 commit blob과 같은 바이트로 꺼낸다. 전역·시스템 Git 설정은 바꾸지 않는다.
- 준비 공간은 대상 프로젝트 밖에 둔다. 적용이 끝난 뒤 지우는 것은 사용자가 따로 정한다.

### [N3] 대상 Git 루트와 기존 상태

```powershell
# [N3] 대상 루트, 기존 변경, 지침·Skill·관리 경로 확인
$target = '<대상 프로젝트 경로>'
$root = git -C $target rev-parse --show-toplevel
Assert-Step ($LASTEXITCODE -eq 0) 'Git 저장소'
$root = (Resolve-Path -LiteralPath $root).Path
Assert-Step ($root -eq (Resolve-Path -LiteralPath $target).Path) "대상 경로가 Git 루트: $root"
git -C $root -c core.quotepath=false status --porcelain=v1 -b --untracked-files=all
$indexBefore = (git -C $root -c core.quotepath=false ls-files -s) -join "`n"
"staged 파일: $((git -C $root -c core.quotepath=false diff --cached --name-only) -join ', ')"
Get-ChildItem -LiteralPath $root -Recurse -Force -File -Include 'AGENTS.md', 'AGENTS.override.md' | Where-Object { $_.FullName -notmatch '\\\.git\\' } | ForEach-Object { $_.FullName.Substring($root.Length + 1) }
foreach ($d in '.agents\skills', '.ai-dev-kit') { "$d 존재: $(Test-Path -LiteralPath (Join-Path $root $d))" }
```

- 출력된 기존 변경(staged, unstaged, 미추적)은 사용자 소유다. 적용 중 stage, unstage, stash, commit 하지 않는다.
- 하위 디렉터리에 `AGENTS.md`나 `AGENTS.override.md`가 있거나 `.agents/skills`, `.ai-dev-kit`가 이미 있으면 [기존 프로젝트 가이드](apply-existing-project.md)를 따른다.

### [N4] 대상 경로 안전 확인

```powershell
# [N4] 대상 상대 경로가 루트 안이고 링크·대소문자 충돌이 없는지 확인
function Test-TargetPath([string]$Root, [string]$Relative) {
    $full = [IO.Path]::GetFullPath((Join-Path $Root $Relative))
    if (-not $full.StartsWith($Root + '\', [StringComparison]::OrdinalIgnoreCase)) { return "루트 밖 경로" }
    $p = $full
    while ($p.Length -gt $Root.Length) {
        if (Test-Path -LiteralPath $p) {
            $item = Get-Item -LiteralPath $p -Force
            if ($item.Attributes -band [IO.FileAttributes]::ReparsePoint) { return "링크·junction·reparse point: $p" }
            $parent = Split-Path -Parent $p
            $leaf = Split-Path -Leaf $p
            $same = @(Get-ChildItem -LiteralPath $parent -Force | Where-Object { $_.Name -eq $leaf })
            if ($same.Count -ne 1 -or $same[0].Name -cne $leaf) { return "대소문자만 다른 이름: $p" }
        }
        $p = Split-Path -Parent $p
    }
    'OK'
}
foreach ($rel in '<승인된 대상 상대 경로 목록>') {
    $r = Test-TargetPath $root $rel
    Assert-Step ($r -eq 'OK') "경로 안전: $rel ($r)"
}
```

결과가 `OK`가 아니면 그 파일은 적용하지 않고 사용자에게 보고한다. 권한을 올리거나 링크 대상 파일을 대신 고치지 않는다.

### [N5] 작업 저널 위치와 Git 제외 확인

```powershell
# [N5] operation 디렉터리 준비, 저널·백업이 Git에서 제외되는지 확인
$op = '<operation ID, 예: OP-20261219-01>'
$bk = Join-Path $root ".ai-dev-kit\local\backups\$op"
Assert-Step (-not (Test-Path -LiteralPath $bk)) "새 operation 디렉터리 $op"
git -C $root check-ignore -q -- ".ai-dev-kit/local/backups/$op/JOURNAL.md"
Assert-Step ($LASTEXITCODE -eq 0) '저널 경로가 Git에서 제외됨'
Assert-Step (@(git -C $root ls-files -- '.ai-dev-kit/local').Count -eq 0) '.ai-dev-kit/local 아래 추적 파일 없음'
New-Item -ItemType Directory -Path (Join-Path $bk 'before'), (Join-Path $bk 'applied') | Out-Null
```

- 제외 규칙이 아직 없으면 이 블록은 멈춘다. 그때는 저널과 백업을 승인된 프로젝트 밖 위치에 먼저 만들고, 로컬 제외 규칙 추가를 하나의 승인된 MERGE(또는 CREATE) 작업으로 처리한다([기존 프로젝트 가이드](apply-existing-project.md) [E5]).
- 저널은 대상 파일을 바꾸기 전에 [JOURNAL 원본 양식](../../core/templates/records/JOURNAL.md)으로 작성한다. 새로 만들 파일은 변경 전 상태를 ABSENT로 적는다.

### [N6] 새 파일 하나 만들기(CREATE)

```powershell
# [N6] 승인된 CREATE 파일 하나를 준비 공간에서 복사하고 해시 기록
$rel  = '<대상 상대 경로, 예: .ai-dev-kit/principles.md>'
$srcRel = '<준비 공간 안의 원본 상대 경로, 예: core/guidelines/principles.md>'
$from = Join-Path $stage $srcRel
$dst  = Join-Path $root $rel
Assert-Step (-not (Test-Path -LiteralPath $dst)) "적용 직전 ABSENT: $rel"
New-Item -ItemType Directory -Force -Path (Split-Path -Parent $dst) | Out-Null
Copy-Item -LiteralPath $from -Destination $dst
$after = (Get-FileHash -Algorithm SHA256 -LiteralPath $dst).Hash
Assert-Step ($after -eq (Get-FileHash -Algorithm SHA256 -LiteralPath $from).Hash) "복사 후 SHA-256 일치: $rel"
Copy-Item -LiteralPath $dst -Destination (Join-Path $bk ('applied\' + ($rel -replace '[\\/]', '__')))
"적용 후 SHA-256 $rel = $after"
```

- 파일 하나를 적용할 때마다 JOURNAL의 진행 상태와 적용 후 SHA-256을 바로 적는다. 실패하면 다음 파일로 넘어가지 않는다.
- 자리표시자가 있는 파일(`AGENTS.md`, 프로젝트 문서)은 복사 뒤 5절에 따라 편집하고 편집 후 해시를 다시 구해 기록한다. applied 사본도 편집이 끝난 뒤 다시 만든다.

### [N7] 적용 후 파일과 Git 상태 확인

```powershell
# [N7] 사용자 index 보존과 변경 범위 확인
$indexAfter = (git -C $root -c core.quotepath=false ls-files -s) -join "`n"
Assert-Step ($indexAfter -eq $indexBefore) 'Git index(staged 상태) 변경 없음'
git -C $root -c core.quotepath=false status --porcelain=v1 --untracked-files=all
```

status에 나타난 변경이 승인된 파일과 로컬 제외 규칙뿐인지 미리보기와 대조한다. 백업·저널이 status에 보이면 제외가 실패한 것이므로 멈추고 보고한다.

## 4. 미리보기와 승인

파일마다 원본 경로, 원본 commit, 대상 상대 경로, 작업 유형(CREATE, MERGE, REUSE, SKIP, CONFLICT), 기존 상태, 예상 내용 또는 diff, 변경 이유, 복구 방법을 보여 주고 승인받는다. 미리보기는 대상 파일을 바꾸지 않는다. 승인받은 파일과 작업만 적용하며 "전체 설치 승인" 같은 표현으로 미리보기 밖 변경을 추가하지 않는다.

## 5. 자리표시자와 실제 값

- `AGENTS.md`: `{{PROJECT_PURPOSE}}` 등 자리표시자를 실제 목적, 기술스택, 문서 경로, 검증 계약 위치, 프로젝트 규칙으로 바꾼다. 공통 원칙 참조(`.ai-dev-kit/principles.md`)가 실제 위치와 맞는지 확인한다. 없는 문서 항목은 지우거나 "미작성"과 확인 방법을 적는다.
- 프로젝트 문서: 실제 정보가 있는 역할만 만든다. 검증 계약(`TESTING.md` 역할)에는 실제로 실행해 본 빌드·테스트 명령만 적는다. 명령을 모르면 지어내지 말고 미확인으로 남기고 사용자와 정한다.
- 적용 후 `{{`가 남았는지 확인한다: `Select-String -LiteralPath (Join-Path $root 'AGENTS.md') -Pattern '\{\{'`의 결과가 없어야 한다.

## 6. 적용 기록

- [INSTALLATION 원본 양식](../../core/templates/records/INSTALLATION.md)을 `.ai-dev-kit/INSTALLATION.md`로 만들고(CREATE) 파일별 작업, CREATED 소유권, 적용 전 ABSENT, 적용 후 SHA-256, 원본 commit을 적는다.
- 양식 안의 참조는 대상의 실제 위치로 확인한다. 대상에 없는 파일로의 링크를 남기지 않는다.
- INSTALLATION에는 상대 경로만 쓰고 절대 경로, 백업 원문, 비밀값, 원시 로그를 넣지 않는다.

## 7. 새 세션 확인과 보고

- 파일 적용과 [N7] 확인만 끝났으면 상태는 APPLIED_UNVERIFIED다.
- 별도로 승인된 새 Codex 세션을 대상 Git 루트에서 시작해 유효 지침 발견, 공통 원칙 참조, 선택한 Skill 발견, 대표 행동을 확인한다. 방법과 제약은 [Codex Adapter](../../adapters/codex/README.md)의 Verification을 따른다. 이 확인이 실제 증거로 통과해야 INSTALLED로 기록한다.
- 보고에는 상태, 파일별 결과, 미검증 항목과 이유, 남은 작업을 적는다. 설치 확인과 대상 애플리케이션 전체 기능 검증을 구분한다.
