import java.util.List;

/** 고정된 샘플 주문의 합계를 한 줄(TOTAL=<값>)로 출력한다. */
public final class Main {

    static final List<OrderCalculator.OrderLine> SAMPLE_ORDER = List.of(
            new OrderCalculator.OrderLine(12_000L, 2),
            new OrderCalculator.OrderLine(3_500L, 4),
            new OrderCalculator.OrderLine(990L, 1));

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("TOTAL=" + OrderCalculator.total(SAMPLE_ORDER));
    }
}
