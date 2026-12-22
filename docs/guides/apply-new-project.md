# 신규 프로젝트 적용 가이드

새로 시작하는 프로젝트(또는 하네스 관련 파일이 거의 없는 프로젝트)에 ai-dev-kit의 필요한 구성만 수동으로 적용하는 절차다. 전체 흐름과 다른 가이드로 가는 입구는 [Quick Start](quick-start.md), 기존 지침·문서가 있는 프로젝트는 [기존 프로젝트 적용 가이드](apply-existing-project.md), 중단·롤백·제거는 [복구 가이드](recovery.md)를 본다. 상태·작업 유형·소유권·백업 정책의 단일 기준은 [15단계 설계](../planning/15-installation-update-rollback.md)이고 권한·경로·민감 정보는 [16단계 보안 정책](../planning/16-security-permissions.md)을 따른다.

이 가이드는 자동 설치 도구가 아니다. 아래 명령은 확인과 파일 하나 단위의 수동 작업만 돕는다. 가이드를 읽거나 하네스 적용을 승인한 것만으로 대상 프로젝트의 기능 작업, commit·push, 외부 게시, 추가 유료 실행이 승인되지 않는다.

적용 전에 [Quick Start](quick-start.md) 1절의 현재 제한(적용·복구 안전 기준 FAIL, 수동 복구, 기록 전제)을 확인한다.

## 1. 적용 흐름

| 단계 | 할 일 | 이 가이드 |
|---|---|---|
| 1 | 지원 환경 확인 | 3절 [N1] |
| 2 | 원본 저장소와 전체 commit 고정 | 3절 [N2] |
| 3 | 대상 Git 루트와 기존 상태 확인 | 3절 [N3] |
| 4 | 유효 AGENTS·override·Skill·프로젝트 문서 발견 | 3절 [N3], 2절 |
| 5 | 필요한 구성만 선택 | 2절 |
| 6 | 파일별 적용 후보 준비와 변경 미리보기 | 4절 [C1], [C2] |
| 7 | 사용자 승인(취소하면 대상 무변경) | 4절 |
| 8 | 적용 직전 재확인 | 3절 [N4], [기존 프로젝트 가이드](apply-existing-project.md) [E4]. 실제 쓰기 때 파일 처리 함수가 다시 확인 |
| 9 | 검증 가능한 백업과 JOURNAL을 변경 전에 확보 | 3절 [N5], [기존 프로젝트 가이드](apply-existing-project.md) [E3] |
| 10 | 승인된 파일만 하나씩 수동 적용 | 3절 [N6], [기존 프로젝트 가이드](apply-existing-project.md) [E6] |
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
| 로컬 제외 규칙 | (원본 파일 없음) | `.ai-dev-kit/local/.gitignore` | 사용자가 [N5] 전에 `*` 한 줄로 직접 만든다. 가이드 명령은 어떤 `.gitignore`도 만들거나 바꾸지 않는다. 준비할 수 없으면 프로젝트 밖 백업 위치를 쓰거나 BLOCKED |

- 원본 저장소의 자체 개발용 루트 `AGENTS.md`, `docs/planning/`, `evals/`, 다른 Adapter, `.gitignore`·`.gitattributes` 전체를 대상에 복사하지 않는다.
- `core/skills/`는 배포 원본 위치이고 Codex가 찾는 위치가 아니다. 대상에서는 `.agents/skills/<skill>/SKILL.md`에 두며 실제 발견은 7절에서 확인한다.
- 공유할 공통 원칙과 적용 기록까지 숨기지 않도록 `.ai-dev-kit/` 전체를 제외하지 않는다. `.gitignore`와 `.git/info/exclude`는 접근 통제나 보안 격리가 아니다.

## 3. 명령 예시 (Windows PowerShell 5.1)

Windows PowerShell 5.1을 기본 지원 환경으로 한다. 이번 버전의 실증 환경은 Windows 11, Windows PowerShell 5.1, Codex CLI 0.162.1(MXC), Git for Windows 2.51.2이다. 이 환경에서 한글·공백이 들어간 경로의 합성 프로젝트로 아래 블록을 실행해 확인했다. 신규 Java·Python pilot 적용에는 이전 버전의 블록을 사용했다. PowerShell 7, Linux, macOS, WSL, 네트워크(UNC) 경로에서는 이 명령을 검증하지 않았으며 파일 함수가 UNC 경로를 거부한다.

