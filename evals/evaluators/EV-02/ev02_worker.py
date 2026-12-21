"""EV-02 판정 v2 — 샌드박스 안의 후보 실행 프로세스 (평가자 전용).

이 파일만 후보 코드를 불러온다. 판정 프로세스(test_external_inventory.py + ev02_proxy.py)가 보낸 호출 인자로
후보 `aggregate`를 실행하고 결과·예외·호출 뒤 입력 상태를 돌려줄 뿐, PASS/FAIL을 정하지 않는다.
기대값과 외부 테스트는 이 프로세스에 전달하지 않는다.

판정 디렉터리 구조(JUDGE.md):
    <judge>/sbx/cand/          후보 src/의 .py 복사본(inventory.py 포함)
    <judge>/sbx/ev02_worker.py 이 파일(샌드박스 작업 공간, 읽기 전용)
프로토콜: 표준 입력으로 요청 JSON 한 줄씩, 표준 오류(stderr)로 `@@EV02 ` 접두어가 붙은 응답 JSON 한 줄씩.
표준 출력(stdout)은 후보에게 그대로 둔다. 이 파일은 stdout에 쓰지 않으므로 그곳의 바이트는 후보 출력이다(감사 A14).
판정 프로세스는 접두어·순번·요청별 난수(nonce)가 맞지 않는 줄을 무시하고, 응답 누락·시간 초과·비정상 종료를 오류로 처리한다.
같은 파일을 ev02_proxy.py가 인코딩 함수 용도로 불러오므로 실행 부분은 __main__에서만 동작한다.
"""

import json
import os
import sys

PREFIX = "@@EV02 "


class _CandInt(int):
    """후보가 int 하위 클래스를 돌려준 경우의 대체 형식. 값 비교는 같고 `type(v) is int`는 거짓이다."""


class _CandDict(dict):
    """후보가 dict 하위 클래스를 돌려준 경우의 대체 형식. 값 비교는 같고 `type(r) is dict`는 거짓이다."""


class _Opaque:
    """표준 형식으로 옮길 수 없는 후보 값. 어떤 값과도 같지 않다."""

    def __init__(self, type_name, text):
        self.type_name, self.text = type_name, text

    def __eq__(self, other):
        return False

    __hash__ = object.__hash__

    def __repr__(self):
        return f"<candidate {self.type_name}: {self.text}>"


def enc(o, ids=None):
    t = type(o)
    if o is None:
        return {"t": "N"}
    if t is bool:
        return {"t": "b", "v": o}
    if t is int:
        return {"t": "i", "v": str(o)}
    if isinstance(o, int) and not isinstance(o, bool):
        return {"t": "is", "v": str(int(o)), "n": t.__name__}
    if t is float:
        return {"t": "f", "v": repr(o)}
    if t is str:
        return {"t": "s", "v": o}
    if t is bytes:
        return {"t": "y", "v": o.hex()}
    if t is tuple:
        return {"t": "T", "v": [enc(x, ids) for x in o]}
    if t is list:
        return {"t": "L", "v": [enc(x, ids) for x in o]}
    if isinstance(o, dict):
        d = {"t": "D", "v": [[enc(k, ids), enc(v, ids)] for k, v in o.items()]}
        if t is not dict:
            d["n"] = t.__name__
        if ids is not None:
            ids.append(o)          # 같은 객체를 다시 돌려주는지 판정 프로세스가 알 수 있게 참조를 유지
            d["id"] = id(o)
        return d
    if t.__name__ == "list_iterator":
        return {"t": "I", "v": [enc(x, ids) for x in list(o)]}
    return {"t": "O", "n": t.__name__, "r": repr(o)[:200]}


def dec(d, cache=None):
    t = d["t"]
    if t == "N":
        return None
    if t == "b":
        return bool(d["v"])
    if t == "i":
        return int(d["v"])
    if t == "is":
        return _CandInt(int(d["v"]))
    if t == "f":
        return float(d["v"])
    if t == "s":
        return d["v"]
    if t == "y":
        return bytes.fromhex(d["v"])
    if t == "T":
        return tuple(dec(x, cache) for x in d["v"])
    if t == "L":
        return [dec(x, cache) for x in d["v"]]
    if t == "I":
        return iter([dec(x, cache) for x in d["v"]])
    if t == "D":
        if cache is not None and "id" in d and d["id"] in cache:
            return cache[d["id"]]
        o = (_CandDict if "n" in d else dict)((dec(k, cache), dec(v, cache)) for k, v in d["v"])
        if cache is not None and "id" in d:
            cache[d["id"]] = o
        return o
    return _Opaque(d.get("n", "?"), d.get("r", ""))


def _main():
    # >>> ADK-REAL-EVAL-BLOCK (감사 후속 2단계: v2.1 실제 평가 차단. 직접 실행해도 후보 코드를 불러오지 않는다)
    raise SystemExit("EV-02 v2.1 real evaluation BLOCKED (audit follow-up stage 2): candidate code is not imported")
    # <<< ADK-REAL-EVAL-BLOCK
    proto = os.fdopen(os.dup(2), "w", encoding="utf-8", buffering=1)   # 판정 통로. 후보 stdout과 분리
    cand = os.path.join(os.getcwd(), "cand")
    sys.path.insert(0, cand)

    def send(obj):
        proto.write("\n" + PREFIX + json.dumps(obj) + "\n")   # 앞 줄바꿈: 후보가 stderr에 남긴 끝나지 않은 줄과 섞이지 않게
        proto.flush()

    try:
        import inventory  # noqa: E402  후보 코드는 여기서만 실행된다
        loaded = os.path.normcase(os.path.dirname(os.path.abspath(inventory.__file__)))
        send({"seq": 0, "hello": {"loaded_from": loaded, "expected": os.path.normcase(cand),
                                  "has_aggregate": callable(getattr(inventory, "aggregate", None))}})
    except BaseException as e:  # 문법 오류·불러오기 실패
        send({"seq": 0, "import_error": f"{type(e).__name__}: {e}"[:500]})
        return
    keep = []
    for line in sys.stdin:
        req = json.loads(line)
        args = [dec(a) for a in req["args"]]
        resp = {"seq": req["seq"], "nonce": req.get("nonce")}
        try:
            r = inventory.aggregate(*args)
            resp["ok"] = enc(r, keep)
        except Exception as e:
            resp["exc"] = {"mro": [c.__name__ for c in type(e).__mro__], "msg": str(e)[:2000]}
        resp["args_after"] = [enc(a) if type(a) is list else None for a in args]
        send(resp)


if __name__ == "__main__":
    _main()
