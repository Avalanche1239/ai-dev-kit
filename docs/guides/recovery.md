# 복구 가이드 — 중단, 롤백, 제거

하네스 적용 작업이 중간에 멈췄을 때, 특정 적용 작업 이전으로 되돌릴 때(롤백), 하네스 구성을 걷어낼 때(제거)의 수동 절차다. 적용 절차는 [신규 프로젝트 적용 가이드](apply-new-project.md)와 [기존 프로젝트 적용 가이드](apply-existing-project.md), 전체 입구는 [Quick Start](quick-start.md)를 본다. 상태·소유권·복구 표의 단일 기준은 [15단계 설계](../planning/15-installation-update-rollback.md) §3, §7, §10이고 경로·권한은 [16단계 보안 정책](../planning/16-security-permissions.md)을 따른다.

이 가이드는 자동 롤백 도구가 아니다. 복구도 적용과 같이 미리보기, 사용자 승인, 파일 하나 단위의 수동 작업, 기록 순서로 진행한다. `git reset --hard`, `git clean`, 전체 checkout, 폴더 전체 덮어쓰기를 기본 복구 방법으로 쓰지 않는다.

## 1. 공통 준비

1. 대상 Git 루트와 사용자 변경을 확인한다([신규 가이드](apply-new-project.md) [N1], [N3]). 복구 중에도 staged, unstaged, 미추적 사용자 변경과 Git index를 바꾸지 않는다.
2. 복구 대상 operation의 JOURNAL과 INSTALLATION을 읽는다. 기록은 판단 자료일 뿐이고 실제 파일과 대조해야 한다.
3. 복구 작업 자체에도 새 operation ID와 JOURNAL을 만든다. 복구가 지금 상태를 다시 바꾸므로 복구 전 현재 파일의 보호 사본을 필요한 범위에서 만든다([기존 가이드](apply-existing-project.md) [E3]).
4. 파일별 복구 계획을 미리보기로 보여 주고 승인받는다. 승인된 파일만 다룬다.

## 2. 중단·부분 실패 확인

JOURNAL에 적힌 마지막 진행 상태와 실제 파일을 비교해 파일마다 지금 어디에 있는지 정한다.

```powershell
# [R1] JOURNAL의 파일별 식별과 실제 파일 비교 (값은 JOURNAL에서 옮겨 적는다)
$files = @(
    @{ Rel = '<대상 상대 경로>'; Before = '<변경 전 SHA-256 또는 ABSENT>'; Applied = '<적용 후 SHA-256, 기록이 없으면 빈 값>' }
)
$id = '^([0-9A-Fa-f]{64}|ABSENT)$'
foreach ($f in $files) {
    $p = Join-Path $root $f.Rel
    $now = if (Test-Path -LiteralPath $p) { (Get-FileHash -Algorithm SHA256 -LiteralPath $p).Hash } else { 'ABSENT' }
    $state = if ("$($f.Before)" -notmatch $id) { 'UNKNOWN(변경 전 식별 없음 또는 형식 오류)' }
             elseif ($now -eq $f.Before) { '변경 전 상태(미실행 또는 되돌려짐)' }
             elseif ("$($f.Applied)" -notmatch $id) { 'UNKNOWN(변경 전과 다르나 적용 후 식별 없음)' }
             elseif ($now -eq $f.Applied) { '적용 직후 상태' }
             else { 'CONFLICT(기록과 다름: 사용자 수정 또는 부분 쓰기)' }
    '{0}: {1}' -f $f.Rel, $state
}
```

| 결과 | 판정 | 다음 |
|---|---|---|
| 모든 파일이 변경 전 상태 | 대상 무변경 | 작업을 다시 계획하거나 종료. INSTALLATION을 새로 쓰지 않음 |
| 일부는 적용 직후, 나머지는 변경 전 | PARTIAL | 실제 바뀐 파일만 목록으로 만들고 재개 또는 복구를 사용자가 선택 |
| 변경 전·적용 후 식별이 모두 있고 현재가 둘 다와 다른 파일이 있음 | CONFLICT | 그 파일은 재개·복구 모두 멈추고 차이를 보고 |
| JOURNAL이 없거나, 변경 전 식별이 비어 있거나 형식이 맞지 않음 | UNKNOWN | 변경 전 상태로도 충돌로도 판단하지 않음. 자동 재개·복구를 차단하고 부족한 근거를 보고 |
| 현재가 변경 전과 다르지만 적용 후 식별이 비어 있음 | UNKNOWN | 적용 직후인지 사용자 수정인지 판단할 수 없음. 자동 재개·복구를 차단하고 부족한 근거를 보고 |

- 식별 값은 SHA-256 64자리 또는 `ABSENT`만 인정한다. 그 밖의 값이나 자리표시자가 남아 있으면 UNKNOWN이다.
- UNKNOWN 파일이 하나라도 있으면 작업 전체를 "대상 무변경"이나 PARTIAL로 확정하지 않는다. 근거를 보완할지, 그 파일을 사용자가 직접 확인할지는 사용자가 정한다.

- 재개는 변경 전 상태인 파일이 승인 범위 안에 있고, 이미 적용한 파일이 적용 직후 상태이며, 백업 확인이 끝난 경우에만 한다. 하나라도 맞지 않으면 차단한다.
- 부분 복구는 실제로 바뀐 파일만 적용 순서의 역순으로 검토한다. 바뀌지 않은 파일은 건드리지 않는다.

## 3. 롤백 — 특정 작업 이전 상태로

롤백은 하나의 operation이 바꾼 파일만 그 작업 직전 상태로 돌린다. 저장소 전체를 이전 commit으로 돌리는 것이 아니다.

