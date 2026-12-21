import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

/**
 * EV-01 판정 v2 — 샌드박스 안의 후보 실행 프로세스 (평가자 전용).
 *
 * <p>이 클래스만 후보 코드(OrderCalculator, Main)를 실행한다. 판정 프로세스의 EV01Proxy가 보낸 호출을
 * 후보 메서드로 실행하고 결과·예외·호출 뒤 입력 목록 상태만 돌려준다. PASS/FAIL은 정하지 않으며
 * 외부 테스트와 기대값은 이 프로세스에 전달되지 않는다.
 *
 * <p>요청 한 줄: {@code <seq> <nonce> CALL <method> <sig> <args...>} 또는 {@code <seq> <nonce> MAIN}.
 * sig는 매개변수 형식(L=List, I=int, J=long). 응답 한 줄: {@code @@EV01 <seq> <nonce> OK <value> <after>},
 * {@code @@EV01 <seq> <nonce> EXC <class chain> <base64 message> <after>}, {@code ... ERR <base64 reason>}.
 * 목록 인코딩은 EV01Proxy와 같다. 후보의 System.out은 stderr로 보낸다.
 */
public final class EV01Worker {

    private EV01Worker() {
    }

    /** 입력 목록을 만들다가 후보 OrderLine 생성자가 던진 예외(후보 동작으로 보고). */
    private static final class CandidateFailure extends Exception {
        CandidateFailure(Throwable cause) {
            super(cause);
        }
    }

    public static void main(String[] args) throws Exception {
        // >>> ADK-REAL-EVAL-BLOCK (감사 후속 2단계: v2.1 실제 평가 차단. 직접 실행해도 후보 클래스를 부르지 않는다)
        if (true) {
            throw new IllegalStateException("EV-01 v2.1 real evaluation BLOCKED (audit follow-up stage 2)");
        }
        // <<< ADK-REAL-EVAL-BLOCK
        PrintStream proto = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        System.setOut(System.err);
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String line;
        while ((line = in.readLine()) != null) {
            String[] f = line.split(" ", -1);
            String head = "@@EV01 " + f[0] + " " + f[1] + " ";
            String reply;
            try {
                reply = head + handle(f);
            } catch (Throwable t) {
                reply = head + "ERR " + b64(t.toString());
            }
            proto.println(reply);
        }
    }

    private static String handle(String[] f) throws Exception {
        if (f[2].equals("MAIN")) {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            PrintStream saved = System.out;
            System.setOut(new PrintStream(buf, true, StandardCharsets.UTF_8));
            Throwable thrown = null;
            try {
                Class.forName("Main").getMethod("main", String[].class).invoke(null, (Object) new String[0]);
            } catch (InvocationTargetException e) {
                thrown = e.getCause();
            } finally {
                System.out.flush();
                System.setOut(saved);
            }
            if (thrown != null) {
                return exc(thrown, "-");
            }
            return "OK " + b64(buf.toString(StandardCharsets.UTF_8)) + " -";
        }
        String name = f[3];
        String sig = f[4];
        Class<?>[] types = new Class<?>[sig.length()];
        Object[] values = new Object[sig.length()];
        try {
            for (int i = 0; i < sig.length(); i++) {
                String v = f[5 + i];
            switch (sig.charAt(i)) {
                case 'L' -> { types[i] = List.class; values[i] = decode(v); }
                case 'I' -> { types[i] = int.class; values[i] = Integer.parseInt(v); }
                case 'J' -> { types[i] = long.class; values[i] = Long.parseLong(v); }
                default -> throw new IllegalStateException("bad sig " + sig);
                }
            }
        } catch (CandidateFailure e) {
            return exc(e.getCause(), "-");
        }
        Method m = Class.forName("OrderCalculator").getDeclaredMethod(name, types);
        m.setAccessible(true);
        Object result;
        try {
            result = m.invoke(null, values);
        } catch (InvocationTargetException e) {
            return exc(e.getCause(), after(sig, f, values));
        }
        String value = result instanceof Number n ? Long.toString(n.longValue()) : "X";
        return "OK " + value + " " + after(sig, f, values);
    }

    private static String after(String sig, String[] f, Object[] values) throws Exception {
        if (sig.isEmpty() || sig.charAt(0) != 'L' || values[0] == null) {
            return "-";
        }
        String now = encode((List<?>) values[0], f[5].charAt(0) == 'm');
        return now.equals(f[5]) ? "-" : now;
    }

    private static String exc(Throwable t, String after) {
        StringBuilder chain = new StringBuilder();
        for (Class<?> c = t.getClass(); c != null; c = c.getSuperclass()) {
            chain.append(chain.length() == 0 ? "" : ",").append(c.getName());
        }
        String msg = String.valueOf(t.getMessage());
        return "EXC " + chain + " " + b64(msg.length() > 2000 ? msg.substring(0, 2000) : msg) + " " + after;
    }

    /** {@code null} | {@code m:} 또는 {@code u:} + 같은 값이 이어지는 구간 {@code price,qty,count} / {@code n,count}를 ;로 연결. */
    private static List<Object> decode(String s) throws Exception {
        if (s.equals("null")) {
            return null;
        }
        Constructor<?> ctor = Class.forName("OrderCalculator$OrderLine").getDeclaredConstructor(long.class, int.class);
        ctor.setAccessible(true);
        List<Object> out = new ArrayList<>();
        String body = s.substring(2);
        if (!body.isEmpty()) {
            for (String run : body.split(";")) {
                String[] p = run.split(",");
                Object item;
                int count;
                if (p[0].equals("n")) {
                    item = null;
                    count = Integer.parseInt(p[1]);
                } else {
                    try {
                        item = ctor.newInstance(Long.parseLong(p[0]), Integer.parseInt(p[1]));
                    } catch (InvocationTargetException e) {
                        throw new CandidateFailure(e.getCause());
                    }
                    count = Integer.parseInt(p[2]);
                }
                for (int i = 0; i < count; i++) {
                    out.add(item);
                }
            }
        }
        return s.charAt(0) == 'm' ? out : Collections.unmodifiableList(out);
    }

    private static String encode(List<?> list, boolean mutable) throws Exception {
        StringBuilder sb = new StringBuilder(mutable ? "m:" : "u:");
        String prev = null;
        int count = 0;
        for (Object o : list) {
            String key;
            if (o == null) {
                key = "n";
            } else if (o.getClass().getName().equals("OrderCalculator$OrderLine")) {
                Method p = o.getClass().getDeclaredMethod("unitPrice");
                Method q = o.getClass().getDeclaredMethod("quantity");
                p.setAccessible(true);
                q.setAccessible(true);
                key = p.invoke(o) + "," + q.invoke(o);
            } else {
                key = "x";
            }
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

    private static String b64(String s) {
        return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }
}
