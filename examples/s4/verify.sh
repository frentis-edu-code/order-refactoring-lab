#!/usr/bin/env bash
# 4교시 예제 확인: 2교시 문제 코드(../s2/problem)와 4교시 개선 코드(solution), 중간 걸음(steps)에 같은 테스트를 돌린다.
# 결과: out/verify.txt(테스트), out/complexity-*.md(메서드별 복잡도)
set -euo pipefail
cd "$(dirname "$0")"
. ../env.sh
lab_classpath
use_jacoco

# 테스트를 명령줄에서 돌리는 JUnit 실행기. 의존성 목록의 JUnit Platform과 같은 버전을 쓴다
PLATFORM="$(printf '%s' "$CP" | tr ':' '\n' | grep -o 'junit-platform-engine-[0-9][^/]*\.jar' | head -1 | sed -E 's/junit-platform-engine-(.*)\.jar/\1/')"
LAUNCHER="$M2/org/junit/platform/junit-platform-launcher/$PLATFORM/junit-platform-launcher-$PLATFORM.jar"
if [ ! -e "$LAUNCHER" ]; then
  (cd "$LAB" && ./mvnw -q dependency:get "-Dartifact=org.junit.platform:junit-platform-launcher:$PLATFORM")
fi
CP="$CP:$LAUNCHER"

rm -rf out/classes out/gen out/jacoco-*.exec
PROBLEMS="../s2/problem/LongMethod.java ../s2/problem/DuplicatedCode.java ../s2/problem/HiddenDependency.java"
javac --release 25 -encoding UTF-8 -g -d out/classes/problem $PROBLEMS
javac --release 25 -encoding UTF-8 -g -d out/classes/solution solution/*.java
javac --release 25 -encoding UTF-8 -g -d out/classes/step1 steps/step1/*.java
javac --release 25 -encoding UTF-8 -g -d out/classes/step2 steps/step2/*.java

# 같은 테스트 파일을 대상 패키지만 바꿔 컴파일한다. 테스트 본문은 한 글자도 바꾸지 않는다
tests_for() { # $1 대상 패키지, 나머지 테스트 파일
  local target="$1"; shift
  mkdir -p "out/gen/$target"
  for f in "$@"; do sed "s/^import problem\./import $target./" "$f" > "out/gen/$target/$(basename "$f")"; done
  javac --release 25 -encoding UTF-8 -g -d "out/classes/test-$target" -cp "$(jpath "out/classes/$target:$CP")" "out/gen/$target"/*.java test/RunTests.java
}
tests_for problem test/LongMethodTest.java test/DuplicatedCodeTest.java test/HiddenDependencyTest.java test/HiddenDependencyPinnedDateTest.java
tests_for step1 test/DuplicatedCodeTest.java
tests_for step2 test/DuplicatedCodeTest.java
tests_for solution test/LongMethodTest.java test/DuplicatedCodeTest.java test/HiddenDependencyTest.java test/HiddenDependencyClockTest.java

run() { # $1 대상 패키지, $2 표시 이름, 나머지 테스트 클래스
  local target="$1" label="$2"; shift 2
  java "-javaagent:$(jpath "$JACOCO_AGENT")=destfile=out/jacoco-$target.exec,includes=$target.*" \
    -cp "$(jpath "out/classes/$target:out/classes/test-$target:$CP")" check.RunTests "$label" "$@"
}
{
  run problem "고치기 전 problem" check.LongMethodTest check.DuplicatedCodeTest check.HiddenDependencyTest
  run step1 "걸음 1 step1" check.DuplicatedCodeTest
  run step2 "걸음 2 step2" check.DuplicatedCodeTest
  run solution "고친 뒤 solution" check.LongMethodTest check.DuplicatedCodeTest check.HiddenDependencyTest
  run solution "고친 뒤 새 테스트" check.HiddenDependencyClockTest
  # 날짜를 박은 테스트는 12월 10일이 아닌 날에 실패하는 것이 맞다. 실패를 기록만 하고 멈추지 않는다
  run problem "날짜를 박은 테스트 problem" check.HiddenDependencyPinnedDateTest || true
} | tee out/verify.txt

# 메서드별 복잡도: 2교시와 같은 도구(JaCoCo, 실습 저장소 tools/complexity.mjs)로 잰다
for t in problem solution; do
  java -cp "$(jpath "$JACOCO_CP")" ../s2/tools/JacocoXml.java out/jacoco-$t.exec out/classes/$t . out/jacoco-$t.xml
  node "$LAB/tools/complexity.mjs" --file out/jacoco-$t.xml > out/complexity-$t.md
done
grep -E "LongMethod \| returnBook" out/complexity-problem.md out/complexity-solution.md
