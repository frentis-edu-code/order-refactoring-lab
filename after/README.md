# order-refactoring-lab · after

> 3교시부터 6교시까지의 실습을 모두 마친 상태입니다. 막히면 `before`의 내 파일과 비교하고, 필요하면 복사해 덮어씁니다.

「AI 활용 클린코드 및 리팩토링」 실습용 주문 시스템입니다. 이 폴더는 `before`의 실습을 모두 마친 결과입니다.

- Java 25, Spring Boot 4.2.0, Maven(Wrapper 포함)
- H2 메모리 DB(별도 설치 없음), `JdbcTemplate`로 SQL 직접 실행
- 측정 도구: JaCoCo, `tools/complexity.mjs`, `tools/deps.mjs`

## 준비물

| 항목 | 확인 방법 |
|---|---|
| JDK 25 | `java -version`이 25로 시작해야 합니다 |
| Git | `git --version` |
| Node.js | `node -v` (측정 스크립트용. 패키지 설치는 필요 없습니다) |
| VS Code, Claude Code | 터미널에서 `claude`가 실행되어야 합니다 |

Maven은 설치하지 않습니다. 폴더 안의 `mvnw`(Windows는 `mvnw.cmd`)가 알아서 내려받습니다.

JDK 25가 PATH에 잡혀 있지 않으면 `JAVA_HOME`을 지정합니다. 경로는 본인 PC의 JDK 위치로 바꿉니다.

