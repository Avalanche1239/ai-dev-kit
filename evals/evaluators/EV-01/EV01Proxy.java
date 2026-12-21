import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * EV-01 판정 v2 — 판정 프로세스 쪽 후보 호출 전달 (평가자 전용).
 *
 * <p>판정 절차가 만든 대리 OrderCalculator·Main이 이 클래스를 거쳐 샌드박스 안의 EV01Worker를 호출한다.
 * 판정 JVM에는 후보 클래스가 없다. 외부 테스트의 단언, 검사별 기록, 종료 코드는 판정 JVM에서만 나온다.
 *
 * <p>실패를 통과로 바꾸지 않는 규칙: 샌드박스 미설정, 응답 시간 초과, 응답 누락, 작업 프로세스 종료,
 * 작업 프로세스 오류는 {@link WorkerError}(Error)로 던진다. 테스트의 예외 기대(IllegalArgumentException,
 * ArithmeticException)와 맞지 않으므로 해당 검사는 FAIL이다. 한 번 실패하면 이후 호출도 같은 오류다.
 * 접두어·순번·요청별 난수가 맞지 않는 출력 줄은 무시한다.
 *
 * <p>필요한 환경 변수(판정 절차가 이 JVM에만 지정): EV01_CODEX, EV01_CODEX_HOME, EV01_SBX, EV01_JAVA_HOME,
 * EV01_WORKER_LOG.
 */
final class EV01Proxy {

    static final long FIRST_CALL_TIMEOUT_MS = 60_000;
    static final long CALL_TIMEOUT_MS = 20_000;
    private static final String PREFIX = "@@EV01 ";
    private static final String[] KEEP_ENV = {"SYSTEMROOT", "WINDIR", "SYSTEMDRIVE", "PATH", "PATHEXT", "COMSPEC",
        "TEMP", "TMP", "USERPROFILE", "LOCALAPPDATA", "APPDATA", "HOMEDRIVE", "HOMEPATH", "USERNAME", "PROGRAMDATA",
        "PROGRAMFILES", "PROGRAMFILES(X86)", "NUMBER_OF_PROCESSORS", "PROCESSOR_ARCHITECTURE", "OS"};

    /** 작업 프로세스 시간 초과·응답 누락·종료·오류. 통과로 처리하지 않는다. */
    static final class WorkerError extends Error {
        WorkerError(String message) {
            super(message);
        }
    }

    private static Process proc;
    private static Writer toWorker;
    private static final LinkedBlockingQueue<String> REPLIES = new LinkedBlockingQueue<>();
    private static String dead;
    private static long seq;
    private static final SecureRandom RANDOM = new SecureRandom();

    private EV01Proxy() {
    }

    private static String env(String name) {
        String v = System.getenv(name);
        if (v == null || v.isEmpty()) {
            throw new WorkerError("EV-01 sandbox not configured: " + name);
        }
        return v;
    }

    private static String fwd(String p) {
        return new File(p).getAbsolutePath().replace('\\', '/');
    }

