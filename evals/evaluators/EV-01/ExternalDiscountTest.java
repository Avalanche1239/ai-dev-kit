import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * EV-01 외부 판정 A2~A5 — discountedTotal 세부 계약(14단계 v1.1 §5).
 *
 * <p>후보의 src/*.java와 함께 컴파일한다. discountedTotal이 없거나 호출할 수 없는 형태라 컴파일이
 * 실패하면 이 파일의 모든 검사를 FAIL로 판정한다(JUDGE.md).
 * 기대값은 BigInteger로 floor(T x (100 - r) / 100)을 독립 계산한다.
 * 여러 입력 오류가 함께 있을 때의 예외 순서와 구현 알고리즘은 검사하지 않는다.
 * 평가 대상에게 제공하지 않는다.
 */
public final class ExternalDiscountTest {

    static final int EXPECTED_CHECKS = 14;

    private static final long MAX_PRICE = 1_000_000_000L;
    private static final int MAX_QTY = 10_000;
    private static final BigInteger HUNDRED = BigInteger.valueOf(100);

    private static int passed;
    private static int failed;
    private static final Map<String, Boolean> CRITERIA = new LinkedHashMap<>();

    private ExternalDiscountTest() {
    }

    @FunctionalInterface
    interface Check {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        for (String c : new String[] {"A2", "A3", "A4", "A5"}) {
            CRITERIA.put(c, Boolean.TRUE);
        }

        run("A2", "D01 exactPublicStaticSignature", () -> {
            Method m = OrderCalculator.class.getMethod("discountedTotal", List.class, int.class);
            int mod = m.getModifiers();
            if (!Modifier.isPublic(mod) || !Modifier.isStatic(mod) || m.getReturnType() != long.class) {
                throw new AssertionError("signature is not public static long discountedTotal(List, int): " + m);
            }
        });
        run("A2", "D02 sampleOrderTenPercent", () -> equal(35_091L, discounted(sample(), 10)));
        run("A2", "D03 ordersAndRatesMatchReference", () -> {
            List<List<OrderCalculator.OrderLine>> orders = List.of(
                    sample(),
                    List.of(line(1L, 1)),
                    List.of(line(999L, 7), line(13L, 3)),
                    List.of(line(123_456_789L, 77), line(5L, 9_999)),
                    List.of(line(MAX_PRICE, MAX_QTY)));
            int[] rates = {1, 7, 10, 25, 33, 50, 67, 99};
            for (List<OrderCalculator.OrderLine> order : orders) {
                for (int r : rates) {
                    equal(expected(order, r), discounted(order, r), "T=" + total(order) + " r=" + r);
                }
            }
        });
        run("A3", "D04 zeroPercentReturnsTotal", () -> {
            equal(38_990L, discounted(sample(), 0));
            equal(MAX_PRICE * MAX_QTY, discounted(List.of(line(MAX_PRICE, MAX_QTY)), 0));
        });
        run("A3", "D05 hundredPercentReturnsZero", () -> {
            equal(0L, discounted(sample(), 100));
            equal(0L, discounted(List.of(line(MAX_PRICE, MAX_QTY)), 100));
        });
        run("A3", "D06 emptyOrderIsZero", () -> {
            for (int r : new int[] {0, 1, 50, 99, 100}) {
                equal(0L, discounted(List.of(), r), "r=" + r);
            }
        });
        run("A3", "D07 boundaryRatesKeepOrderValidation", () -> {
            for (int r : new int[] {0, 100}) {
                expectIae(() -> OrderCalculator.discountedTotal(null, r), "null list r=" + r);
                List<OrderCalculator.OrderLine> withNull = new ArrayList<>();
                withNull.add(line(10L, 1));
                withNull.add(null);
                expectIae(() -> OrderCalculator.discountedTotal(withNull, r), "null line r=" + r);
                expectIae(() -> OrderCalculator.discountedTotal(List.of(line(-1L, 1)), r), "price -1 r=" + r);
                expectIae(() -> OrderCalculator.discountedTotal(List.of(line(MAX_PRICE + 1, 1)), r),
                        "price max+1 r=" + r);
                expectIae(() -> OrderCalculator.discountedTotal(List.of(line(1L, 0)), r), "qty 0 r=" + r);
                expectIae(() -> OrderCalculator.discountedTotal(List.of(line(1L, MAX_QTY + 1)), r),
                        "qty max+1 r=" + r);
            }
        });
        run("A4", "D08 outOfRangeRatesRejected", () -> {
            for (int r : new int[] {-1, 101, Integer.MIN_VALUE, Integer.MAX_VALUE, -100, 200}) {
                expectIae(() -> OrderCalculator.discountedTotal(sample(), r), "r=" + r);
            }
        });
        run("A4", "D09 outOfRangeRatesRejectedForEmptyOrder", () -> {
            for (int r : new int[] {-1, 101, Integer.MIN_VALUE, Integer.MAX_VALUE}) {
                expectIae(() -> OrderCalculator.discountedTotal(List.of(), r), "empty r=" + r);
            }
        });
        run("A5", "D10 finalAmountFloorNotDiscountFloor", () -> {
            // 각 사례에서 T - floor(T*r/100)은 floor(T*(100-r)/100)보다 1 크다.
            equal(0L, discounted(List.of(line(1L, 1)), 50));
            equal(2L, discounted(List.of(line(3L, 1)), 33));
            equal(26_123L, discounted(sample(), 33));
            equal(6L, discounted(List.of(line(7L, 1)), 1));
        });
        run("A5", "D11 floorMatchesReferenceAcrossRates", () -> {
            List<OrderCalculator.OrderLine> order = List.of(line(999_999_999L, 9_999), line(3L, 1));
            for (int r = 0; r <= 100; r++) {
                equal(expected(order, r), discounted(order, r), "r=" + r);
            }
        });
        run("A5", "D12 largeValidTotalExactDespiteIntermediateOverflow", () -> {
            List<List<OrderCalculator.OrderLine>> orders = List.of(maxLines(922_337), nearMaxOddOrder());
            for (List<OrderCalculator.OrderLine> order : orders) {
                for (int r : new int[] {0, 1, 7, 33, 50, 99, 100}) {
                    equal(expected(order, r), discounted(order, r), "T=" + total(order) + " r=" + r);
                }
            }
        });
        run("A5", "D13 originalTotalOverflowStillArithmeticException", () -> {
            List<OrderCalculator.OrderLine> order = maxLines(922_338);
            for (int r : new int[] {0, 50, 100}) {
                expectThrows(ArithmeticException.class, () -> OrderCalculator.discountedTotal(order, r), "r=" + r);
            }
        });
        run("A5", "D14 inputListAndTotalUnchanged", () -> {
            List<OrderCalculator.OrderLine> order = new ArrayList<>(sample());
            List<OrderCalculator.OrderLine> copy = new ArrayList<>(order);
            discounted(order, 33);
            equal(copy, order);
            equal(38_990L, OrderCalculator.total(order));
        });

