# 도서 대출 서비스 리팩토링 전후 비교 보고서

- 범위: 반납 흐름 클래스 여섯 개(LongMethod, DuplicatedCode, HiddenDependency, EmptyCatchBlock, CodeScattering, DivergentChange)
- 전: 리팩토링 시작 전 기준선(Baseline) 커밋. 후: 리팩토링 마지막 커밋. 결함 수정은 그다음 커밋으로 따로
- 도구: JaCoCo 0.8.16, JUnit 6.1.3, jdeps(JDK 25)

## 1. 요약

- 순환 복잡도(CC, Cyclomatic Complexity) 10 이상 메서드 1개에서 0개. 가장 큰 값 11에서 4
- 같은 테스트 14개가 전후 같은 결과. 겉으로 보이는 동작 유지
- 대출 정지 판단에서 경계값 오류(Off-by-one Error) 1건 발견. 리팩토링과 따로 고침

## 2. 전후 측정 표

| 항목 | 전 | 후 | 근거 |
|---|---|---|---|
| 가장 큰 순환 복잡도 | 11 (LongMethod.returnBook) | 4 (LongMethod.sendReturnMessage) | JaCoCo 메서드별 복잡도 |
| CC 10 이상 메서드 | 1개 | 0개 | 같은 JaCoCo 보고서 |
| returnBook 실행 줄 수 | 29줄 | 8줄 | JaCoCo 줄 수 |
| 반납 흐름 줄 커버리지 | 27/29줄(93%) | 38/40줄(95%) | 같은 테스트 14개. 안 지나간 2줄은 전후 같음 |
| spring-jdbc를 아는 클래스 | DivergentChange | JdbcLoanRepository | jdeps -verbose:class |
| 테스트 | 14개 중 통과 13, 건너뜀 1 | 14개 중 통과 13, 건너뜀 1 | JUnit 결과 줄. 건너뜀은 5절 |

## 3. 구조 변화

- 반납 흐름 DivergentChange는 저장소 인터페이스 LoanRepository만 앎. SQL은 JdbcLoanRepository 한 곳
- 연체료 규칙은 LateFeePolicy 한 곳
- jdeps 전: problem.DivergentChange -> org.springframework.jdbc.core.JdbcTemplate
- jdeps 전: problem.DivergentChange -> org.springframework.jdbc.core.RowMapper
- jdeps 후: solution.JdbcLoanRepository -> org.springframework.jdbc.core.JdbcTemplate
- jdeps 후: solution.JdbcLoanRepository -> org.springframework.jdbc.core.RowMapper

## 4. 단계별 변경

| 고친 문제 | 기법 | 테스트 |
|---|---|---|
| 긴 메서드(Long Method) | 메서드 추출(Extract Method) | 같은 결과 |
| 중복 코드(Duplicated Code) | 클래스 추출(Extract Class) | 같은 결과 |
| 숨은 의존성(Hidden Dependency) | 의존성 주입(DI, Dependency Injection) | 같은 결과 |
| 빈 catch 블록(Empty Catch Block) | 실패를 경고 로그로 남김 | 5교시 확인 코드 |
| 코드 분산(Code Scattering) | 관점 지향 프로그래밍(AOP, Aspect-Oriented Programming) | 5교시 확인 코드 |
| 뒤엉킨 변경(Divergent Change) | 포트와 어댑터(Ports and Adapters) | 6교시 확인 코드 |

## 5. 발견한 결함

- 경계값 오류: OffByOneError.isSuspended
- 규칙은 연체 7일 이상이면 대출 정지. 코드는 overdueDays > 7이라 연체 7일이면 정지되지 않음
- 리팩토링 중: 7일 테스트를 이유를 달아 꺼 둠(@Disabled). 동작은 그대로 둠
- 리팩토링 뒤 따로 고침: overdueDays >= 7, 꺼 둔 테스트를 다시 켬. 결함 수정 커밋 뒤 14개 중 통과 14, 건너뜀 0

## 6. 남은 일

- 5·6교시에 고친 클래스는 테스트 14개가 지나가지 않음(줄 커버리지 0%): CodeScattering, EmptyCatchBlock, TimingAspect, DivergentChange, JdbcLoanRepository, LateFeePolicy
- 반납 흐름의 안 지나간 2줄(대출 기록 없음 예외, 연체료 상한 1만 원)에 테스트 추가