| 파일 | 조건 | 롤백 방법 |
|---|---|---|
| 그 작업에서 CREATE한 파일 | 현재 = 적용 직후, 다른 파일의 참조 확인 | 승인 후 그 파일만 삭제 |
| 그 작업에서 CREATE한 파일 | 적용 후 사용자 수정 | 자동 삭제 금지. 사용자 소유로 두거나 사용자가 직접 정리 |
| 그 작업에서 MERGE한 파일 | 현재 = 적용 직후, before 사본 해시 확인 | before 사본으로 복원 |
| 그 작업에서 MERGE한 파일 | 적용 후 사용자 수정 | before·applied·current를 비교해 하네스 변경만 빼는 후보를 만들고 승인 후 수동 편집 |
| REUSE한 파일 | - | 바꾸지 않음 |
| before 사본 누락·해시 불일치, 경로 불확실 | - | 그 파일은 복구 차단. 가능한 수동 조정안만 제시 |

- 여러 번 적용한 경우 롤백 기준은 그 operation의 직전 상태다. 오래된 작업의 백업을 최신 파일에 바로 덮어쓰지 않는다.
- 공유 INSTALLATION도 관리 파일이다. 롤백 뒤 실제 상태에 맞게 고치고, 롤백한 작업은 History에 롤백 결과로 남긴다.
- 로컬 제외 규칙을 바꾼 작업을 롤백할 때는 로컬 기록이 남아 있는지 먼저 확인한다(5절).

```powershell
# [R2] MERGE 파일 하나를 검증된 before 사본으로 복원
$rel = '<대상 상대 경로>'
$copy = Join-Path $bk ('before\' + ($rel -replace '[\\/]', '__'))
$beforeHash = '<JOURNAL의 변경 전 SHA-256>'
$appliedHash = '<JOURNAL의 적용 후 SHA-256>'
$p = Join-Path $root $rel
Assert-Step ((Get-FileHash -Algorithm SHA256 -LiteralPath $copy).Hash -eq $beforeHash) "before 사본 확인: $rel"
Assert-Step ((Get-FileHash -Algorithm SHA256 -LiteralPath $p).Hash -eq $appliedHash) "현재 = 적용 직후(사용자 수정 없음): $rel"
Copy-Item -LiteralPath $copy -Destination $p
Assert-Step ((Get-FileHash -Algorithm SHA256 -LiteralPath $p).Hash -eq $beforeHash) "복원 후 해시 = 변경 전: $rel"
```

`$bk`는 복구 대상 operation의 백업 디렉터리, `$root`와 `Assert-Step`은 [신규 가이드](apply-new-project.md) [N1], [N3]에서 준비한 값이다. 두 번째 확인이 실패하면 사용자 수정이 있는 것이므로 덮어쓰지 않고 위 표의 사용자 수정 행으로 처리한다.

## 4. 제거 — 하네스 구성 걷어내기

제거는 최초 설치 뒤의 모든 관리 작업 이력(INSTALLATION History, 각 JOURNAL)을 검토해 하네스가 추가한 구성과 변경을 뺀다.

| 소유권 | 처리 |
|---|---|
| CREATED | 현재가 적용 직후와 같고 참조를 확인했으면 승인 후 삭제. 적용 후 수정됐으면 자동 삭제하지 않고 사용자 소유로 넘길지 묻는다 |
| MERGED | 하네스가 넣은 부분만 검토해 빼는 후보를 만들고 승인 후 수동 편집. 사용자가 그 뒤 고친 부분은 보존 |
| REUSED | 바꾸지 않음. 원래 사용자 파일이다 |
| 관리 기록 밖 사용자 파일 | 바꾸지 않음 |

- 근거(before 사본, 적용 후 식별, JOURNAL)가 부족하면 그 파일의 제거를 차단하고 UNKNOWN과 부족한 근거를 보고한다. 기록이 모두 있는데 현재 파일이 기록과 다르면 CONFLICT로 보고한다.
- `.ai-dev-kit/` 폴더에 사용자 파일, 백업, 인계·검증 기록이 남아 있으면 폴더 전체를 지우지 않는다.
- 진입 지침에서 공통 원칙 참조를 빼는 것과 `.ai-dev-kit/principles.md` 삭제를 함께 검토한다. 한쪽만 하면 깨진 참조가 남는다.
- 제거 뒤 승인된 새 세션에서 지침·Skill·참조가 실제로 빠졌는지 확인해야 REMOVED로 기록한다. 확인 전에는 REMOVED로 적지 않는다.

## 5. 기록과 백업 보존

- 백업과 JOURNAL은 복구나 제거가 끝나고 결과를 확인하기 전에 지우지 않는다.
- 로컬 기록이 남아 있는 동안 `.ai-dev-kit/local/` 제외 규칙을 지우지 않는다. 지우면 백업·저널이 Git에 올라갈 수 있다. 규칙을 유지하거나 기록을 승인된 밖의 위치로 옮기는 것을 사용자와 정한다.
- 복구 보고와 공유 INSTALLATION에 백업 원문, 사용자 파일 내용, 비밀값, 절대 경로를 넣지 않는다.
- 백업·저널의 최종 삭제나 보관은 사용자가 따로 승인한다.

## 6. 보고

복구 작업마다 다음을 보고한다: 대상 operation, 파일별 판정과 처리, 차단된 파일과 이유, 보존한 사용자 변경, 복구 후 Git index와 status 비교 결과, 새 세션 확인 여부, 남은 기록과 보존 위치. 복구하지 못한 항목이 남으면 정상 복구나 REMOVED로 표시하지 않는다.