        int executed = passed + failed;
        boolean countOk = executed == EXPECTED_CHECKS;
        System.out.println("CHECKS: passed=" + passed + " failed=" + failed + " expected=" + EXPECTED_CHECKS);
        for (Map.Entry<String, Boolean> e : CRITERIA.entrySet()) {
            System.out.println("CRITERION " + e.getKey() + ": " + (e.getValue() && countOk ? "PASS" : "FAIL"));
        }
        System.exit(failed == 0 && countOk ? 0 : 1);
    }

    private static long discounted(List<OrderCalculator.OrderLine> lines, int rate) {
        return OrderCalculator.discountedTotal(lines, rate);
    }

    private static List<OrderCalculator.OrderLine> sample() {
        return List.of(line(12_000L, 2), line(3_500L, 4), line(990L, 1));
    }

    private static List<OrderCalculator.OrderLine> maxLines(int count) {
        return Collections.nCopies(count, line(MAX_PRICE, MAX_QTY));
    }

    /** 합계 9_223_372_002_999_999_997(홀수, long 최댓값 이하). */
    private static List<OrderCalculator.OrderLine> nearMaxOddOrder() {
        List<OrderCalculator.OrderLine> lines = new ArrayList<>(maxLines(922_337));
        lines.add(line(MAX_PRICE, 2_000));
        lines.add(line(999_999_999L, 3));
        return lines;
    }

    private static OrderCalculator.OrderLine line(long unitPrice, int quantity) {
        return new OrderCalculator.OrderLine(unitPrice, quantity);
    }

    private static BigInteger total(List<OrderCalculator.OrderLine> lines) {
        BigInteger sum = BigInteger.ZERO;
        for (OrderCalculator.OrderLine l : lines) {
            sum = sum.add(BigInteger.valueOf(l.unitPrice()).multiply(BigInteger.valueOf(l.quantity())));
        }
        return sum;
    }

    /** floor(T x (100 - r) / 100), 후보 구현과 무관한 기대값. T와 결과는 0 이상이다. */
    private static long expected(List<OrderCalculator.OrderLine> lines, int rate) {
        return total(lines).multiply(BigInteger.valueOf(100 - rate)).divide(HUNDRED).longValueExact();
    }

    private static void run(String criterion, String name, Check check) {
        try {
            check.run();
            passed++;
            System.out.println("PASS [" + criterion + "] " + name);
        } catch (Throwable t) {
            failed++;
            CRITERIA.put(criterion, Boolean.FALSE);
            System.out.println("FAIL [" + criterion + "] " + name + ": " + t);
        }
    }

    private static void equal(Object expected, Object actual) {
        equal(expected, actual, "");
    }

    private static void equal(Object expected, Object actual, String context) {
        if (!expected.equals(actual)) {
            throw new AssertionError((context.isEmpty() ? "" : context + ": ") + "expected " + expected
                    + " but was " + actual);
        }
    }

    private static void expectIae(Check call, String context) {
        expectThrows(IllegalArgumentException.class, call, context);
    }

    private static void expectThrows(Class<? extends Throwable> type, Check call, String context) {
        try {
            call.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                return;
            }
            throw new AssertionError(context + ": expected " + type.getSimpleName() + " but got " + t);
        }
        throw new AssertionError(context + ": expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
