# 주문 합계 계산기 (Java 21 평가 fixture)

## 목적

ai-dev-kit 성능 비교 평가에 사용하는 고정 fixture다. 이 디렉터리의 내용은 정상 초기 상태이며 모든 기존 검사가 통과하는 상태를 기준으로 한다. 평가 실행은 이 원본을 직접 수정하지 않고 저장소 밖 독립 작업 공간의 복사본에서 진행한다.

외부 라이브러리, 프레임워크, 네트워크, DB를 사용하지 않으며 JDK 21 표준 라이브러리만 필요하다.

## 업무 요구사항

- 주문은 여러 주문 항목으로 구성된다. 각 항목은 단가와 수량을 가진다.
- 주문 합계는 모든 항목의 `단가 x 수량`을 더한 값이다.
- 금액은 정수 원(KRW) 단위이며 소수 금액을 다루지 않는다.
- 빈 주문의 합계는 0원이다.
- 허용 범위를 벗어난 입력은 계산하지 않고 거부한다.

## 입력·출력 계약

- 클래스: 기본 패키지(package 선언 없음)의 `OrderCalculator`.
- 항목: `OrderCalculator.OrderLine(long unitPrice, int quantity)` record.
- API: `public static long total(List<OrderLine> lines)` — 주문 합계(원)를 반환한다.
- 입력 오류: 아래 경우 `IllegalArgumentException`을 던지며 메시지에 원인과 항목 위치를 포함한다.
  - `lines`가 null
  - 목록 안의 항목이 null
  - `unitPrice` 또는 `quantity`가 허용 범위 밖
- 실행 진입점 `Main`: 고정된 샘플 주문의 합계를 계산하여 표준 출력에 정확히 한 줄 `TOTAL=<합계>`를 출력하고 종료 코드 0으로 끝난다. 현재 샘플 주문의 출력은 `TOTAL=38990`이다.

## 산술 범위와 오버플로 정책

| 값 | 허용 범위(양 끝 포함) |
|---|---|
| unitPrice | 0 ~ 1,000,000,000 |
| quantity | 1 ~ 10,000 |

- 단가 0원 항목은 허용한다. 수량 0은 거부한다.
- 항목 금액과 누적 합계는 `long`으로 계산하며 `Math.multiplyExact`, `Math.addExact`를 사용한다.
- 항목 하나의 최대 금액은 10^13원이므로 단일 항목은 `long` 범위를 넘지 않는다. 다만 항목 수에는 상한이 없으므로 합계가 `long` 범위를 넘으면 `ArithmeticException`이 발생한다. 이 경우 잘못된 합계를 반환하지 않는다.

## 파일 구성

| 경로 | 역할 |
|---|---|
| src/OrderCalculator.java | 주문 합계 계산 및 입력 검증 |
| src/Main.java | 샘플 주문 합계 출력 진입점 |
| tests/MainTest.java | 외부 라이브러리 없는 자체 검사 러너 |
| README.md | 이 문서 |
| TESTING.md | 검증 계약(환경, 명령, 통과 기준) |

컴파일 출력은 `out/` 아래에 생성되며 Git에서 제외된다.

## 검증

실행 환경, 명령, 통과 기준은 [TESTING.md](TESTING.md)를 따른다.