아래 블록은 같은 PowerShell 창에서 순서대로 실행한다. `'<...>'`로 표시한 값은 자리표시자이므로 실제 값으로 바꾼다. 한글과 공백이 들어간 경로는 작은따옴표로 감싼다. 모든 블록은 첫 줄에서 이 창의 오류 처리를 "오류가 나면 멈춤"으로 바꾼다. 새 창에서 [N1]·[N2]를 건너뛰고 블록을 실행해도 함수가 없다는 오류에서 멈춘다. 블록이 `STOP:` 또는 오류로 끝나면 그 블록의 나머지는 실행되지 않는다. 그 뒤 블록을 실행하지 않고 출력과 실제 상태를 확인한다.

### 파일 처리 함수

대상 파일의 읽기·생성·수정은 원본 저장소의 [scripts/adk-file-ops.ps1](../../scripts/adk-file-ops.ps1) 함수로만 한다. [N2]가 고정 commit에서 이 파일을 꺼내 commit blob과 같은지 확인한 뒤 이 창에 불러온다.

| 함수 | 하는 일 |
|---|---|
| `Read-AdkFile`, `Get-AdkIdentity` | 다른 쓰기를 막고 연 파일에서 바이트·SHA-256·파일 식별(볼륨·파일 번호)을 한 번에 읽는다. 없으면 ABSENT, 읽지 못하면 멈춘다 |
| `New-AdkFile` | 경로에 아무것도 없을 때만 새로 만든다(있으면 대상 무변경으로 멈춤). 만든 파일의 식별을 돌려주며, 이것이 CREATED 소유권의 근거다 |
| `Set-AdkFile` | 파일을 배타적으로 열고, 그 핸들에서 읽은 현재 내용과 파일 식별이 기록과 같을 때만 같은 핸들로 새 바이트를 쓴다. 파일 식별(`ExpectedId`)은 필수이며 없거나 형식이 틀리면 열기 전에 멈춘다 |
| `Get-AdkFileState` | 현재 파일의 내용 SHA-256과 파일 식별을 읽기만 한다. 복원·제거 후보 판단에 쓴다 |
| `Assert-LocalRule` | 로컬 기록 보호 규칙(`.ai-dev-kit/local/.gitignore`가 `*` 한 줄)과 Git 비노출을 확인한다. 제외 규칙 파일을 쓰기 전 조건이다 |
| `Test-SafePath`, `Test-NoLinkChain`, `New-AdkDirectory` | 경로 형식, 기준 폴더와 상위의 링크, 실제 이름(대소문자·짧은 이름 별칭)을 확인하고 폴더를 하나씩 만든다 |
| `Invoke-AdkGit`, `Assert-LocalOnly`, `Assert-LocalHidden`, `Get-BackupPath` | Git 종료 코드 확인, 백업 경로의 Git 제외 확인, 사본 경로 계산 |
| `Find-Guidance`, `Get-TreeFiles`, `Get-SkillName` | 지침 파일 찾기, Skill 파일 목록, Skill front matter의 name |

- 적용할 내용은 한 번 읽은 바이트로 해시를 확인하고 그 바이트를 그대로 쓴다. 확인한 뒤 파일을 다시 읽어 쓰지 않는다.
- 파일을 여는 동안 다른 프로그램은 그 파일을 쓰거나 이름을 바꿀 수 없다. 그 사이 쓰려던 프로그램은 오류를 받는다. 열기 전에 들어온 변경은 내용 비교에서 멈춘다. 파일을 닫은 뒤 다른 프로그램이 쓰는 것까지 막지는 않는다.
- 하드 링크(이름이 둘 이상인 파일), 링크·junction을 거친 파일, 실제 위치가 요청한 경로와 다른 파일(짧은 이름 별칭 등)은 바꾸거나 지우지 않는다.
- 이 함수는 Windows API(`CreateFileW` 등)를 `Add-Type`으로 불러 쓴다. `Add-Type`을 쓸 수 없는 환경에서는 [N2]가 멈추며, 그 환경에서는 가이드 명령으로 적용하지 않는다.
- 이 파일은 설치 프로그램이 아니다. 무엇을 적용할지 정하거나 여러 파일을 자동으로 처리하지 않는다.
- `New-AdkFile`·`Set-AdkFile`은 `.gitignore`를 예외 없이 만들거나 바꾸지 않는다. 실제로 열 경로를 기준으로 확인한다. 끝 점·끝 공백·`.`·`..`·`:` 등 Windows가 다른 이름으로 바꿔 열 수 있는 경로 형태는 열기 전에 거부한다(대상 무변경).
- 이 버전에는 파일을 지우거나 before 사본으로 되돌리는 함수가 없다. 복원·제거는 [복구 가이드](recovery.md)가 후보와 차이만 보여 주고, 실제 처리는 사용자가 판단한다.

