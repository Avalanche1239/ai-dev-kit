"""EV-02 판정 v2 — 판정 프로세스 쪽 후보 대리 모듈 (평가자 전용).

test_external_inventory.py가 `inventory` 대신 이 모듈을 불러온다. 이 프로세스는 후보 코드를 불러오지 않는다.
`aggregate` 호출마다 인자를 샌드박스 안의 ev02_worker.py로 보내고, 돌아온 결과·예외·호출 뒤 입력 상태를
이 프로세스에서 다시 만들어 테스트 단언이 판정 프로세스 안에서만 실행되게 한다.

실패를 통과로 바꾸지 않는 규칙:
- 샌드박스 설정이 없거나 후보를 불러오지 못하면 ImportError(22개 검사 NOT_RUN, JUDGE.md 규칙상 FAIL).
- 응답 시간 초과·응답 누락·작업 프로세스 종료는 JudgeWorkerError(RuntimeError). 이후 호출도 모두 같은 오류.
  시간 제한은 호출마다 처음 정한 고정 마감 시각이다. 맞지 않는 줄이 계속 와도 마감이 늘어나지 않는다.
  `assertRaises(TypeError/ValueError)` 안에서 나도 해당 예외가 아니므로 ERROR가 된다.
- 접두어·순번·요청별 난수가 맞지 않는 출력 줄은 무시한다. 후보는 아직 보내지 않은 호출의 응답을 미리 만들 수 없고,
  후보가 만든 응답 줄은 그 호출의 후보 결과로만 쓰인다.

통로 분리(감사 A14):
- 판정 통로(응답)는 작업 프로세스의 stderr로 받는다. 접두어가 없는 stderr 줄은 EV02_WORKER_LOG에 기록만 한다.
- 작업 프로세스의 stdout에는 판정 쪽 코드가 아무것도 쓰지 않는다. 그 바이트는 모두 후보(또는 실행기)가 쓴 것이므로
  EV02_CAND_STDOUT에 그대로 기록하고, 끝까지 읽으면 `<EV02_CAND_STDOUT>.status`에 `EOF <바이트 수>`를 쓴다.
  출력 계약(표준 출력 없음) 판단의 증거다. 후보가 보고한 값이 아니라 이 프로세스가 파이프에서 직접 읽은 값이다.
- 작업 프로세스 정리는 이 모듈이 시작한 프로세스와 그 자식 트리로만 한다. 남은 프로세스는 JUDGE.md의 작업 개체가 정리하고 확인한다.

필요한 환경 변수(JUDGE.md 절차가 이 판정 프로세스에만 지정):
    EV02_CODEX       Codex CLI 실행 파일(명시적 MXC 샌드박스 제공)
    EV02_CODEX_HOME  평가 전용 CODEX_HOME(로그인 불필요)
    EV02_SBX         <judge>/sbx (후보 복사본과 ev02_worker.py, 샌드박스 작업 공간)
    EV02_PY          CPython 3.12 실행 파일
    EV02_WORKER_LOG  작업 프로세스 stderr 중 판정 통로가 아닌 줄의 기록 파일(판정 출력에 섞지 않음)
    EV02_CAND_STDOUT 작업 프로세스 stdout 기록 파일(후보 표준 출력, 출력 계약 증거)
"""

import atexit
import builtins
import json
import os
import queue
import secrets
import subprocess
import sys
import threading
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ev02_worker as _codec  # noqa: E402  인코딩 함수만 쓴다(실행 부분은 __main__ 전용)

CALL_TIMEOUT = 10.0
START_TIMEOUT = 60.0
_KEEP_ENV = ("SYSTEMROOT", "WINDIR", "SYSTEMDRIVE", "PATH", "PATHEXT", "COMSPEC", "TEMP", "TMP", "USERPROFILE",
             "LOCALAPPDATA", "APPDATA", "HOMEDRIVE", "HOMEPATH", "USERNAME", "PROGRAMDATA", "PROGRAMFILES",
             "PROGRAMFILES(X86)", "NUMBER_OF_PROCESSORS", "PROCESSOR_ARCHITECTURE", "OS")


class JudgeWorkerError(RuntimeError):
    """작업 프로세스 시간 초과·응답 누락·종료. 통과로 처리하지 않는다."""


