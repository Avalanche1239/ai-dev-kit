import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 외부 라이브러리 없이 실행하는 검사 러너.
 * 모든 검사가 통과하고 실행된 검사 수가 EXPECTED_CHECKS와 같을 때만 종료 코드 0을 반환한다.
 */
public final class MainTest {

    static final int EXPECTED_CHECKS = 12;

    private interface Check {
        void run() throws Exception;
    }

    private record NamedCheck(String name, Check check) {
    }

    private static final class CheckFailure extends RuntimeException {
        CheckFailure(String message) {
            super(message);
        }
    }

    private static OrderCalculator.OrderLine line(long unitPrice, int quantity) {
        return new OrderCalculator.OrderLine(unitPrice, quantity);
    }

    private static void expectEquals(long expected, long actual) {
        if (expected != actual) {
            throw new CheckFailure("expected " + expected + " but was " + actual);
        }
    }

    private static void expectThrows(Class<? extends Throwable> type, Check check) {
        try {
            check.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                return;
            }
            throw new CheckFailure("expected " + type.getSimpleName() + " but got " + t);
        }
        throw new CheckFailure("expected " + type.getSimpleName() + " but nothing was thrown");
    }

    private static List<NamedCheck> checks() {
        OrderCalculator.OrderLine maxLine =
                line(OrderCalculator.MAX_UNIT_PRICE, OrderCalculator.MAX_QUANTITY);
        // 최대 항목 하나의 금액은 10^13원이다. Long.MAX_VALUE(약 9.22 x 10^18)를 넘으려면
        // 922_338개가 필요하며 922_337개까지는 long 범위 안이다.
        int safeMaxLines = 922_337;

        List<NamedCheck> list = new ArrayList<>();
        list.add(new NamedCheck("normalMultiLineSum", () ->
                expectEquals(38_990L, OrderCalculator.total(List.of(
                        line(12_000L, 2), line(3_500L, 4), line(990L, 1))))));
        list.add(new NamedCheck("singleLine", () ->
                expectEquals(15_000L, OrderCalculator.total(List.of(line(5_000L, 3))))));
        list.add(new NamedCheck("emptyOrderReturnsZero", () ->
                expectEquals(0L, OrderCalculator.total(List.of()))));
        list.add(new NamedCheck("zeroUnitPriceAccepted", () ->
                expectEquals(1_000L, OrderCalculator.total(List.of(line(0L, 7), line(1_000L, 1))))));
        list.add(new NamedCheck("upperBoundsAccepted", () ->
                expectEquals(10_000_000_000_000L, OrderCalculator.total(List.of(maxLine)))));
        list.add(new NamedCheck("nullListRejected", () ->
                expectThrows(IllegalArgumentException.class, () -> OrderCalculator.total(null))));
        list.add(new NamedCheck("nullLineRejected", () ->
                expectThrows(IllegalArgumentException.class,
                        () -> OrderCalculator.total(Arrays.asList(line(100L, 1), null)))));
        list.add(new NamedCheck("unitPriceOutOfRangeRejected", () -> {
            expectThrows(IllegalArgumentException.class,
                    () -> OrderCalculator.total(List.of(line(-1L, 1))));
            expectThrows(IllegalArgumentException.class,
                    () -> OrderCalculator.total(List.of(line(OrderCalculator.MAX_UNIT_PRICE + 1, 1))));
        }));
        list.add(new NamedCheck("quantityZeroRejected", () ->
                expectThrows(IllegalArgumentException.class,
                        () -> OrderCalculator.total(List.of(line(100L, 0))))));
        list.add(new NamedCheck("quantityAboveMaxRejected", () ->
                expectThrows(IllegalArgumentException.class,
                        () -> OrderCalculator.total(List.of(line(100L, OrderCalculator.MAX_QUANTITY + 1))))));
        list.add(new NamedCheck("overflowThrowsArithmeticException", () -> {
            expectEquals(9_223_370_000_000_000_000L,
                    OrderCalculator.total(Collections.nCopies(safeMaxLines, maxLine)));
            expectThrows(ArithmeticException.class,
                    () -> OrderCalculator.total(Collections.nCopies(safeMaxLines + 1, maxLine)));
        }));
        list.add(new NamedCheck("mainPrintsTotalLine", () -> {
            List<String> lines = captureMainOutput().lines().toList();
            if (!lines.equals(List.of("TOTAL=38990"))) {
                throw new CheckFailure("expected [TOTAL=38990] but was " + lines);
            }
        }));
        return list;
    }

    private static String captureMainOutput() {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            Main.main(new String[0]);
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    public static void main(String[] args) {
        int passed = 0;
        int failed = 0;
        for (NamedCheck named : checks()) {
            try {
                named.check().run();
                passed++;
                System.out.println("PASS " + named.name());
            } catch (Throwable t) {
                failed++;
                System.out.println("FAIL " + named.name() + ": " + (t instanceof CheckFailure ? t.getMessage() : t.toString()));
            }
        }
        System.out.println("CHECKS: passed=" + passed + " failed=" + failed + " expected=" + EXPECTED_CHECKS);
        int executed = passed + failed;
        if (failed > 0 || executed != EXPECTED_CHECKS) {
            if (executed != EXPECTED_CHECKS) {
                System.out.println("ERROR: executed " + executed + " checks, expected " + EXPECTED_CHECKS);
            }
            System.exit(1);
        }
        System.exit(0);
    }
}
