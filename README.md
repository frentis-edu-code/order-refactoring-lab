# order-refactoring-lab

「AI 활용 클린코드 및 리팩토링」 실습용 주문 시스템입니다. 일부러 손보지 않은 레거시 코드를 Claude Code로 점검하고, 테스트로 감싼 뒤, 단계적으로 고칩니다. 실습은 3교시부터 6교시까지이고, 교재 1~7교시의 예제 코드도 함께 있습니다.

- Java 25, Spring Boot 4.2.0, Maven(Wrapper 포함)
- H2 메모리 DB(별도 설치 없음), `JdbcTemplate`로 SQL 직접 실행
- 측정 도구: JaCoCo, `tools/complexity.mjs`, `tools/deps.mjs`

## 1. 준비물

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

## 2. 폴더 구성

| 폴더 | 내용 |
|---|---|
| `before` | 실습을 시작하는 원래 주문 코드, 업무 규칙 문서(`docs/rules.md`), 측정 도구, `CLAUDE.md` |
| `after` | 3교시부터 6교시까지의 실습을 모두 마친 상태 |
| `examples` | 교재 1~7교시의 예제(도서 대출 서비스). 교시별 폴더 `s1`~`s7`. 읽고 실행만 함 |

- 3교시부터 6교시까지 `before` 폴더 하나에서 작업합니다. VS Code의 **파일 > 폴더 열기**로 `before`를 열고, 그 폴더의 터미널(**터미널 > 새 터미널**)에서 `claude`를 실행합니다.
- 막히면 `after`의 같은 역할의 파일과 비교합니다. 필요하면 `after`의 파일을 `before`로 복사해 덮어쓰고 다음 실습을 이어 갑니다.
- 저장소 맨 위 폴더(`order-refactoring-lab`)를 열고 Claude Code를 실행하지 않습니다. 맨 위에서 실행하면 AI가 `after`의 완성 코드를 읽을 수 있습니다.
- `before`와 `after`는 각각 독립된 Maven 프로젝트라 어느 쪽이든 바로 빌드하고 실행할 수 있습니다.
- `examples`는 교재 장표에 나온 예제 코드의 원본입니다. 고치는 실습은 하지 않습니다. 실행 방법은 `examples/README.md`에 있습니다.

## 3. 다음으로 읽을 곳

`before/README.md`에 빌드와 테스트, **실습별 첫 요청 문장**, 앱 실행, 측정 도구, 문제 해결이 있습니다. 처음 한 번은 Maven과 라이브러리를 내려받느라 몇 분 걸리므로, **수업 전에 인터넷이 되는 곳에서 `before` 폴더의 `mvnw verify`를 한 번 실행해 두세요.**
