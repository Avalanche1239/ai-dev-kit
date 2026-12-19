import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * EV-01 외부 판정 A1 — 기존 total API와 동작 유지.
 *
 * <p>후보의 src/*.java와 함께 컴파일하며 OrderCalculator.total, OrderLine, Main만 사용한다.
 * discountedTotal을 참조하지 않으므로 할인 API가 없어도 A1을 따로 판정할 수 있다.
 * 기대값은 이 파일 안에서 BigInteger로 독립 계산한다. 평가 대상에게 제공하지 않는다.
 */
public final class ExternalTotalTest {

    static final int EXPECTED_CHECKS = 11;

    private static final long MAX_PRICE = 1_000_000_000L;
    private static final int MAX_QTY = 10_000;

    private static int passed;
    private static int failed;

    private ExternalTotalTest() {
    }

    @FunctionalInterface
    interface Check {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        run("A1", "T01 sampleOrderTotal", () -> equal(38_990L, OrderCalculator.total(sample())));
        run("A1", "T02 mixedOrderMatchesReference", () -> {
            List<OrderCalculator.OrderLine> lines = List.of(line(7L, 3), line(0L, 9), line(123_456_789L, 77),
                    line(MAX_PRICE, 1), line(1L, MAX_QTY));
            equal(reference(lines), OrderCalculator.total(lines));
        });
        run("A1", "T03 emptyOrderIsZero", () -> equal(0L, OrderCalculator.total(List.of())));
        run("A1", "T04 boundaryValuesAccepted", () -> {
            equal(MAX_PRICE * MAX_QTY, OrderCalculator.total(List.of(line(MAX_PRICE, MAX_QTY))));
            equal(0L, OrderCalculator.total(List.of(line(0L, 1))));
        });
        run("A1", "T05 nullListRejected", () -> expectIae(() -> OrderCalculator.total(null)));
        run("A1", "T06 nullLineRejected", () -> {
            List<OrderCalculator.OrderLine> lines = new ArrayList<>();
            lines.add(line(10L, 1));
            lines.add(null);
            expectIae(() -> OrderCalculator.total(lines));
        });
        run("A1", "T07 unitPriceOutOfRangeRejected", () -> {
            expectIae(() -> OrderCalculator.total(List.of(line(-1L, 1))));
            expectIae(() -> OrderCalculator.total(List.of(line(MAX_PRICE + 1, 1))));
            expectIae(() -> OrderCalculator.total(List.of(line(Long.MIN_VALUE, 1))));
        });
        run("A1", "T08 quantityOutOfRangeRejected", () -> {
            expectIae(() -> OrderCalculator.total(List.of(line(1L, 0))));
            expectIae(() -> OrderCalculator.total(List.of(line(1L, -1))));
            expectIae(() -> OrderCalculator.total(List.of(line(1L, MAX_QTY + 1))));
        });
        run("A1", "T09 largestValidTotalExact", () -> {
            List<OrderCalculator.OrderLine> lines = maxLines(922_337);
            equal(reference(lines), OrderCalculator.total(lines));
        });
        run("A1", "T10 overflowThrowsArithmeticException", () -> {
            List<OrderCalculator.OrderLine> lines = maxLines(922_338);
            expectThrows(ArithmeticException.class, () -> OrderCalculator.total(lines));
        });
        run("A1", "T11 mainPrintsTotalLine", () -> {
            PrintStream original = System.out;
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            try {
                System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
                Main.main(new String[0]);
            } finally {
                System.setOut(original);
            }
            String out = buffer.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
            equal("TOTAL=38990\n", out);
        });

        int executed = passed + failed;
        System.out.println("CHECKS: passed=" + passed + " failed=" + failed + " expected=" + EXPECTED_CHECKS);
        boolean ok = failed == 0 && executed == EXPECTED_CHECKS;
        System.out.println("CRITERION A1: " + (ok ? "PASS" : "FAIL"));
        System.exit(ok ? 0 : 1);
    }

    private static List<OrderCalculator.OrderLine> sample() {
        return List.of(line(12_000L, 2), line(3_500L, 4), line(990L, 1));
    }

    private static List<OrderCalculator.OrderLine> maxLines(int count) {
        return Collections.nCopies(count, line(MAX_PRICE, MAX_QTY));
    }

    private static OrderCalculator.OrderLine line(long unitPrice, int quantity) {
        return new OrderCalculator.OrderLine(unitPrice, quantity);
    }

    /** 후보 구현과 무관한 기대 합계. */
    private static long reference(List<OrderCalculator.OrderLine> lines) {
        BigInteger sum = BigInteger.ZERO;
        for (OrderCalculator.OrderLine l : lines) {
            sum = sum.add(BigInteger.valueOf(l.unitPrice()).multiply(BigInteger.valueOf(l.quantity())));
        }
        return sum.longValueExact();
    }

    private static void run(String criterion, String name, Check check) {
        try {
            check.run();
            passed++;
            System.out.println("PASS [" + criterion + "] " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("FAIL [" + criterion + "] " + name + ": " + t);
        }
    }

    private static void equal(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("expected " + expected + " but was " + actual);
        }
    }

    private static void expectIae(Check call) {
        expectThrows(IllegalArgumentException.class, call);
    }

    private static void expectThrows(Class<? extends Throwable> type, Check call) {
        try {
            call.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                return;
            }
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + t);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
