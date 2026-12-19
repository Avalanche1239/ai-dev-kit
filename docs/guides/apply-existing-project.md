# 기존 프로젝트 적용 가이드

이미 지침, 문서, Skill, 검증 명령, 사용자 변경이 있는 프로젝트에 하네스를 수동으로 적용하거나 수동으로 업데이트하는 절차다. 14단계 흐름, 구성 선택, 기본 명령([N1]~[N7])은 [신규 프로젝트 적용 가이드](apply-new-project.md)와 같다. 이 문서는 기존 상태 때문에 달라지는 판단과 추가 확인만 다룬다. 중단·롤백·제거는 [복구 가이드](recovery.md)를 본다. 정책 기준은 [15단계 설계](../planning/15-installation-update-rollback.md)와 [16단계 보안 정책](../planning/16-security-permissions.md)이다.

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
| 같은 이름 Skill, 내용 동일 | `.agents/skills/<skill>/` 전체 파일 해시 | REUSE. 파일을 다시 쓰지 않는다 |
| 같은 이름 Skill, 내용 다름 | 경로, 내용 차이, 출처(프로젝트 고유 Skill인지) | CONFLICT. 기존 유지, 다른 이름으로 설치, 승인된 교체 중 사용자 선택. 선택 전 적용하지 않는다 |
| 기존 프로젝트 문서·검증 명령 | README, docs, 빌드·테스트 스크립트, CI 설정 | 역할을 충족하면 REUSE하고 진입 지침에 그 경로를 적는다. 검증 명령은 실제로 실행 가능한 것만 쓴다 |
| `.ai-dev-kit/`가 이미 있음 | INSTALLATION 존재와 내용, 다른 용도 사용 여부 | INSTALLATION이 있으면 이전 관리 기록으로 읽고 수동 업데이트(4절)로 처리한다. 하네스와 무관한 용도면 CONFLICT로 보고 사용자에게 다른 경로를 정하게 한다 |
| 기존 `.gitignore`·로컬 제외 규칙 | 제외 범위, `.ai-dev-kit/` 전체를 무시하는지 | `.ai-dev-kit/local/`만 제외하는 최소 줄을 MERGE 후보로 제시. 공유 기록까지 숨기는 규칙은 사용자와 조정 |
| 로컬 기록 파일이 이미 Git에 추적 중 | `git ls-files -- .ai-dev-kit/local` | 제외 규칙은 추적 중인 파일에 적용되지 않는다. 그 위치에 백업·저널을 쓰지 않고 승인된 프로젝트 밖 위치를 쓴다. 추적 해제는 사용자가 따로 정한다 |
| staged·unstaged·미추적 사용자 변경 | `status`, `ls-files -s` | 변경이 있는 경로는 적용 대상에서 빼거나 사용자 결정 전 차단. 적용 전후 `ls-files -s`가 같아야 한다 |
| 승인 뒤 파일이 바뀜 | [E4] 직전 재확인 | 미리보기 때의 식별과 다르면 그 파일은 적용하지 않고 다시 미리보기한다 |
| 링크·junction·reparse point, 대소문자만 다른 경로 | [N4] `Test-TargetPath` | 경계가 불명확하면 차단. 링크 대상 파일을 대신 고치지 않는다 |
| 읽기·쓰기 권한 부족 | 실제 접근 오류 | 권한을 올리거나 ACL을 바꾸지 않는다. 가능한 부분과 차단된 부분을 나누어 보고하고 사용자가 직접 적용하도록 안내 |

## 3. 추가 명령 (Windows PowerShell 5.1)

[신규 가이드](apply-new-project.md)의 [N1]~[N3]을 먼저 실행해 `Assert-Step`, `$root`, `$indexBefore`, `$stage`를 준비한다. 자리표시자 `'<...>'`는 실제 값으로 바꾼다.

### [E1] 기존 지침·Skill 확인

```powershell
# [E1] 지침과 Skill의 현재 식별 기록
Get-ChildItem -LiteralPath $root -Recurse -Force -File -Include 'AGENTS.md', 'AGENTS.override.md' |
    Where-Object { $_.FullName -notmatch '\\\.git\\' } |
    ForEach-Object { '{0}  {1}' -f (Get-FileHash -Algorithm SHA256 -LiteralPath $_.FullName).Hash, $_.FullName.Substring($root.Length + 1) }
$skills = Join-Path $root '.agents\skills'
if (Test-Path -LiteralPath $skills) {
    Get-ChildItem -LiteralPath $skills -Recurse -Force -File |
        ForEach-Object { '{0}  {1}' -f (Get-FileHash -Algorithm SHA256 -LiteralPath $_.FullName).Hash, $_.FullName.Substring($root.Length + 1) }
}
```

### [E2] 같은 이름 Skill 비교

```powershell
# [E2] 준비 공간의 Skill과 대상의 같은 이름 Skill을 파일 단위로 비교
$skill = '<skill 이름>'
$skillSrc = Join-Path $stage "core\skills\$skill"
$skillDst = Join-Path $root ".agents\skills\$skill"
$names = @(Get-ChildItem -LiteralPath $skillSrc, $skillDst -Recurse -File | ForEach-Object { $_.FullName.Substring($(if ($_.FullName.StartsWith($skillSrc + '\')) { $skillSrc.Length } else { $skillDst.Length })) }) | Sort-Object -Unique
$diff = foreach ($n in $names) {
    $ha = if (Test-Path -LiteralPath ($skillSrc + $n)) { (Get-FileHash -LiteralPath ($skillSrc + $n)).Hash } else { 'ABSENT' }
    $hb = if (Test-Path -LiteralPath ($skillDst + $n)) { (Get-FileHash -LiteralPath ($skillDst + $n)).Hash } else { 'ABSENT' }
    if ($ha -ne $hb) { "$n 원본=$ha 대상=$hb" }
}
if ($diff) { 'CONFLICT 후보'; $diff } else { 'REUSE: 모든 파일 동일' }
```

