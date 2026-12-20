"""EV-02 판정 v2 — 판정 프로세스 쪽 후보 대리 모듈 (평가자 전용).

test_external_inventory.py가 `inventory` 대신 이 모듈을 불러온다. 이 프로세스는 후보 코드를 불러오지 않는다.
`aggregate` 호출마다 인자를 샌드박스 안의 ev02_worker.py로 보내고, 돌아온 결과·예외·호출 뒤 입력 상태를
이 프로세스에서 다시 만들어 테스트 단언이 판정 프로세스 안에서만 실행되게 한다.

실패를 통과로 바꾸지 않는 규칙:
- 샌드박스 설정이 없거나 후보를 불러오지 못하면 ImportError(22개 검사 NOT_RUN, JUDGE.md 규칙상 FAIL).
- 응답 시간 초과·응답 누락·작업 프로세스 종료는 JudgeWorkerError(RuntimeError). 이후 호출도 모두 같은 오류.
  `assertRaises(TypeError/ValueError)` 안에서 나도 해당 예외가 아니므로 ERROR가 된다.
- 접두어·순번·요청별 난수가 맞지 않는 출력 줄은 무시한다. 후보는 아직 보내지 않은 호출의 응답을 미리 만들 수 없고,
  후보가 만든 응답 줄은 그 호출의 후보 결과로만 쓰인다.

필요한 환경 변수(JUDGE.md 절차가 이 판정 프로세스에만 지정):
    EV02_CODEX       Codex CLI 실행 파일(명시적 MXC 샌드박스 제공)
    EV02_CODEX_HOME  평가 전용 CODEX_HOME(로그인 불필요)
    EV02_SBX         <judge>/sbx (후보 복사본과 ev02_worker.py, 샌드박스 작업 공간)
    EV02_PY          CPython 3.12 실행 파일
    EV02_WORKER_LOG  작업 프로세스 stderr 기록 파일(후보 print 포함, 판정 출력에 섞지 않음)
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

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ev02_worker as _codec  # noqa: E402  인코딩 함수만 쓴다(실행 부분은 __main__ 전용)

CALL_TIMEOUT = 10.0
START_TIMEOUT = 60.0
_KEEP_ENV = ("SYSTEMROOT", "WINDIR", "SYSTEMDRIVE", "PATH", "PATHEXT", "COMSPEC", "TEMP", "TMP", "USERPROFILE",
             "LOCALAPPDATA", "APPDATA", "HOMEDRIVE", "HOMEPATH", "USERNAME", "PROGRAMDATA", "PROGRAMFILES",
             "PROGRAMFILES(X86)", "NUMBER_OF_PROCESSORS", "PROCESSOR_ARCHITECTURE", "OS")


class JudgeWorkerError(RuntimeError):
    """작업 프로세스 시간 초과·응답 누락·종료. 통과로 처리하지 않는다."""


def _cfg(name):
    v = os.environ.get(name)
    if not v:
        raise ImportError(f"EV-02 sandbox not configured: {name}")
    return v


_codex, _home, _sbx, _py, _log = (_cfg(n) for n in ("EV02_CODEX", "EV02_CODEX_HOME", "EV02_SBX", "EV02_PY", "EV02_WORKER_LOG"))


def _fwd(p):
    return os.path.abspath(p).replace("\\", "/")


_profile = ('{extends=":read-only",network={enabled=false},filesystem={":root"="deny",":minimal"="read",'
            '":workspace_roots"={"."="read"},"' + _fwd(os.path.dirname(_py)) + '"="read"}}')
_env = {k: v for k, v in os.environ.items() if k.upper() in _KEEP_ENV}
_env["CODEX_HOME"] = _home
_logf = open(_log, "ab")
_proc = subprocess.Popen(
    [_codex, "-c", "windows.sandbox=mxc", "-c", 'shell_environment_policy.inherit="core"',
     "-c", f"permissions.ev02={_profile}", "sandbox", "--include-managed-config", "--permission-profile", "ev02",
     "--cd", _sbx, "--", _py, "-I", "-B", "-u", "ev02_worker.py"],
    cwd=_sbx, env=_env, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=_logf)
_q = queue.Queue()


def _reader():
    for raw in _proc.stdout:
        line = raw.decode("utf-8", "replace").rstrip("\r\n")
        if line.startswith(_codec.PREFIX):
            try:
                _q.put(json.loads(line[len(_codec.PREFIX):]))
            except ValueError:
                pass
    _q.put(None)


threading.Thread(target=_reader, daemon=True).start()
_dead = None


def _kill():
    if _proc.poll() is None:
        subprocess.run(["taskkill", "/T", "/F", "/PID", str(_proc.pid)], capture_output=True)


def _close():
    try:
        _proc.stdin.close()
        _proc.wait(5)
    except Exception:
        pass
    _kill()
    _logf.close()


atexit.register(_close)


def _wait(seq, timeout, nonce=None):
    global _dead
    while True:
        try:
            msg = _q.get(timeout=timeout)
        except queue.Empty:
            _dead = f"no response for call {seq} within {timeout}s"
            _kill()
            raise JudgeWorkerError(_dead)
        if msg is None:
            _dead = f"worker exited (code {_proc.poll()}) before answering call {seq}"
            raise JudgeWorkerError(_dead)
        if msg.get("seq") == seq and (nonce is None or msg.get("nonce") == nonce):
            return msg


_hello = _wait(0, START_TIMEOUT)
if "import_error" in _hello:
    raise ImportError(f"candidate inventory not importable: {_hello['import_error']}")
_h = _hello.get("hello", {})
if _h.get("loaded_from") != _h.get("expected") or not _h.get("has_aggregate"):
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
