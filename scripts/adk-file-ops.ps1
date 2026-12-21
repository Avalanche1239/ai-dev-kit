# ai-dev-kit 수동 적용·복구용 파일 처리 함수 (Windows PowerShell 5.1 전용)
#
# 책임: 가이드 블록(docs/guides)이 대상 프로젝트의 파일을 읽고, 새로 만들고, 승인된 내용으로 고칠 때
#       안전성 확인과 실제 파일 작업을 같은 파일 핸들 안에서 한다.
# 하지 않는 일: 설치 계획 결정, 승인, 여러 파일의 자동 적용, 자동 복원·자동 삭제, 기록 작성, 권한·설정 변경.
#       이 버전에는 파일을 지우는 함수가 없다. 복원·제거는 후보와 차이만 보여 주고 사용자가 직접 판단한다.
#       Git 제외 규칙 파일(.gitignore)은 예외 없이 만들거나 바꾸지 않는다. 필요한 제외 규칙은 사용자가 미리 준비한다.
# 사용: 가이드 [N2]가 고정 commit에서 꺼낸 이 파일을 확인한 뒤 현재 PowerShell 창에 불러온다.
#       함수는 실패하면 'STOP:'으로 시작하는 오류를 던지고, 그 블록의 나머지는 실행되지 않는다.
#       각 함수는 창의 오류 처리 설정과 관계없이 내부 오류에서 멈춘다.

$ErrorActionPreference = 'Stop'