### [E3] 기존 파일 백업(MERGE 전)

```powershell
# [E3] 바꿀 기존 파일 하나를 before/에 바이트 그대로 복사하고 다시 읽어 확인
$rel = '<바꿀 기존 파일의 대상 상대 경로>'
$src = Join-Path $root $rel
$copy = Join-Path $bk ('before\' + ($rel -replace '[\\/]', '__'))
$h0 = (Get-FileHash -Algorithm SHA256 -LiteralPath $src).Hash
Copy-Item -LiteralPath $src -Destination $copy
$h1 = (Get-FileHash -Algorithm SHA256 -LiteralPath $copy).Hash
Assert-Step ($h0 -eq $h1) "before 사본 해시 일치: $rel"
"before SHA-256 $rel = $h0"
```

before 사본의 해시를 JOURNAL에 적고 나서 원본 파일을 편집한다. 사본이 없거나 해시가 다르면 그 파일을 바꾸지 않는다.

### [E4] 적용 직전 재확인

```powershell
# [E4] 미리보기 때 기록한 식별과 현재 상태 비교
$rel = '<대상 상대 경로>'
$expected = '<미리보기 때 기록한 SHA-256, 새 파일이면 ABSENT>'
$p = Join-Path $root $rel
$now = if (Test-Path -LiteralPath $p) { (Get-FileHash -Algorithm SHA256 -LiteralPath $p).Hash } else { 'ABSENT' }
Assert-Step ($now -eq $expected) "승인 뒤 변경 없음: $rel"
Assert-Step (((git -C $root -c core.quotepath=false ls-files -s) -join "`n") -eq $indexBefore) 'Git index 변경 없음'
```

### [E5] 로컬 제외 규칙 확인

```powershell
# [E5] 로컬 기록 위치가 제외되는지, 공유 기록은 제외되지 않는지
git -C $root check-ignore -v -- '.ai-dev-kit/local/x'
"local 제외 rc=$LASTEXITCODE (0이면 제외됨)"
git -C $root check-ignore -q -- '.ai-dev-kit/INSTALLATION.md'
Assert-Step ($LASTEXITCODE -eq 1) 'INSTALLATION.md는 제외되지 않음'
"추적 중인 로컬 기록: $((git -C $root ls-files -- '.ai-dev-kit/local') -join ', ')"
```

로컬 제외가 없으면 `.gitignore`에 `.ai-dev-kit/local/` 한 줄을 넣는 것을 별도 파일 행(기존 `.gitignore`면 MERGE, 없으면 CREATE)으로 미리보기하고 승인받는다. 그 전에는 저널과 백업을 승인된 프로젝트 밖 위치에 둔다.

## 4. 재적용과 수동 업데이트

이전 INSTALLATION이 있으면 각 관리 파일에 대해 세 가지를 비교한다.

| 기호 | 뜻 |
|---|---|
| A | 이전 적용 직후 상태(INSTALLATION의 적용 후 식별, JOURNAL의 applied 사본) |
| C | 현재 대상 파일 |
| N | 새로 적용하려는 원본 commit의 내용 |

| 비교 결과 | 처리 |
|---|---|
| C = A, N = A | 변경 없음. 파일과 INSTALLATION을 고치지 않음 |
| C = A, N ≠ A | 사용자 수정 없음. 새 내용으로 바꾸는 것을 미리보기 후 승인받아 적용 |
| C ≠ A, N = A | 사용자가 적용 후 수정함. 현재 파일 유지(사용자 변경 보존) |
| C ≠ A, N ≠ A | 3자 비교로 겹치는 변경과 정책 충돌을 확인한다. 승인된 수동 병합 전에는 CONFLICT로 두고 적용하지 않음 |
| C = N | 이미 원하는 내용인지 확인하고 기록과 소유권만 맞는지 검토 |
| A 불명 또는 기록 누락 | 안전한 비교 기준을 복원하기 전에는 자동 변경 금지. 현재 파일 보존 |

이 표는 15단계 §9의 비교 기준을 그대로 옮긴 것이다. 원본에서 Skill이나 파일이 사라졌다고 대상의 사용자 파일을 자동으로 지우지 않는다.

- 원본 commit은 사용자가 검토해 고른 전체 SHA로만 바꾼다. 최신 main을 자동으로 따라가지 않는다.
- 업데이트도 새 operation ID와 JOURNAL, 변경 전 백업([E3])을 만든다.
- 이전에 CREATED, MERGED로 기록된 파일을 이번에 바꾸지 않으면 기존 소유권과 적용 commit을 그대로 둔다. 이번 SKIP·CONFLICT는 이전 관리 기록을 지우지 않는다.
- 자동·선택 업데이트 기능(FR-07-05)과 별도 진단 기능(FR-07-07)은 MVP 범위가 아니다. 이 비교는 사람이 하는 수동 절차다.

## 5. 기록과 보고

- INSTALLATION과 JOURNAL은 [신규 가이드](apply-new-project.md) 6절과 같다. 재사용한 기존 파일은 처음 관리할 때 REUSED로 적고 원래 소유권을 사용자에게 둔다.
- 보고에는 충돌한 파일과 선택지, 사용자가 정한 처리, 차단된 파일과 이유, 보존한 사용자 변경을 적는다.
- 새 세션 확인은 [신규 가이드](apply-new-project.md) 7절과 같다. 하위 지침이 있으면 그 경로에서 시작한 세션도 따로 확인한다.