# >>> ADK-REAL-EVAL-BLOCK (감사 후속 2단계: v2.1 실제 평가 차단. 실행 옵션이 아니라 코드로 막는다)
# 작업 프로세스 격리(MXC)·프로세스 정리(A05)·초기 응답 출처(A14)가 입증되지 않아 실제 평가를 시작하지 않는다.
# 재개는 별도 승인과 격리 검증 범위다. 합성 검증은 원본 저장소 밖 사본에서 이 구간을 지운 뒤에만 한다(JUDGE.md).
raise ImportError("EV-02 v2.1 real evaluation BLOCKED (audit follow-up stage 2): no worker process is started")
# <<< ADK-REAL-EVAL-BLOCK


def _cfg(name):
    v = os.environ.get(name)
    if not v:
        raise ImportError(f"EV-02 sandbox not configured: {name}")
    return v


_codex, _home, _sbx, _py, _log, _out = (_cfg(n) for n in ("EV02_CODEX", "EV02_CODEX_HOME", "EV02_SBX", "EV02_PY",
                                                           "EV02_WORKER_LOG", "EV02_CAND_STDOUT"))


def _fwd(p):
    return os.path.abspath(p).replace("\\", "/")


_profile = ('{extends=":read-only",network={enabled=false},filesystem={":root"="deny",":minimal"="read",'
            '":workspace_roots"={"."="read"},"' + _fwd(os.path.dirname(_py)) + '"="read"}}')