```powershell
# Windows PowerShell (현재 터미널에만 적용)
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

```bash
# macOS (현재 터미널에만 적용)
export JAVA_HOME=$(/usr/libexec/java_home -v 25)
```

## 빌드와 테스트

```powershell
# Windows PowerShell
.\mvnw.cmd verify
```

```bash
# macOS
./mvnw verify
```

`BUILD SUCCESS`가 나오고 테스트가 모두 통과합니다. 테스트를 돌리고 `target/site/jacoco/`에 커버리지 보고서를 만듭니다.

## 실습별 첫 요청 문장

`before`에서 3교시부터 6교시까지 Claude Code에 처음 요청한 문장입니다. 이 폴더는 그 실습을 모두 마친 결과입니다. 마지막 열은 그 실습의 결과가 있는 곳입니다.

| 실습 | 대상 파일 | 목표 | 첫 요청 문장 | `after`에서 볼 곳 |
|---|---|---|---|---|
| 3-1 | `service/BulkDiscount.java` | 100,000원 경계 테스트의 실패(BUILD FAILURE)로 경계값 오류를 확인하고, 실패한 테스트를 이유와 함께 꺼 두어 다시 BUILD SUCCESS인 상태. 운영 코드는 그대로 둠 | 업무 규칙 문서의 대량 구매 할인 규칙으로 경계값 테스트를 만들어 줘. 운영 코드는 고치지 마. 실패한 테스트가 있으면 결과를 알려 주고 이유를 적어 꺼 둬. | `OrderPricingRulesTest`(대량 구매 할인 테스트) |
| 3-2 | 업무 규칙 전체 | 나머지 업무 규칙의 회귀 테스트와 수정 전 결과 기록(`docs/test-baseline.md`)이 있고, 전체 빌드가 다시 BUILD SUCCESS인 상태 | 나머지 규칙도 테스트로 만들고, 통과와 실패 결과를 수정 전 기록으로 남겨 줘. 운영 코드는 고치지 말고, 실패한 테스트는 이유를 적어 꺼 둬. | `OrderPricingRulesTest`, `OrderValidationRulesTest`, `OrderEstimateAndQueryTest`, `docs/test-baseline.md` |
| 4-1 | `service/OrderPricing.java` | 가격 계산이 한 곳에만 있고 전체 테스트가 그대로 통과(BUILD SUCCESS)하는 상태 | OrderPricing의 forOrder와 forEstimate에 똑같이 들어 있는 할인과 배송비 계산을 한 곳으로 모아 줘. 동작은 바꾸지 말고 기존 테스트로 확인해 줘. | `order/domain/PricingPolicy`, `DiscountPolicy`, `ShippingPolicy` |
| 4-2 | `service/MemberDayDiscount.java` | 회원의 날 할인이 오늘 날짜를 바깥에서 받고 전체 테스트가 그대로 통과(BUILD SUCCESS)하는 상태 | 회원의 날 할인(MemberDayDiscount)이 오늘 날짜를 직접 읽지 않고 바깥에서 받게 바꿔 줘. | `DiscountPolicy`(`Clock`), `config/PolicyConfig` |
| 5-1 | `service/OrderNotifier.java` | 알림 발송 실패가 기록으로 드러나고, 전체 테스트가 그대로 통과하는 상태 | 알림 발송이 실패해도 아무 기록이 남지 않는 곳을 찾아, 실패가 드러나게 고쳐 줘. | `order/application/OrderService`의 `notifyCustomer` |
| 5-2 | `controller/OrderController.java` | 실행 시간 측정 코드가 Aspect 한 곳에만 있고, 전체 테스트가 그대로 통과하는 상태 | 메서드마다 반복되는 실행 시간 측정 코드를 Aspect 하나로 옮겨 줘. | `aop/ExecutionTimeAspect` |
| 6-1 | `service/OrderService.java` | 주문 서비스에 SQL이 없고 저장소 인터페이스만 알며 전체 테스트가 그대로 통과(BUILD SUCCESS)하는 상태 | 주문 서비스 안의 SQL을 저장소 클래스로 분리하고, 서비스는 인터페이스만 알게 해 줘. | `order/application/port/*`, `order/adapter/out/persistence/Jdbc*Adapter` |
| 6-2 | `service/OrderService.java` | DB를 바꿀 때 고칠 파일을 전후 구조로 비교한 상태 | DB를 다른 제품으로 바꾼다면 고쳐야 할 파일을 SQL을 분리하기 전 구조와 분리한 뒤 구조로 나눠 비교해 줘. | 코드 변경 없음(AI의 비교 설명) |

- 3-1과 3-2에서 찾은 결함(대량 구매 할인 100,000원 경계값)은 리팩토링과 따로 고쳐서, `after`에는 수정과 테스트 활성화가 모두 들어 있습니다. 그래서 `./mvnw verify`의 테스트가 모두 통과하고 꺼 둔 테스트가 없습니다.
- Claude Code가 파일 수정이나 명령 실행을 허락해 달라고 물으면 내용을 읽고 허용합니다.
- AI의 결과는 매번 조금씩 다릅니다. 파일 이름이나 테스트 개수가 `after`와 달라도 목표 한 줄을 만족하면 됩니다.

## before와 달라진 곳

`before`와 달라진 곳은 다음과 같습니다.

| 실습 | 달라진 곳 |
|---|---|
| 3-1, 3-2 | 업무 규칙 기반 테스트, 수정 전 테스트 기록(`docs/test-baseline.md`) |
| 4-1 | 주문용과 견적용에 복사된 가격 계산이 `PricingPolicy`, `DiscountPolicy`, `ShippingPolicy`로 모임 |
| 4-2 | 회원의 날 할인이 `Clock`을 바깥에서 받음(`DiscountPolicy`) |
| 5-1 | 알림 발송 실패가 로그로 남음 |
| 5-2 | 컨트롤러 메서드마다 있던 실행 시간 측정이 `ExecutionTimeAspect` 한 곳에만 있음 |
| 6-1, 6-2 | SQL이 `adapter.out.persistence`의 저장소 클래스로 옮겨지고, 서비스는 `port` 인터페이스만 앎 |
| 3-1, 3-2에서 발견 | 대량 구매 할인 경계값 오류 수정(`DiscountPolicy`), 꺼 둔 테스트 없음 |

## before의 파일과 대응

이 폴더는 구조가 `before`와 다르므로 폴더 경로가 같지 않습니다. 같은 역할의 파일은 이렇게 대응합니다.

| `before`(src/main/java/com/example/shop) | `after`(src/main/java/com/example/shop) |
|---|---|
| `service/OrderService.java` | `order/application/OrderService.java`(주문 흐름) |
| `service/OrderService.java`의 SQL | `order/adapter/out/persistence/Jdbc*Adapter.java`, `order/application/port/*Port.java`(인터페이스) |
| `service/OrderPricing.java`, `service/Price.java` | `order/domain/PricingPolicy.java`, `order/domain/ShippingPolicy.java`, `order/domain/Pricing.java` |
| `service/BulkDiscount.java`, `service/MemberDayDiscount.java` | `order/domain/DiscountPolicy.java`, `config/PolicyConfig.java`(`Clock`) |
| `service/OrderNotifier.java` | `order/application/OrderService.java`의 `notifyCustomer` |
| `service/NotificationSender.java` | `order/adapter/out/notification/LogNotificationAdapter.java` |
| `controller/OrderController.java`의 시간 측정 | `aop/ExecutionTimeAspect.java` |
| `controller/OrderController.java`, `dto/*`, `exception/*` | `order/adapter/in/web/*`, `order/domain/*Exception.java` |
| 3교시에 만든 테스트와 `docs/test-baseline.md` | `src/test/java/com/example/shop`의 `OrderPricingRulesTest`, `OrderValidationRulesTest`, `OrderEstimateAndQueryTest`, `ApiTestSupport`, `docs/test-baseline.md` |

`before`로 복사해 덮어쓸 때는 한두 파일만 복사하면 컴파일되지 않을 수 있습니다. 그럴 때는 해당 실습의 결과 파일을 모두 복사합니다.

## 앱 실행과 호출

```powershell
# Windows PowerShell
.\mvnw.cmd spring-boot:run
```

```bash
# macOS
./mvnw spring-boot:run
```

8080 포트가 이미 쓰이고 있으면 실행 전에 포트를 바꿉니다(Windows는 `$env:SERVER_PORT = "8081"`, macOS는 `export SERVER_PORT=8081`). 이때는 아래 호출 주소의 8080도 8081로 바꿉니다. 종료는 `Ctrl+C`입니다.

| 메서드와 경로 | 설명 |
|---|---|
| `POST /api/orders` | 주문 접수(201). 재고를 차감하고 주문을 저장합니다 |
| `POST /api/orders/estimate` | 견적 계산(200). 저장도 재고 차감도 하지 않습니다 |
| `GET /api/orders/{id}` | 주문 조회(200) |

요청 본문 예시입니다. `couponCode`와 `region`은 생략할 수 있습니다.

```json
{
  "customerId": 4,
  "couponCode": null,
  "region": "SEOUL",
  "items": [{ "productId": 3, "quantity": 2 }]
}
```

```powershell
# Windows PowerShell
$body = @{ customerId = 4; region = "SEOUL"; items = @(@{ productId = 3; quantity = 2 }) } | ConvertTo-Json -Depth 5
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/orders -ContentType "application/json" -Body $body
```

```bash
# macOS
curl -s -X POST http://localhost:8080/api/orders -H 'Content-Type: application/json' \
  -d '{"customerId":4,"region":"SEOUL","items":[{"productId":3,"quantity":2}]}'
```

회원 5명과 상품 6개가 `data.sql`로 들어 있습니다. 목록은 `docs/rules.md`에 있습니다. 앱을 다시 띄우면 데이터는 처음 상태로 돌아갑니다.

## 업무 규칙

`docs/rules.md`에 규칙 열 가지가 있습니다. **테스트의 기대값은 코드가 아니라 이 문서에서 가져옵니다.**

## 측정 도구

먼저 `mvnw verify`를 한 번 실행해 `target/`을 만든 뒤 사용합니다.

```bash
node tools/complexity.mjs            # 메서드별 순환 복잡도, 줄 수, 줄 커버리지(복잡도 내림차순 표)
node tools/complexity.mjs --top 10   # 상위 10개만
node tools/deps.mjs                  # 패키지 간 의존을 Mermaid 그래프로 출력
```

## 소스 구조

```
src/main/java/com/example/shop/
  order/domain/                 할인·배송비 정책, 주문 모델
  order/application/            주문 서비스와 포트(저장소·알림 인터페이스)
  order/adapter/in/web/         REST 컨트롤러, 요청·응답
  order/adapter/out/persistence/  SQL을 실행하는 저장소 클래스
  order/adapter/out/notification/ 알림 발송
  aop/                          실행 시간 측정 Aspect
  config/                       정책과 `Clock` 설정
src/main/resources/
  schema.sql, data.sql    H2 테이블과 초기 데이터
src/test/java/            규칙 기반 테스트, 구조 테스트(ArchUnit)
docs/rules.md             업무 규칙
docs/test-baseline.md     수정 전 테스트 기록
tools/                    측정 스크립트
```

## 문제가 생기면

| 증상 | 확인할 것 |
|---|---|
| `JAVA_HOME is not defined correctly` 또는 Java 버전 오류 | 준비물의 JDK 25 설정을 같은 터미널에서 다시 실행 |
| `mvnw`가 라이브러리를 못 받음 | 네트워크 확인. 수업 전에 한 번 `verify`를 실행해 두면 `~/.m2`에 저장됩니다 |
| `Port 8080 was already in use` | 앱 실행과 호출 절의 `SERVER_PORT` 설정 |
| `node tools/complexity.mjs`가 파일이 없다고 함 | `mvnw verify`를 먼저 실행 |