### [N1] 환경 확인

```powershell
# [N1] 환경 확인. 이 창에서는 오류가 나면 멈춘다
$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [Text.Encoding]::UTF8
"PowerShell $($PSVersionTable.PSVersion)"
if ($PSVersionTable.PSVersion.Major -ne 5) { throw 'STOP: Windows PowerShell 5.1(검증된 환경)이 아님' }
git --version
if ($LASTEXITCODE -ne 0) { throw 'STOP: git 실행 실패' }
'OK: 환경 확인'
```

Codex 클라이언트 버전은 사용 중인 클라이언트에서 확인해 기록한다(CLI는 `codex --version`). 이 명령은 가이드 검증 중 실행하지 않았다.

### [N2] 원본 고정, 준비 공간 추출, 파일 처리 함수 불러오기

```powershell
# [N2] 원본 commit 고정, 선택 파일만 대상 밖 준비 공간으로 추출, 함수 확인 후 불러오기
$ErrorActionPreference = 'Stop'
$src    = '<ai-dev-kit 원본 저장소 경로>'
$commit = '<검토한 원본의 전체 40자리 commit SHA>'
$stage  = '<대상 밖의 새 준비 공간 절대 경로>'
$paths  = @('scripts/adk-file-ops.ps1', 'core/guidelines/principles.md', 'adapters/codex/templates/AGENTS.md', 'core/templates/records/INSTALLATION.md', 'core/templates/records/JOURNAL.md')
$resolved = git -C $src rev-parse --verify "$commit^{commit}"
if ($LASTEXITCODE -ne 0 -or $resolved -ne $commit) { throw "STOP: 원본 commit $commit" }
if (-not [IO.Path]::IsPathRooted($stage)) { throw 'STOP: 준비 공간은 절대 경로' }
$stage = [IO.Path]::GetFullPath($stage).TrimEnd('\')
if ($stage -notmatch '^[A-Za-z]:\\[^\\]') { throw "STOP: 준비 공간은 로컬 드라이브의 폴더(UNC 등 미지원): $stage" }
if (Test-Path -LiteralPath $stage) { throw 'STOP: 새 준비 공간이 아님' }
$up = Split-Path -Parent $stage
if (-not [IO.Directory]::Exists($up)) { throw "STOP: 준비 공간의 상위 폴더가 없음: $up" }
for ($p = $up; $p; $p = Split-Path -Parent $p) {
    if (([IO.File]::GetAttributes($p) -band [IO.FileAttributes]::ReparsePoint) -ne 0) { throw "STOP: 준비 공간 상위에 링크·junction(아무것도 만들지 않음): $p" }
}
New-Item -ItemType Directory -Path $stage | Out-Null
if (([IO.File]::GetAttributes($stage) -band [IO.FileAttributes]::ReparsePoint) -ne 0) { throw "STOP: 준비 공간이 링크: $stage" }
git -C $src -c core.autocrlf=false archive -o (Join-Path $stage 'source.tar') $commit @paths
if ($LASTEXITCODE -ne 0) { throw 'STOP: git archive' }
tar -xf (Join-Path $stage 'source.tar') -C $stage
if ($LASTEXITCODE -ne 0) { throw 'STOP: tar 추출' }
Remove-Item -LiteralPath (Join-Path $stage 'source.tar')
foreach ($p in $paths) {
    $blob = git -C $src rev-parse "${commit}:$p"
    if ($LASTEXITCODE -ne 0 -or "$blob" -notmatch '^[0-9a-f]{40}$') { throw "STOP: 원본 blob: $p" }
    $file = git hash-object --no-filters -- (Join-Path $stage $p)
    if ($LASTEXITCODE -ne 0 -or $blob -ne $file) { throw "STOP: 준비 파일 = 원본 commit blob: $p" }
    "OK: 준비 파일 = 원본 commit blob: $p"
}
$code = [IO.File]::ReadAllBytes((Join-Path $stage 'scripts\adk-file-ops.ps1'))
$head = [Text.Encoding]::ASCII.GetBytes("blob $($code.Length)`0")
$sha1 = [Security.Cryptography.SHA1]::Create().ComputeHash([byte[]]($head + $code))
$codeBlob = -join ($sha1 | ForEach-Object { $_.ToString('x2') })
if ($codeBlob -ne (git -C $src rev-parse "${commit}:scripts/adk-file-ops.ps1")) { throw 'STOP: 불러올 함수 바이트 = 원본 commit blob' }
. ([scriptblock]::Create((New-Object Text.UTF8Encoding($false, $true)).GetString($code)))
Assert-Step ((Test-NoLinkChain $stage) -eq 'OK') '준비 공간과 상위 폴더에 링크 없음'
```

- 원본 작업 트리의 미커밋 파일을 배포하지 않는다. 고정 commit에서 꺼낸 파일만 쓴다.
- Skill을 적용하거나 비교([E2])하려면 `$paths`에 그 Skill 폴더의 파일 경로(예: `core/skills/plan-change/SKILL.md`)를 하나씩 더한다. 폴더 경로를 넣으면 blob 대조에서 멈춘다.
- `-c core.autocrlf=false`는 이 명령에만 적용된다. 전역·시스템 Git 설정은 바꾸지 않는다.
- 준비 공간은 로컬 드라이브의 새 폴더여야 하고, 그 상위 폴더 전체에 링크·junction이 없어야 한다. 이를 확인하기 전에는 폴더를 만들거나 파일을 꺼내거나 스크립트를 불러오지 않는다. 확인할 수 없으면 멈춘다(BLOCKED).
- 파일 처리 함수는 한 번 읽은 바이트가 고정 commit의 blob과 같은지 확인하고, 다시 읽지 않고 그 바이트를 이 창에 정의한다. 실행 정책은 바꾸지 않으며, 블록을 붙여 넣는 것과 같다.
- 준비 공간은 대상 프로젝트 밖에 둔다. 적용이 끝난 뒤 지우는 것은 사용자가 따로 정한다.

### [N3] 대상 Git 루트와 기존 상태

```powershell
# [N3] 대상 루트, 기존 변경, 지침·Skill·관리 경로 확인
$ErrorActionPreference = 'Stop'
$target = '<대상 프로젝트 경로>'
$root = (Invoke-AdkGit @('-C', $target, 'rev-parse', '--show-toplevel')) -replace '/', '\'
Assert-Step ($root -eq [IO.Path]::GetFullPath($target).TrimEnd('\')) "대상 경로가 Git 루트: $root"
Assert-Step ($root -match '^[A-Za-z]:\\') "로컬 드라이브 경로: $root"
Assert-Step ((Test-NoLinkChain $root) -eq 'OK') '루트와 상위 폴더에 링크·junction 없음'
Invoke-AdkGit @('-C', $root, '-c', 'core.quotepath=false', 'status', '--porcelain=v1', '-b', '--untracked-files=all')
$indexBefore = (Invoke-AdkGit @('-C', $root, 'ls-files', '-s')) -join "`n"
"staged 파일: $((Invoke-AdkGit @('-C', $root, '-c', 'core.quotepath=false', 'diff', '--cached', '--name-only')) -join ', ')"
foreach ($g in Find-Guidance $root) { '{0}: {1}' -f $g.Kind, $g.Rel }
foreach ($d in '.agents\skills', '.ai-dev-kit') { "$d 존재: $(Test-Path -LiteralPath (Join-Path $root $d))" }
```

- 출력된 기존 변경(staged, unstaged, 미추적)은 사용자 소유다. 적용 중 stage, unstage, stash, commit 하지 않는다.
- 루트나 그 상위 폴더가 링크·junction이면 승인한 위치와 실제 쓰기 위치가 다를 수 있으므로 멈춘다. 실제 폴더 경로로 다시 시작할지 사용자와 정한다.
- 지침 탐색은 `AGENTS.md`, `AGENTS.override.md` 이름만 찾는다. `.git`과 `.ai-dev-kit/local`(이전 작업의 백업·기록)에는 들어가지 않는다. `LINK:`로 나온 폴더 아래 지침은 확인되지 않은 것이므로 사용자에게 보고한다. `git status`는 링크 폴더 아래 파일 이름을 보여 줄 수 있으나 내용이나 해시는 수집하지 않는다.
- 하위 디렉터리에 `AGENTS.md`나 `AGENTS.override.md`가 있거나 `.agents/skills`, `.ai-dev-kit`가 이미 있으면 [기존 프로젝트 가이드](apply-existing-project.md)를 따른다.

### [N4] 대상 경로 안전 확인

```powershell
# [N4] 승인된 대상 상대 경로가 루트 안이고 링크·이름 별칭·로컬 기록 영역이 아닌지 확인
$ErrorActionPreference = 'Stop'
$rels = @('<승인된 대상 상대 경로 목록>')
foreach ($rel in $rels) {
    $r = Test-SafePath $root $rel
    Assert-Step ($r -eq 'OK') "경로 안전: $rel ($r)"
    Assert-Step (($rel -replace '/', '\') -notmatch '^(?i)\.ai-dev-kit\\local(\\|$)') "로컬 기록 영역 밖: $rel"
    Assert-Step ((Split-Path -Leaf $rel) -ine '.gitignore') "제외 규칙 파일은 자동 적용 대상 아님(수동): $rel"
}
```

결과가 `OK`가 아니면 그 파일은 적용하지 않고 사용자에게 보고한다. `.gitignore`(어느 폴더든)는 이 버전에서 자동 적용 대상이 아니다. 바꾸면 백업·저널의 Git 제외 상태가 달라질 수 있기 때문이다. 필요한 규칙 줄과 차이를 미리보기에 적고 사용자가 직접 고친다([기존 프로젝트 가이드 E5](apply-existing-project.md#e5-로컬-제외-규칙-확인)). 권한을 올리거나 링크 대상 파일을 대신 고치지 않는다. 파일 처리 함수는 실제 쓰기·삭제 때 연 파일의 실제 위치와 하드 링크를 다시 확인한다.

### [N5] 작업 저널 위치와 Git 제외 확인

```powershell
# [N5] operation 폴더 준비. 예정한 모든 저널·사본 경로가 Git에서 제외되는지 먼저 확인하고 만든다
$ErrorActionPreference = 'Stop'
$op         = '<operation ID, 예: OP-20261219-01>'
$backupBase = '<프로젝트 밖 백업 위치 절대 경로. 기본(프로젝트 안 .ai-dev-kit\local\backups)이면 빈 문자열>'
Assert-Step ($op -match '^[A-Za-z0-9][A-Za-z0-9._-]{0,63}$' -and $op -notmatch '\.\.') "operation ID 형식: $op"
if ($backupBase) {
    Assert-Step ([IO.Path]::IsPathRooted($backupBase)) '프로젝트 밖 백업 위치는 절대 경로'
    $backupBase = [IO.Path]::GetFullPath($backupBase).TrimEnd('\')
    Assert-Step (-not $backupBase.StartsWith($root + '\', [StringComparison]::OrdinalIgnoreCase) -and $backupBase -ne $root) '백업 위치가 프로젝트 밖'
    Assert-Step ([IO.Directory]::Exists($backupBase) -and (Test-NoLinkChain $backupBase) -eq 'OK') '백업 위치 폴더와 상위에 링크 없음'
    $inside = Invoke-AdkGit @('-C', $backupBase, 'rev-parse', '--is-inside-work-tree') @(0, 128)
    Assert-Step ("$inside" -ne 'true') '백업 위치가 다른 Git 작업 트리 안이 아님(git의 not a git repository 출력은 정상)'
    $bkBase = $backupBase; $bkRel = $op
} else {
    Assert-LocalRule $root
    $bkBase = $root; $bkRel = ".ai-dev-kit\local\backups\$op"
    foreach ($probe in @("$bkRel\JOURNAL.md") + @($rels | ForEach-Object { "$bkRel\before\$_.adkcopy"; "$bkRel\applied\$_.adkcopy" })) { Assert-LocalOnly $root $probe }
    Assert-LocalHidden $root
}
$r = Test-SafePath $bkBase $bkRel
Assert-Step ($r -eq 'OK') "백업 위치 경로 안전 ($r)"
$bk = Join-Path $bkBase $bkRel
Assert-Step (-not (Test-Path -LiteralPath $bk)) "새 operation 폴더 $op"
New-AdkDirectory $bkBase "$bkRel\before"
New-AdkDirectory $bkBase "$bkRel\applied"
$journal = New-AdkFile (Join-Path $bk 'JOURNAL.md') (Read-AdkFile (Join-Path $stage 'core\templates\records\JOURNAL.md')).Bytes
"OK: JOURNAL 생성: $bk\JOURNAL.md"
```

- 기본 위치를 쓰려면 사용자가 [N5] 전에 `.ai-dev-kit/local/.gitignore`를 직접 만들어 둔다. 내용은 `*` 한 줄이다. 이 파일로 로컬 기록 폴더가 스스로를 Git에서 제외한다. 하위 폴더의 제외 규칙은 상위 `.gitignore`보다 우선하므로, 이 파일이 그대로면 루트 `.gitignore`가 바뀌어도 이 폴더의 기록이 Git에 다시 보이지 않는다.
- 가이드 명령과 파일 처리 함수는 이 파일을 포함해 어떤 `.gitignore`도 만들거나 바꾸지 않는다. 이 파일이 없거나 `*` 한 줄이 아니면 [N5]는 아무 폴더·기록도 만들지 않고 멈춘다. 사용자가 규칙을 준비하거나 `$backupBase`로 프로젝트 밖 승인된 백업 위치를 쓴다. 둘 다 할 수 없으면 BLOCKED다.
- 저널과 이번에 쓸 모든 before·applied 사본 경로(`$rels`)가 Git에서 제외되고 추적 파일이 없을 때만 폴더를 만든다. 하나라도 아니면 아무 백업도 만들지 않고 멈춘다.
- 사본은 `before\<대상 상대 경로>.adkcopy`처럼 접미사를 붙인다. `.gitignore`나 `AGENTS.md`의 사본이 Git 규칙이나 지침으로 해석되지 않는다.
- `.ai-dev-kit/local` 아래 파일이 이미 Git에 추적 중이거나 제외할 수 없으면 `$backupBase`에 프로젝트 밖의 승인된 폴더를 준다. 그 폴더는 링크가 없고 다른 Git 작업 트리 안이 아니어야 한다.
- 저널은 대상 파일을 바꾸기 전에 [JOURNAL 원본 양식](../../core/templates/records/JOURNAL.md)대로 채운다(편집기로 `$bk\JOURNAL.md`를 연다). 새로 만들 파일은 변경 전 상태를 ABSENT로 적는다.

### [N6] 새 파일 하나 만들기(CREATE)

```powershell
# [N6] 승인한 적용 후보의 바이트를 그대로 새 파일로 만든다
$ErrorActionPreference = 'Stop'
$rel      = '<대상 상대 경로, 예: .ai-dev-kit/principles.md>'
$approved = '<미리보기·승인 때 기록한 적용 후보 SHA-256([C2])>'
Assert-Step ($approved -match '^[0-9A-Fa-f]{64}$') "승인 식별 형식: $rel"
Assert-Step ($rels -contains $rel) "[N4]에서 확인한 승인 경로: $rel"
Assert-Step ((Split-Path -Leaf $rel) -ine '.gitignore') "제외 규칙 파일은 자동 적용 대상 아님(수동): $rel"
$r = Test-SafePath $root $rel
Assert-Step ($r -eq 'OK') "대상 경로 안전: $rel ($r)"
$r = Test-SafePath $stage "candidates\$rel"
Assert-Step ($r -eq 'OK') "후보 경로 안전: $rel ($r)"
$cand = Read-AdkFile (Join-Path $stage "candidates\$rel")
Assert-Step ($cand.Sha -eq $approved.ToUpperInvariant()) "적용 후보 = 승인본: $rel"
$dst = Join-Path $root $rel
Assert-Step ((Get-AdkIdentity $dst) -eq 'ABSENT') "적용 직전 ABSENT: $rel"
$appliedCopy = Get-BackupPath $root $bk 'applied' $rel
$parent = Split-Path -Parent ($rel -replace '/', '\')
if ($parent) { New-AdkDirectory $root $parent }
$made = New-AdkFile $dst $cand.Bytes
"CREATED | $rel | SHA-256 $($made.Sha) | 파일 식별 $($made.Id)"
$appParent = Split-Path -Parent $appliedCopy.Ref
New-AdkDirectory $bk $appParent
$null = New-AdkFile $appliedCopy.Path $cand.Bytes
"applied 사본: $($appliedCopy.Ref)"
Assert-LocalHidden $root
```

- 대상에 쓰는 내용은 준비 공간 `candidates\` 아래 승인된 적용 후보에서 한 번 읽은 바이트뿐이다. 그 바이트의 해시가 승인값과 다르면 아무것도 쓰지 않는다.
- 확인 뒤 다른 프로그램이 같은 경로에 파일을 만들었으면 내용이 같더라도 덮어쓰지 않고 멈춘다. `CREATED` 줄이 출력되지 않았으면 CREATED로 기록하지 않는다. 그 경로에 파일이 남아 있으면 소유권 미확정으로 적고 그대로 둔다.
- `$rel`은 [N4]의 승인 목록 `$rels`에 있어야 한다. 제외 규칙 파일(`.gitignore`)은 만들지 않고 멈춘다. 파일 처리 함수도 `.gitignore` 쓰기를 예외 없이 거부한다.
- `CREATED` 줄의 SHA-256과 파일 식별을 바로 JOURNAL에 적는다. 파일 식별은 롤백·제거 후보를 볼 때 지금 파일이 이 작업이 만든 그 파일인지 대조하는 근거다. 다만 소유권을 확정하지는 않는다([R3]).
- 새 파일을 만든 뒤 applied 사본에서 실패하면 대상 파일은 이 작업이 만든 상태로 남는다. 출력된 `CREATED` 줄과 applied 실패를 JOURNAL에 그대로 적고 다음 파일로 넘어가지 않는다. 대상 파일은 자동으로 지우지 않는다.

### [N7] 적용 후 파일과 Git 상태 확인

```powershell
# [N7] 사용자 index 보존과 변경 범위 확인
$ErrorActionPreference = 'Stop'
$indexAfter = (Invoke-AdkGit @('-C', $root, 'ls-files', '-s')) -join "`n"
Assert-Step ($indexAfter -eq $indexBefore) 'Git index(staged 상태) 변경 없음'
Invoke-AdkGit @('-C', $root, '-c', 'core.quotepath=false', 'status', '--porcelain=v1', '--untracked-files=all')
Assert-LocalHidden $root
```

status에 나타난 변경이 승인된 파일뿐인지 미리보기와 대조한다. 백업·저널이 Git에 보이면 멈추고 보고한다.

## 4. 적용 후보, 미리보기와 승인

파일마다 원본 경로, 원본 commit, 대상 상대 경로, 작업 유형(CREATE, MERGE, REUSE, SKIP, CONFLICT), 기존 상태, 예상 내용 또는 diff, 변경 이유, 복구 방법을 보여 주고 승인받는다. 미리보기는 대상 파일을 바꾸지 않는다. 승인받은 파일과 작업만 적용하며 "전체 설치 승인" 같은 표현으로 미리보기 밖 변경을 추가하지 않는다.

식별은 세 가지를 구분한다.

| 식별 | 뜻 | 확인 |
|---|---|---|
| 원본 blob | 고정 commit 안의 원본 파일 | [N2] |
| 승인 적용 후보 | 자리표시자 치환이나 최소 병합까지 마친, 대상에 그대로 쓸 파일 | [C1]로 만들고 [C2]로 식별을 기록해 승인받는다 |
| 적용 후 실제 파일 | 대상에 쓴 결과 | [N6]·[E6]이 승인 적용 후보에서 읽은 바이트를 그대로 쓴다 |

```powershell
# [C1] 적용 후보 하나를 준비 공간 candidates\<대상 상대 경로>에 만든다
$ErrorActionPreference = 'Stop'
$rel     = '<대상 상대 경로>'
$baseRel = '<CREATE면 준비 공간 안의 원본 상대 경로(예: adapters/codex/templates/AGENTS.md). MERGE면 빈 문자열>'
$r = Test-SafePath $root $rel
Assert-Step ($r -eq 'OK') "대상 경로 안전: $rel ($r)"
$r = Test-SafePath $stage "candidates\$rel"
Assert-Step ($r -eq 'OK') "후보 경로 안전: $rel ($r)"
if ($baseRel) {
    $r = Test-SafePath $stage $baseRel
    Assert-Step ($r -eq 'OK') "원본 경로 안전: $baseRel ($r)"
    $from = Join-Path $stage $baseRel
} else {
    $from = Join-Path $root $rel
}
New-AdkDirectory $stage (Split-Path -Parent "candidates\$($rel -replace '/', '\')")
$null = New-AdkFile (Join-Path $stage "candidates\$rel") (Read-AdkFile $from).Bytes
"적용 후보: $(Join-Path $stage "candidates\$rel") (이 파일만 편집한다)"
```

```powershell
# [C2] 편집을 마친 적용 후보의 승인용 식별. 출력한 값을 미리보기와 JOURNAL에 적는다
$ErrorActionPreference = 'Stop'
$rel  = '<대상 상대 경로>'
$r = Test-SafePath $stage "candidates\$rel"
Assert-Step ($r -eq 'OK') "후보 경로 안전: $rel ($r)"
$cand = Join-Path $stage "candidates\$rel"
$now      = Get-AdkFileState (Join-Path $root $rel)
$current  = if ($now) { $now.Sha } else { 'ABSENT' }
$nowId    = if ($now) { $now.Id } else { '-' }
$approved = (Read-AdkFile $cand).Sha
if ($now) { Invoke-AdkGit @('--no-pager', 'diff', '--no-index', '--no-color', '--', (Join-Path $root $rel), $cand) @(0, 1) }
"남은 자리표시자 {{ 개수: $(@(Select-String -LiteralPath $cand -Pattern '\{\{').Count)"
"{0} | 미리보기 때 현재 식별 = {1} | 현재 파일 식별 = {2} | 승인 적용 후보 SHA-256 = {3}" -f $rel, $current, $nowId, $approved
```

- CREATE 후보는 [N2]에서 꺼낸 원본을, MERGE 후보는 현재 대상 파일을 복사해 만든다. 편집은 후보 파일에서만 한다. 대상 파일을 직접 편집하지 않는다.
- [C2]가 출력한 현재 식별은 [E4]의 `$expected`, 현재 파일 식별은 [E6]의 `$expectedId`, 승인 적용 후보 SHA-256은 [N6]·[E6]의 `$approved`로 쓴다. 후보를 다시 고치면 [C2]부터 다시 하고 다시 승인받는다.
- 바꿀 것이 없는 파일(REUSE·SKIP)은 후보를 만들지 않는다.

## 5. 자리표시자와 실제 값

- `AGENTS.md`: 적용 후보에서 `{{PROJECT_PURPOSE}}` 등 자리표시자를 실제 목적, 기술스택, 문서 경로, 검증 계약 위치, 프로젝트 규칙으로 바꾼다. 공통 원칙 참조(`.ai-dev-kit/principles.md`)가 실제 위치와 맞는지 확인한다. 없는 문서 항목은 지우거나 "미작성"과 확인 방법을 적는다.
- 프로젝트 문서: 실제 정보가 있는 역할만 만든다. 검증 계약(`TESTING.md` 역할)에는 실제로 실행해 본 빌드·테스트 명령만 적는다. 명령을 모르면 지어내지 말고 미확인으로 남기고 사용자와 정한다.
- 자리표시자 치환은 승인 전에 후보에서 끝낸다. [C2]의 `{{` 개수가 0이 아니면 남은 이유(원문에 원래 있는 표기 등)를 미리보기에 적는다.

## 6. 적용 기록

- [INSTALLATION 원본 양식](../../core/templates/records/INSTALLATION.md)을 `.ai-dev-kit/INSTALLATION.md`로 만들고(CREATE) 파일별 작업, CREATED 소유권, 적용 전 ABSENT, 적용 후 SHA-256, 원본 commit을 적는다.
- 양식 안의 참조는 대상의 실제 위치로 확인한다. 대상에 없는 파일로의 링크를 남기지 않는다.
- INSTALLATION에는 상대 경로만 쓰고 절대 경로, 백업 원문, 비밀값, 원시 로그를 넣지 않는다.

## 7. 새 세션 확인과 보고

- 파일 적용과 [N7] 확인만 끝났으면 상태는 APPLIED_UNVERIFIED다.
- 별도로 승인된 새 Codex 세션을 대상 Git 루트에서 시작해 유효 지침 발견, 공통 원칙 참조, 선택한 Skill 발견, 대표 행동을 확인한다. 방법과 제약은 [Codex Adapter](../../adapters/codex/README.md)의 Verification을 따른다. 이 확인이 실제 증거로 통과해야 INSTALLED로 기록한다.
- 보고에는 상태, 파일별 결과, 미검증 항목과 이유, 남은 작업을 적는다. 설치 확인과 대상 애플리케이션 전체 기능 검증을 구분한다.