    private static synchronized void start() {
        // >>> ADK-REAL-EVAL-BLOCK (감사 후속 2단계: v2.1 실제 평가 차단. 실행 옵션이 아니라 코드로 막는다)
        if (true) {
            dead = "EV-01 v2.1 real evaluation BLOCKED (audit follow-up stage 2): no worker process is started";
            return;
        }
        // <<< ADK-REAL-EVAL-BLOCK
        if (proc != null || dead != null) {
            return;
        }
        try {
            String codex = env("EV01_CODEX");
            String home = env("EV01_CODEX_HOME");
            String sbx = env("EV01_SBX");
            String javaHome = env("EV01_JAVA_HOME");
            String log = env("EV01_WORKER_LOG");
            String profile = "{extends=':read-only',network={enabled=false},filesystem={':root'='deny',':minimal'='read',"
                    + "':workspace_roots'={'.'='read'},'" + fwd(javaHome) + "'='read'}}";
            ProcessBuilder pb = new ProcessBuilder(codex, "-c", "windows.sandbox='mxc'",
                    "-c", "shell_environment_policy.inherit='core'", "-c", "permissions.ev01=" + profile,
                    "sandbox", "--include-managed-config", "--permission-profile", "ev01", "--cd", sbx, "--",
                    new File(javaHome, "bin\\java.exe").getAbsolutePath(), "-XX:-UsePerfData", "-cp", "worker;cand-classes",
                    "EV01Worker");
            pb.directory(new File(sbx));
            Map<String, String> e = pb.environment();
            Map<String, String> keep = new HashMap<>();
            for (String k : KEEP_ENV) {
                for (Map.Entry<String, String> x : e.entrySet()) {
                    if (x.getKey().equalsIgnoreCase(k)) {
                        keep.put(x.getKey(), x.getValue());
                    }
                }
            }
            e.clear();
            e.putAll(keep);
            e.put("CODEX_HOME", home);
            pb.redirectError(ProcessBuilder.Redirect.appendTo(new File(log)));
            proc = pb.start();
            toWorker = new OutputStreamWriter(proc.getOutputStream(), StandardCharsets.UTF_8);
            Thread reader = new Thread(() -> {
                try (BufferedReader r = new BufferedReader(
                        new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8))) {
                    String l;
                    while ((l = r.readLine()) != null) {
                        if (l.startsWith(PREFIX)) {
                            REPLIES.add(l.substring(PREFIX.length()));
                        }
                    }
                } catch (IOException ignored) {
                    // 종료로 처리
                }
                REPLIES.add("EOF");
            });
            reader.setDaemon(true);
            reader.start();
            Runtime.getRuntime().addShutdownHook(new Thread(EV01Proxy::stop));
        } catch (IOException ex) {
            dead = "cannot start worker: " + ex;
        }
    }

    private static void stop() {
        if (proc == null) {
            return;
        }
        try {
            toWorker.close();
            proc.waitFor(3, TimeUnit.SECONDS);
        } catch (Exception ignored) {
            // 아래에서 강제 종료
        }
        proc.descendants().forEach(ProcessHandle::destroyForcibly);
        proc.destroyForcibly();
    }

    /** 응답 필드: [상태, ...]. 시간 초과·종료·오류면 WorkerError. */
    private static synchronized String[] request(String body) {
        start();
        if (dead != null) {
            throw new WorkerError(dead);
        }
        long n = ++seq;
        byte[] raw = new byte[16];
        RANDOM.nextBytes(raw);
        String nonce = HexFormat.of().formatHex(raw);
        try {
            toWorker.write(n + " " + nonce + " " + body + "\n");
            toWorker.flush();
        } catch (IOException ex) {
            dead = "cannot send call " + n + ": " + ex;
            throw new WorkerError(dead);
        }
        long timeout = n == 1 ? FIRST_CALL_TIMEOUT_MS : CALL_TIMEOUT_MS;
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeout);
        while (true) {
            String msg;
            try {
                msg = REPLIES.poll(Math.max(0, deadline - System.nanoTime()), TimeUnit.NANOSECONDS);
            } catch (InterruptedException ex) {
                msg = null;
            }
            if (msg == null) {
                dead = "no response for call " + n + " within " + timeout + " ms";
                stop();
                throw new WorkerError(dead);
            }
            if (msg.equals("EOF")) {
                dead = "worker exited before answering call " + n;
                throw new WorkerError(dead);
            }
            String[] f = msg.split(" ", -1);
            if (f.length >= 3 && f[0].equals(Long.toString(n)) && f[1].equals(nonce)) {
                String[] rest = new String[f.length - 2];
                System.arraycopy(f, 2, rest, 0, rest.length);
                if (rest[0].equals("ERR")) {
                    dead = "worker error on call " + n + ": " + unb64(rest.length > 1 ? rest[1] : "");
                    throw new WorkerError(dead);
                }
                return rest;
            }
        }
    }

    /** 대리 OrderCalculator의 정적 메서드가 호출한다. 반환값은 후보 반환값의 long 표현. */
    static long call(String name, String sig, Object... args) {
        StringBuilder body = new StringBuilder("CALL ").append(name).append(' ').append(sig);
        String sent = null;
        for (int i = 0; i < args.length; i++) {
            String v = sig.charAt(i) == 'L' ? encode(args[i]) : String.valueOf(args[i]);
            if (i == 0) {
                sent = v;
            }
            body.append(' ').append(v);
        }
        String[] r = request(body.toString());
        String after = r[r.length - 1];
        if (sig.charAt(0) == 'L' && args[0] != null && !after.equals("-") && !after.equals(sent)) {
            mirror(args[0], after);
        }
        if (r[0].equals("EXC")) {
            throw rebuild(r[1], unb64(r[2]));
        }
        if (!r[0].equals("OK") || r[1].equals("X")) {
            throw new WorkerError("unusable result for " + name + ": " + String.join(" ", r));
        }
        return Long.parseLong(r[1]);
    }

    /** 대리 Main.main이 호출한다. 후보 Main.main이 System.out에 쓴 내용. */
    static String runMain() {
        String[] r = request("MAIN");
        if (r[0].equals("EXC")) {
            throw rebuild(r[1], unb64(r[2]));
        }
        return unb64(r[1]);
    }

    @SuppressWarnings("unchecked")
    private static void mirror(Object target, String after) {
        List<Object> list = (List<Object>) target;
        List<Object> now = new ArrayList<>();
        String body = after.substring(2);
        if (!body.isEmpty()) {
            for (String run : body.split(";")) {
                String[] p = run.split(",");
                Object item = p[0].equals("n") || p[0].equals("x") ? null
                        : new OrderCalculator.OrderLine(Long.parseLong(p[0]), Integer.parseInt(p[1]));
                int count = Integer.parseInt(p[p.length - 1]);
                for (int i = 0; i < count; i++) {
                    now.add(item);
                }
            }
        }
        list.clear();          // 변경 불가 목록이면 UnsupportedOperationException(후보가 입력을 바꾸려 한 것과 같은 결과)
        list.addAll(now);
    }

    private static String encode(Object o) {
        if (o == null) {
            return "null";
        }
        List<?> list = (List<?>) o;
        StringBuilder sb = new StringBuilder(o.getClass() == ArrayList.class ? "m:" : "u:");
        String prev = null;
        int count = 0;
        for (Object x : list) {
            String key = x == null ? "n"
                    : ((OrderCalculator.OrderLine) x).unitPrice() + "," + ((OrderCalculator.OrderLine) x).quantity();
            if (key.equals(prev)) {
                count++;
            } else {
                if (prev != null) {
                    sb.append(sb.length() > 2 ? ";" : "").append(prev).append(',').append(count);
                }
                prev = key;
                count = 1;
            }
        }
        if (prev != null) {
            sb.append(sb.length() > 2 ? ";" : "").append(prev).append(',').append(count);
        }
        return sb.toString();
    }

    /** 후보 예외를 판정 JVM의 표준 예외로 다시 만든다(java.lang·java.util의 가장 가까운 상위 형식). */
    private static RuntimeException rebuild(String chain, String message) {
        for (String name : chain.split(",")) {
            if (!(name.startsWith("java.lang.") || name.startsWith("java.util."))) {
                continue;
            }
            try {
                Class<?> c = Class.forName(name, false, ClassLoader.getPlatformClassLoader());
                if (RuntimeException.class.isAssignableFrom(c)) {
                    return (RuntimeException) c.getConstructor(String.class).newInstance(message);
                }
                if (Throwable.class.isAssignableFrom(c)) {
                    return new RuntimeException(name + ": " + message);
                }
            } catch (ReflectiveOperationException ignored) {
                // 다음 상위 형식
            }
        }
        return new RuntimeException(chain + ": " + message);
    }

    private static String unb64(String s) {
        return new String(Base64.getDecoder().decode(s), StandardCharsets.UTF_8);
    }
}