if (-not ('AdkNative' -as [type])) {
    Add-Type -TypeDefinition @'
using System;
using System.Runtime.InteropServices;
using System.Text;
using Microsoft.Win32.SafeHandles;
public static class AdkNative {
    [StructLayout(LayoutKind.Sequential)]
    public struct FileInfo {
        public uint Attributes;
        public System.Runtime.InteropServices.ComTypes.FILETIME Created, Accessed, Written;
        public uint VolumeSerial, SizeHigh, SizeLow, Links, IndexHigh, IndexLow;
    }
    [DllImport("kernel32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    public static extern SafeFileHandle CreateFileW(string name, uint access, uint share, IntPtr security, uint disposition, uint flags, IntPtr template);
    [DllImport("kernel32.dll", SetLastError = true)]
    public static extern bool GetFileInformationByHandle(SafeFileHandle handle, out FileInfo info);
    [DllImport("kernel32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    public static extern uint GetFinalPathNameByHandleW(SafeFileHandle handle, StringBuilder path, uint size, uint flags);
}
'@
}

function Assert-Step([bool]$Condition, [string]$Message) {
    $ErrorActionPreference = 'Stop'
    if (-not $Condition) { throw "STOP: $Message" }
    "OK: $Message"
}

function Get-AdkBytesHash([byte[]]$Bytes) {
    $ErrorActionPreference = 'Stop'
    $sha = [Security.Cryptography.SHA256]::Create()
    try { -join ($sha.ComputeHash($Bytes) | ForEach-Object { $_.ToString('X2') }) } finally { $sha.Dispose() }
}

# 파일 하나를 연다. Read는 다른 쓰기·삭제를 막고, Write·CreateNew는 다른 모든 접근을 막는다.
# 링크(reparse point)를 따라가지 않으며, 실제로 열린 파일의 위치가 요청한 경로와 다르면(짧은 이름, 링크 등) 멈춘다.
# Write·CreateNew는 하드 링크가 있는 파일(이름이 둘 이상)을 거부한다.
# 쓰기(Write·CreateNew)에 쓸 경로를 실제로 열 경로 기준으로 확인한다. 파일을 열거나 만들기 전에 멈춘다.
# - 입력이 그대로 정규화된 로컬 절대 경로여야 한다. 끝 점·끝 공백·'.'·'..'·빈 구간·':' 등은 Windows가 다른 이름으로 바꿔 열 수 있으므로 거부한다.
# - 실제로 열 경로의 이름이 .gitignore(대소문자 무관)이면 예외 없이 거부한다. 제외 규칙이 바뀌면 백업·저널이 Git에 보일 수 있기 때문이다.
function Assert-AdkWritePath([string]$Path) {
    $ErrorActionPreference = 'Stop'
    if ([string]::IsNullOrWhiteSpace($Path) -or $Path -notmatch '^[A-Za-z]:\\[^\\]') { throw "STOP: 로컬 드라이브 절대 경로만 지원(대상 무변경): $Path" }
    foreach ($s in @($Path.Substring(3) -split '[\\/]')) {
        if ($s -in '', '.', '..' -or $s -match '[. ]$' -or $s -match '[:*?"<>|\x00-\x1f]' -or $s -match '^(?i:con|prn|aux|nul|com[1-9]|lpt[1-9])(\..*)?$') { throw "STOP: 지원하지 않는 경로 형태(끝 점·공백 등, 대상 무변경): $Path" }
    }
    $full = [IO.Path]::GetFullPath($Path)
    if (-not [string]::Equals($full, $Path.Replace('/', '\'), [StringComparison]::OrdinalIgnoreCase)) { throw "STOP: 실제로 열 경로가 입력과 다름(대상 무변경): $Path -> $full" }
    if ((Split-Path -Leaf $full) -ieq '.gitignore') { throw "STOP: 제외 규칙 파일(.gitignore)은 만들거나 바꾸지 않음. 사용자가 직접 준비·수정(대상 무변경): $full" }
    $full
}

function Open-AdkFile([string]$Path, [ValidateSet('Read', 'Write', 'CreateNew')][string]$Mode) {
    $ErrorActionPreference = 'Stop'
    $full = if ($Mode -eq 'Read') { [IO.Path]::GetFullPath($Path) } else { Assert-AdkWritePath $Path }
    if ($full -notmatch '^[A-Za-z]:\\') { throw "STOP: 로컬 드라이브 경로만 지원(UNC 등 미지원): $Path" }
    $read = [uint32]2147483648; $write = [uint32]1073741824; $delete = [uint32]65536
    switch ($Mode) {
        'Read'      { $access = $read;                    $share = 1; $disp = 3 }
        'Write'     { $access = $read + $write;           $share = 0; $disp = 3 }
        'CreateNew' { $access = $read + $write + $delete; $share = 0; $disp = 1 }
    }
    $h = [AdkNative]::CreateFileW($full, $access, $share, [IntPtr]::Zero, $disp, [uint32]0x00200080, [IntPtr]::Zero)
    if ($h.IsInvalid) {
        $code = [Runtime.InteropServices.Marshal]::GetLastWin32Error()
        $why = switch ($code) { 2 { '파일 없음' } 3 { '경로 없음' } 5 { '접근 거부 또는 폴더' } 32 { '다른 프로그램이 사용 중' } 80 { '이미 있음' } default { "Win32 오류 $code" } }
        $err = New-Object System.Exception ("STOP: 파일 열기 실패($Mode, $why): $Path")
        $err.Data['Win32'] = $code
        throw $err
    }
    try {
        $info = New-Object AdkNative+FileInfo
        if (-not [AdkNative]::GetFileInformationByHandle($h, [ref]$info)) { throw "STOP: 파일 식별 정보를 읽지 못함: $Path" }
        if ($info.Attributes -band 0x410) { throw "STOP: 일반 파일이 아님(폴더·링크·reparse point): $Path" }
        $sb = New-Object Text.StringBuilder 32768
        $n = [AdkNative]::GetFinalPathNameByHandleW($h, $sb, 32768, 0)
        if ($n -eq 0 -or $n -ge 32768) { throw "STOP: 실제 파일 위치를 확인하지 못함: $Path" }
        $final = $sb.ToString()
        if ($final.StartsWith('\\?\UNC\')) { throw "STOP: 네트워크 경로는 지원하지 않음: $Path" }
        if ($final.StartsWith('\\?\')) { $final = $final.Substring(4) }
        if (-not [string]::Equals($final, $full, [StringComparison]::OrdinalIgnoreCase)) { throw "STOP: 실제로 열린 파일 위치가 다름(짧은 이름·링크 등): $Path -> $final" }
        if ($Mode -ne 'Read' -and (Split-Path -Leaf $final) -ieq '.gitignore') { throw "STOP: 제외 규칙 파일(.gitignore)은 바꾸지 않음: $final" }
        if ($Mode -ne 'Read' -and $info.Links -ne 1) { throw "STOP: 하드 링크가 있는 파일(이름 $($info.Links)개)은 바꾸지 않음: $Path" }
        $id = '{0:X8}-{1:X8}{2:X8}' -f $info.VolumeSerial, $info.IndexHigh, $info.IndexLow
        $access2 = if ($Mode -eq 'Read') { [IO.FileAccess]::Read } else { [IO.FileAccess]::ReadWrite }
        $stream = New-Object IO.FileStream($h, $access2)
        [pscustomobject]@{ Handle = $h; Stream = $stream; Id = $id; Links = $info.Links; Path = $full }
    } catch {
        $h.Dispose()
        if ($Mode -eq 'CreateNew') { throw "STOP: 새로 만든 파일의 확인 실패. 파일이 남아 있음(이 작업이 만듦, 자동 삭제 안 함): $Path : $($_.Exception.Message)" }
        throw
    }
}

function Read-AdkStream($Stream) {
    $ErrorActionPreference = 'Stop'
    $Stream.Position = 0
    $len = [int]$Stream.Length
    $buf = New-Object byte[] $len
    $off = 0
    while ($off -lt $len) {
        $got = $Stream.Read($buf, $off, $len - $off)
        if ($got -le 0) { throw 'STOP: 파일을 끝까지 읽지 못함' }
        $off += $got
    }
    , $buf
}

# 일반 파일 하나의 바이트, SHA-256, 파일 식별(볼륨·파일 번호)을 한 번에 읽는다.
function Read-AdkFile([string]$Path) {
    $ErrorActionPreference = 'Stop'
    $f = Open-AdkFile $Path 'Read'
    try {
        $bytes = Read-AdkStream $f.Stream
        [pscustomobject]@{ Bytes = $bytes; Sha = (Get-AdkBytesHash $bytes); Id = $f.Id; Links = $f.Links }
    } finally { $f.Stream.Dispose() }
}

# 현재 식별: 파일이 없으면 ABSENT, 있으면 SHA-256. 접근 오류·폴더·링크는 ABSENT로 보지 않고 멈춘다.
function Get-AdkIdentity([string]$Path) {
    $ErrorActionPreference = 'Stop'
    try { $f = Open-AdkFile $Path 'Read' }
    catch {
        if ($_.Exception.Data['Win32'] -eq 2) { return 'ABSENT' }
        if ($_.Exception.Data['Win32'] -eq 3) {
            $parent = Split-Path -Parent ([IO.Path]::GetFullPath($Path))
            if (-not [IO.Directory]::Exists($parent)) { return 'ABSENT' }
        }
        throw
    }
    try { Get-AdkBytesHash (Read-AdkStream $f.Stream) } finally { $f.Stream.Dispose() }
}

# 새 파일을 만든다. 같은 경로에 무엇이든 있으면 덮어쓰지 않고 멈춘다(대상 무변경).
# 성공하면 이 호출이 만든 파일의 SHA-256과 파일 식별을 돌려준다. 이 식별이 CREATED 소유권의 근거다.
function New-AdkFile([string]$Path, [byte[]]$Bytes) {
    $ErrorActionPreference = 'Stop'
    $want = Get-AdkBytesHash $Bytes
    try { $f = Open-AdkFile $Path 'CreateNew' }
    catch {
        if ($_.Exception.Data['Win32'] -eq 80) { throw "STOP: 이미 있는 파일은 덮어쓰지 않음(대상 무변경): $Path" }
        throw
    }
    try {
        $f.Stream.Write($Bytes, 0, $Bytes.Length)
        $f.Stream.Flush($true)
        $back = Get-AdkBytesHash (Read-AdkStream $f.Stream)
        if ($back -ne $want) { throw "다시 읽은 내용이 다름" }
    } catch {
        $f.Stream.Dispose()
        throw "STOP: 이 작업이 새로 만든 파일에서 쓰기 실패: $Path (파일 식별 $($f.Id), 이 작업이 만든 파일로 기록, 자동 삭제하지 않음): $($_.Exception.Message)"
    }
    $f.Stream.Dispose()
    [pscustomobject]@{ Sha = $want; Id = $f.Id }
}

# 기존 파일 하나를 배타적으로 열고, 그 핸들에서 읽은 현재 내용과 파일 식별이 기록과 같을 때만 같은 핸들로 새 바이트를 쓴다.
# 파일 식별(ExpectedId)은 필수다. 없거나 형식이 틀리면 파일을 열기 전에 멈춘다.
# 열려 있는 동안 다른 프로그램은 이 파일을 열거나 바꾸거나 이름을 바꿀 수 없다(실패한 쪽이 오류를 받는다).
function Set-AdkFile([string]$Path, [string]$ExpectedSha, [byte[]]$Bytes, [string]$ExpectedId) {
    $ErrorActionPreference = 'Stop'
    if ($ExpectedSha -notmatch '^[0-9A-Fa-f]{64}$') { throw "STOP: 기대 식별 형식 오류: $Path" }
    if ($ExpectedId -cnotmatch '^[0-9A-F]{8}-[0-9A-F]{16}$') { throw "STOP: 파일 식별(ExpectedId) 없음 또는 형식 오류(대상 무변경): $Path" }
    $want = Get-AdkBytesHash $Bytes
    $f = Open-AdkFile $Path 'Write'
    try {
        $now = Get-AdkBytesHash (Read-AdkStream $f.Stream)
        if ($now -ne $ExpectedSha.ToUpperInvariant()) { throw "STOP: 쓰기 직전 현재 내용이 기록과 다름(사용자 변경 가능성, 대상 무변경): $Path" }
        if ($f.Id -ne $ExpectedId) { throw "STOP: 파일 식별이 기록과 다름(대상 무변경): $Path" }
        try {
            $f.Stream.Position = 0
            $f.Stream.SetLength(0)
            $f.Stream.Write($Bytes, 0, $Bytes.Length)
            $f.Stream.Flush($true)
            $back = Get-AdkBytesHash (Read-AdkStream $f.Stream)
            if ($back -ne $want) { throw '다시 읽은 내용이 다름' }
        } catch {
            throw "STOP: 쓰기 중 실패: $Path. 파일이 일부만 바뀌었을 수 있음. before 사본과 JOURNAL로 수동 확인: $($_.Exception.Message)"
        }
        [pscustomobject]@{ Sha = $want; Id = $f.Id }
    } finally { $f.Stream.Dispose() }
}

# 현재 파일의 내용·파일 식별·링크 수를 읽기 전용으로 확인한다(복원·제거 후보 판단용, 쓰지 않음). 없으면 $null.
function Get-AdkFileState([string]$Path) {
    $ErrorActionPreference = 'Stop'
    if ((Get-AdkIdentity $Path) -eq 'ABSENT') { return $null }
    Read-AdkFile $Path
}

# 폴더와 그 상위 폴더 전체에 링크·junction·reparse point가 없는지
function Test-NoLinkChain([string]$Path) {
    $ErrorActionPreference = 'Stop'
    $p = [IO.Path]::GetFullPath($Path)
    while ($p) {
        if (Test-Path -LiteralPath $p) {
            $item = Get-Item -LiteralPath $p -Force
            if ($item.Attributes -band [IO.FileAttributes]::ReparsePoint) { return "링크·junction·reparse point: $p" }
        }
        $p = Split-Path -Parent $p
    }
    'OK'
}

# 기준 폴더 아래 상대 경로의 형식과 경계. 기준 폴더 자체와 상위, 이미 있는 구성 요소의 링크와
# 실제 이름(대소문자·짧은 이름 별칭)을 확인한다. 모호하면 거부한다.
function Test-SafePath([string]$Base, [string]$Relative) {
    $ErrorActionPreference = 'Stop'
    $Base = [IO.Path]::GetFullPath($Base).TrimEnd('\')
    if (-not [IO.Directory]::Exists($Base)) { return "기준 폴더 없음: $Base" }
    $chain = Test-NoLinkChain $Base
    if ($chain -ne 'OK') { return $chain }
    if ([string]::IsNullOrWhiteSpace($Relative) -or [IO.Path]::IsPathRooted($Relative) -or $Relative -match '[:*?"<>|\x00-\x1f]') { return "허용되지 않는 상대 경로 형식: $Relative" }
    $segs = @($Relative -split '[\\/]')
    foreach ($s in $segs) {
        if ($s -in '', '.', '..' -or $s -match '[. ]$' -or $s -match '^(?i:con|prn|aux|nul|com[1-9]|lpt[1-9])(\..*)?$' -or $s -ieq '.git') { return "허용되지 않는 상대 경로 형식: $Relative" }
    }
    $full = [IO.Path]::GetFullPath((Join-Path $Base $Relative))
    if (-not $full.StartsWith($Base + '\', [StringComparison]::OrdinalIgnoreCase)) { return '기준 폴더 밖 경로' }
    $p = $Base
    foreach ($s in $segs) {
        $next = Join-Path $p $s
        if (-not (Test-Path -LiteralPath $next)) { break }
        $same = @(Get-ChildItem -LiteralPath $p -Force | Where-Object { $_.Name -ceq $s })
        if ($same.Count -ne 1) { return "실제 이름과 다름(대소문자·짧은 이름 별칭): $next" }
        if ($same[0].Attributes -band [IO.FileAttributes]::ReparsePoint) { return "링크·junction·reparse point: $next" }
        $p = $next
    }
    'OK'
}

# 기준 폴더 아래에 폴더를 하나씩 만든다. 경로 확인을 통과한 경우에만 만들고 만든 뒤 다시 확인한다.
function New-AdkDirectory([string]$Base, [string]$Relative) {
    $ErrorActionPreference = 'Stop'
    $r = Test-SafePath $Base $Relative
    if ($r -ne 'OK') { throw "STOP: 폴더 경로 안전: $Relative ($r)" }
    $p = [IO.Path]::GetFullPath($Base).TrimEnd('\')
    foreach ($s in @($Relative -split '[\\/]')) {
        $p = Join-Path $p $s
        if (-not (Test-Path -LiteralPath $p)) { New-Item -ItemType Directory -Path $p | Out-Null }
    }
    $r = Test-SafePath $Base $Relative
    if ($r -ne 'OK') { throw "STOP: 만든 폴더 확인: $Relative ($r)" }
}

# git 실행. 허용한 종료 코드가 아니면 멈춘다.
function Invoke-AdkGit([string[]]$Arguments, [int[]]$OkExitCodes = @(0)) {
    $ErrorActionPreference = 'Stop'
    $out = & git @Arguments
    $code = $LASTEXITCODE
    if ($OkExitCodes -notcontains $code) { throw "STOP: git $($Arguments -join ' ') 실패(종료 코드 $code)" }
    $out
}

# 루트 안 경로 하나가 Git에서 제외되고 추적되지 않는지
function Assert-LocalOnly([string]$Root, [string]$Relative) {
    $ErrorActionPreference = 'Stop'
    $r = $Relative -replace '\\', '/'
    $null = Invoke-AdkGit @('-C', $Root, 'check-ignore', '-q', '--', $r) @(0, 1)
    if ($LASTEXITCODE -ne 0) { throw "STOP: Git 제외 안 됨: $r" }
    $tracked = @(Invoke-AdkGit @('-C', $Root, 'ls-files', '--', $r))
    if ($tracked.Count -ne 0) { throw "STOP: 이미 Git 추적 중: $r" }
}

# .ai-dev-kit/local 아래가 Git status와 index에 보이지 않는지(작업 중·제외 규칙 변경 뒤 반복 확인)
function Assert-LocalHidden([string]$Root) {
    $ErrorActionPreference = 'Stop'
    $tracked = @(Invoke-AdkGit @('-C', $Root, 'ls-files', '--', '.ai-dev-kit/local'))
    $shown = @(Invoke-AdkGit @('-C', $Root, '-c', 'core.quotepath=false', 'status', '--porcelain=v1', '--untracked-files=all', '--', '.ai-dev-kit/local'))
    if ($tracked.Count -ne 0 -or $shown.Count -ne 0) { throw "STOP: 로컬 기록이 Git에 보임: $(@($tracked + $shown) -join '; ')" }
    'OK: .ai-dev-kit/local이 Git에 보이지 않음'
}

# 기본 위치의 로컬 제외 규칙(.ai-dev-kit/local/.gitignore)이 '*' 한 줄인지 확인한다.
# 이 규칙이 그대로면 루트 등 상위 .gitignore를 바꿔도 로컬 기록이 Git에 보이지 않는다(하위 규칙 우선).
# 제외 규칙(.gitignore)을 쓰기 전에 확인하는 사전 조건이다. 쓴 뒤 보이지 않는지 확인하는 것만으로는 부족하다.
function Assert-LocalRule([string]$Root) {
    $ErrorActionPreference = 'Stop'
    $p = Join-Path $Root '.ai-dev-kit\local\.gitignore'
    $r = Test-SafePath $Root '.ai-dev-kit\local\.gitignore'
    if ($r -ne 'OK') { throw "STOP: 로컬 제외 규칙 경로 안전($r)" }
    if ((Get-AdkIdentity $p) -eq 'ABSENT') { throw "STOP: .ai-dev-kit/local/.gitignore 없음(로컬 기록 보호 규칙 없음). 적용 전에 사용자가 이 파일을 '*' 한 줄로 직접 만들거나, 프로젝트 밖 승인된 백업 위치(`$backupBase)를 쓴다. 아무것도 만들지 않음" }
    $text = [Text.Encoding]::ASCII.GetString((Read-AdkFile $p).Bytes)
    if ($text -notmatch '^\*\r?\n?$') { throw "STOP: .ai-dev-kit/local/.gitignore가 '*' 한 줄이 아님(로컬 기록 보호를 확인할 수 없음, 대상 무변경)" }
    Assert-LocalHidden $Root
}

# 백업 사본 경로: <operation 폴더>\before|applied\<대상 상대 경로>.adkcopy
# 접미사 때문에 사본이 .gitignore·AGENTS.md 등으로 해석되지 않는다. 이미 있으면 멈춘다.
function Get-BackupPath([string]$Root, [string]$Bk, [string]$Kind, [string]$Relative) {
    $ErrorActionPreference = 'Stop'
    if ($Kind -notin 'before', 'applied') { throw "STOP: 백업 종류: $Kind" }
    $copyRel = "$Kind\$Relative.adkcopy"
    $r = Test-SafePath $Bk $copyRel
    if ($r -ne 'OK') { throw "STOP: 백업 경로 안전: $copyRel ($r)" }
    $p = Join-Path $Bk $copyRel
    if ($p.StartsWith($Root + '\', [StringComparison]::OrdinalIgnoreCase)) { Assert-LocalOnly $Root $p.Substring($Root.Length + 1) }
    if (Test-Path -LiteralPath $p) { throw "STOP: 이미 있는 사본 위치(덮어쓰지 않음): $copyRel" }
    [pscustomobject]@{ Path = $p; Ref = $copyRel }
}

# 정확한 지침 파일명만 찾는다. .git과 .ai-dev-kit\local(백업·기록)에는 들어가지 않고 링크 폴더는 알리기만 한다.
function Find-Guidance([string]$Root) {
    $ErrorActionPreference = 'Stop'
    $queue = New-Object System.Collections.Generic.Queue[string]
    $queue.Enqueue($Root)
    while ($queue.Count -gt 0) {
        $d = $queue.Dequeue()
        foreach ($f in Get-ChildItem -LiteralPath $d -Force -File -Filter 'AGENTS*.md') {
            if ($f.Name -cin 'AGENTS.md', 'AGENTS.override.md') { [pscustomobject]@{ Kind = 'FILE'; Rel = $f.FullName.Substring($Root.Length + 1) } }
        }
        foreach ($sub in Get-ChildItem -LiteralPath $d -Force -Directory) {
            $rel = $sub.FullName.Substring($Root.Length + 1)
            if ($sub.Attributes -band [IO.FileAttributes]::ReparsePoint) { [pscustomobject]@{ Kind = 'LINK'; Rel = $rel }; continue }
            if ($sub.Name -ieq '.git' -or $rel -ieq '.ai-dev-kit\local') { continue }
            $queue.Enqueue($sub.FullName)
        }
    }
}

# 폴더 아래 모든 파일(숨김 포함)의 상대 경로. 링크·junction을 만나면 멈춘다.
function Get-TreeFiles([string]$Dir) {
    $ErrorActionPreference = 'Stop'
    $queue = New-Object System.Collections.Generic.Queue[string]
    $queue.Enqueue($Dir)
    $found = New-Object System.Collections.Generic.List[string]
    while ($queue.Count -gt 0) {
        $d = $queue.Dequeue()
        foreach ($i in Get-ChildItem -LiteralPath $d -Force) {
            if ($i.Attributes -band [IO.FileAttributes]::ReparsePoint) { throw "STOP: 링크·junction·reparse point: $($i.FullName)" }
            if ($i.PSIsContainer) { $queue.Enqueue($i.FullName) } else { $found.Add($i.FullName.Substring($Dir.Length + 1)) }
        }
    }
    $arr = $found.ToArray()
    [Array]::Sort($arr, [StringComparer]::Ordinal)
    $arr
}

# SKILL.md front matter의 name. 확정할 수 없으면(형식·인코딩·따옴표 불일치) $null
function Get-SkillName([string]$Path) {
    $ErrorActionPreference = 'Stop'
    $bytes = (Read-AdkFile $Path).Bytes
    try { $text = (New-Object Text.UTF8Encoding($false, $true)).GetString($bytes) } catch { return $null }
    $lines = $text -split "\r?\n"
    if ($lines.Count -lt 3 -or $lines[0].TrimStart([char]0xFEFF) -ne '---') { return $null }
    $names = @()
    for ($i = 1; $i -lt $lines.Count -and $lines[$i] -ne '---'; $i++) {
        if ($lines[$i] -match '^name:\s*(.*?)\s*$') { $names += $Matches[1] }
    }
    if ($i -ge $lines.Count -or $names.Count -ne 1) { return $null }
    $v = $names[0]
    if ($v -match '^"(.*)"$' -or $v -match "^'(.*)'$") { $v = $Matches[1] }
    if ($v -notmatch '^[A-Za-z0-9][A-Za-z0-9._-]*$') { return $null }
    $v
}
