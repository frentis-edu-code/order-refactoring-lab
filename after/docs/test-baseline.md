# 수정 전 테스트 결과 기록

운영 코드를 고치기 전에 업무 규칙(`docs/rules.md`) 테스트를 돌린 결과입니다. 리팩토링 뒤에는 이 기록과 비교해 새로 깨진 테스트가 없는지 확인합니다.

- 명령: `./mvnw verify` (Windows는 `.\mvnw.cmd verify`), JDK 25
- 기대값의 출처: `docs/rules.md`
- 테스트는 모두 HTTP API(`POST /api/orders`, `POST /api/orders/estimate`, `GET /api/orders/{id}`)로만 동작을 확인합니다. 내부 클래스를 호출하지 않으므로, 내부 구조를 바꾸는 리팩토링 중에도 같은 테스트로 동작이 유지되는지 확인할 수 있습니다.

## 요약

| 항목 | 수 |
|---|---:|
| 전체 테스트 | 63 |
| 통과 | 62 |
| 실패(결함 발견) | 1 |
| 꺼 둔 테스트(`@Disabled`) | 1 (실패한 1개) |

실패한 1개는 이유를 적고 꺼 두었으므로, 그 상태의 `./mvnw verify`는 `Tests run: 63, Failures: 0, Errors: 0, Skipped: 1`, `BUILD SUCCESS`입니다. 이 숫자가 바뀌면 동작이 바뀐 것입니다.

## 테스트 클래스별 결과

| 클래스 | 다루는 규칙 | 실행 | 통과 | 꺼 둠 |
|---|---|---:|---:|---:|
| `OrderPricingRulesTest` | 주문 금액, 등급 할인, 대량 구매 할인, 회원의 날, 쿠폰, 할인 상한, 배송비, 결제 금액 | 36 | 35 | 1 |
| `OrderValidationRulesTest` | 재고, 입력 검사 | 13 | 13 | 0 |
| `OrderEstimateAndQueryTest` | 견적, 주문 조회, 응답 코드 | 12 | 12 | 0 |
| `OrderApiSmokeTest` | 정상 주문 한 건(기존) | 1 | 1 | 0 |
| `OrderRefactoringLabApplicationTests` | 앱 기동(기존) | 1 | 1 | 0 |

## 실패한 테스트(발견한 결함)

| 테스트 | 기대값(규칙) | 실제값 | 원인 |
|---|---|---|---|
| `OrderPricingRulesTest.주문_금액이_100000원이면_대량_구매_할인_5000원이_적용된다` | 할인 5,000원 | 할인 0원 | 규칙은 100,000원 **이상**인데 코드(`service/BulkDiscount.java`)는 `subtotal > THRESHOLD`(초과, `THRESHOLD = 100_000`)로 비교한다. 99,999원(할인 없음)과 100,001원(5,000원 할인)은 통과하고 정확히 100,000원일 때만 실패한다 |

이 테스트는 기대값을 바꾸지 않고 `@Disabled`에 이유를 적어 꺼 둡니다. 리팩토링 중에는 동작이 바뀌지 않아야 하므로, 이 결함은 리팩토링과 분리해 따로 고칩니다.

## 알아 둘 점

- 이 문서는 **수정 전** 기록입니다. 이 `after/` 폴더에서는 결함이 고쳐져 `@Disabled`가 없고, 회원의 날은 `Clock`을 주입받아 날짜를 고정해 확인합니다.
- 수정 전에는 회원의 날이 시스템 날짜를 직접 읽는 코드라서 테스트에서 날짜를 고정할 수 없습니다. 테스트는 오늘이 1일인지 보고 기대값을 맞춥니다. 어떤 날 실행해도 통과하도록 한 임시 방법입니다.
- AI가 3-2에서 만든 테스트는 파일 이름과 개수가 이 문서와 다를 수 있습니다. 대량 구매 할인 경계값 결함을 찾았는지가 기준입니다.

## 측정값

```bash
node tools/complexity.mjs --top 3
```

| 메서드 | CC | 줄 수 | 줄 커버리지 |
|---|---:|---:|---:|
| service.OrderPricing.forOrder | 13 | 23 | 100% |
| service.OrderPricing.forEstimate | 13 | 23 | 100% |
| service.OrderService.findLines | 6 | 16 | 100% |
