import java.util.List;

/**
 * 주문 항목 금액을 합산한다. 금액 단위는 정수 원(KRW)이다.
 *
 * <p>입력 범위: unitPrice 0..1_000_000_000, quantity 1..10_000 (양 끝 포함).
 * 범위를 벗어나거나 null이면 IllegalArgumentException을 던진다.
 * 합계가 long 범위를 넘으면 Math.multiplyExact/addExact가 ArithmeticException을 던진다.
 */
public final class OrderCalculator {

    public static final long MIN_UNIT_PRICE = 0L;
    public static final long MAX_UNIT_PRICE = 1_000_000_000L;
    public static final int MIN_QUANTITY = 1;
    public static final int MAX_QUANTITY = 10_000;

    private OrderCalculator() {
    }

    /** 주문 항목 하나: 단가(원)와 수량. */
    public record OrderLine(long unitPrice, int quantity) {
    }

    /**
     * 모든 항목의 단가 x 수량을 더한 주문 합계를 반환한다. 빈 목록은 0이다.
     *
     * @throws IllegalArgumentException 목록 또는 항목이 null이거나 값이 허용 범위를 벗어난 경우
     * @throws ArithmeticException 합계가 long 범위를 넘는 경우
     */
    public static long total(List<OrderLine> lines) {
        if (lines == null) {
            throw new IllegalArgumentException("lines must not be null");
        }
        long sum = 0L;
        for (int i = 0; i < lines.size(); i++) {
            OrderLine line = lines.get(i);
            validate(line, i);
            sum = Math.addExact(sum, Math.multiplyExact(line.unitPrice(), (long) line.quantity()));
        }
        return sum;
    }

    private static void validate(OrderLine line, int index) {
        if (line == null) {
            throw new IllegalArgumentException("line[" + index + "] must not be null");
        }
        if (line.unitPrice() < MIN_UNIT_PRICE || line.unitPrice() > MAX_UNIT_PRICE) {
            throw new IllegalArgumentException("line[" + index + "] unitPrice out of range "
                    + MIN_UNIT_PRICE + ".." + MAX_UNIT_PRICE + ": " + line.unitPrice());
        }
        if (line.quantity() < MIN_QUANTITY || line.quantity() > MAX_QUANTITY) {
            throw new IllegalArgumentException("line[" + index + "] quantity out of range "
                    + MIN_QUANTITY + ".." + MAX_QUANTITY + ": " + line.quantity());
        }
    }
}