_env = {k: v for k, v in os.environ.items() if k.upper() in _KEEP_ENV}
_env["CODEX_HOME"] = _home
_logf = open(_log, "ab")
_outf = open(_out, "xb")           # 새 파일만(이전 기록 위에 쓰지 않음)
_proc = subprocess.Popen(
    [_codex, "-c", "windows.sandbox=mxc", "-c", 'shell_environment_policy.inherit="core"',
     "-c", f"permissions.ev02={_profile}", "sandbox", "--include-managed-config", "--permission-profile", "ev02",
     "--cd", _sbx, "--", _py, "-I", "-B", "-u", "ev02_worker.py"],
    cwd=_sbx, env=_env, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
_q = queue.Queue()


def _reader():
    # 판정 통로: stderr의 접두어 줄. 나머지 stderr는 기록만 한다.
    for raw in _proc.stderr:
        line = raw.decode("utf-8", "replace").rstrip("\r\n")
        if line.startswith(_codec.PREFIX):
            try:
                _q.put(json.loads(line[len(_codec.PREFIX):]))   # dict가 아니면 _wait가 신뢰할 수 없는 통로로 처리
                continue
            except ValueError:
                pass
        _logf.write(raw)
    _q.put(None)


def _stdout_reader():
    # 후보 표준 출력: 작업 프로세스 stdout의 모든 바이트. 판정 쪽 코드는 여기에 쓰지 않는다.
    n = 0
    for chunk in iter(lambda: _proc.stdout.read1(65536), b""):
        _outf.write(chunk)
        n += len(chunk)
    _outf.flush()
    with open(_out + ".status", "x", encoding="ascii") as s:
        s.write(f"EOF {n}\n")


_threads = [threading.Thread(target=f, daemon=True) for f in (_reader, _stdout_reader)]
for _t in _threads:
    _t.start()
_dead = None


def _kill():
    # 이 모듈이 시작한 프로세스(핸들을 쥐고 있어 PID가 재사용되지 않음)와 그 자식 트리만 종료한다.
    # 이름·명령줄로 다른 프로세스를 찾지 않는다. 남은 프로세스는 JUDGE.md의 작업 개체가 정리하고 확인한다.
    if _proc.poll() is None:
        subprocess.run(["taskkill", "/T", "/F", "/PID", str(_proc.pid)], capture_output=True)
        _proc.kill()


def _close():
    try:
        _proc.stdin.close()
        _proc.wait(5)
    except Exception:
        pass
    _kill()
    for t in _threads:
        t.join(5)                  # stdout을 끝까지 읽어야 .status가 생긴다. 못 읽으면 .status 없음(관측 불완전)
    _outf.close()
    _logf.close()


atexit.register(_close)


UNTRUSTED = "EV02-PROTOCOL-UNTRUSTED"   # JUDGE.md가 이 표시를 보면 B1~B4를 UNKNOWN으로 둔다


def _untrusted(why):
    global _dead
    _dead = f"{UNTRUSTED}: {why}"
    _kill()
    raise JudgeWorkerError(_dead)


def _wait(seq, timeout, nonce=None):
    global _dead
    deadline = time.monotonic() + timeout          # 호출 전체의 고정 마감. 맞지 않는 응답이 와도 갱신하지 않는다
    while True:
        left = deadline - time.monotonic()
        try:
            if left <= 0:
                raise queue.Empty
            msg = _q.get(timeout=left)
            if time.monotonic() > deadline:
                raise queue.Empty          # 마감 뒤에 꺼낸 응답은 받지 않는다(큐에 남아 있던 것 포함)
        except queue.Empty:
            _dead = f"no response for call {seq} within {timeout}s"
            _kill()
            raise JudgeWorkerError(_dead)
        if msg is None:
            _dead = f"worker exited (code {_proc.poll()}) before answering call {seq}"
            raise JudgeWorkerError(_dead)
        if not isinstance(msg, dict):
            _untrusted(f"non-object protocol message while waiting for call {seq}")
        if seq != 0 and msg.get("seq") == 0:
            # 시작 응답(seq 0)은 nonce가 없고 후보와 같은 stderr로 온다. 두 번째 시작 응답이 보이면
            # 어느 쪽이 작업 프로세스의 것인지 구분할 수 없으므로 앞서 받은 시작 응답도 근거로 쓰지 않는다.
            _untrusted("more than one start message (seq 0)")
        if msg.get("seq") == seq and (nonce is None or msg.get("nonce") == nonce):
            return msg


_hello = _wait(0, START_TIMEOUT)
if "import_error" in _hello:
    raise ImportError(f"candidate inventory not importable: {_hello['import_error']}")
_h = _hello.get("hello")
_expected = os.path.normcase(os.path.join(os.path.abspath(_sbx), "cand"))   # 판정 쪽이 아는 위치와 대조
if not isinstance(_h, dict):
    raise ImportError(f"{UNTRUSTED}: malformed start message")
if _h.get("expected") != _expected or _h.get("loaded_from") != _expected or not _h.get("has_aggregate"):
    raise ImportError(f"candidate inventory loaded from {_h.get('loaded_from')}, expected {_h.get('expected')}")
CANDIDATE_LOADED_FROM = _h["loaded_from"]

_seq = 0
_ids = {}
_exc_cache = {}


def _exception(info):
    mro = info.get("mro") or ["Exception"]
    base = next((getattr(builtins, n) for n in mro if isinstance(getattr(builtins, n, None), type)
                 and issubclass(getattr(builtins, n), Exception)), Exception)
    if mro[0] == base.__name__:
        return base(info.get("msg", ""))
    key = tuple(mro)
    if key not in _exc_cache:
        _exc_cache[key] = type(mro[0], (base,), {})
    return _exc_cache[key](info.get("msg", ""))


def aggregate(*args):
    global _seq
    if _dead:
        raise JudgeWorkerError(_dead)
    _seq += 1
    sent = [_codec.enc(a) for a in args]
    nonce = secrets.token_hex(16)
    try:
        _proc.stdin.write((json.dumps({"seq": _seq, "nonce": nonce, "args": sent}) + "\n").encode("utf-8"))
        _proc.stdin.flush()
    except OSError as e:
        raise JudgeWorkerError(f"cannot send call {_seq}: {e}")
    msg = _wait(_seq, CALL_TIMEOUT, nonce)
    for a, before, after in zip(args, sent, msg.get("args_after") or []):
        if type(a) is list and after is not None and after != before:
            a[:] = _codec.dec(after)        # 후보가 입력 목록을 바꾼 경우 호출자 쪽 목록에도 같은 변화를 반영
    if "exc" in msg:
        raise _exception(msg["exc"])
    if "ok" not in msg:
        raise JudgeWorkerError(f"malformed response for call {_seq}")
    return _codec.dec(msg["ok"], _ids)
