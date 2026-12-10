# 교시별 verify.sh가 함께 읽는 설정. 직접 실행하지 않고, 교시 폴더에서 `. ../env.sh`로 읽는다.
# 예제는 실습 저장소 before 폴더의 라이브러리를 빌려 쓰므로, before에서 ./mvnw verify를 먼저 한 번 실행해 둔다.

HERE="$(pwd)"
if [ -d "$HERE/../../before" ]; then
  LAB="$(cd "$HERE/../../before" && pwd)"
else
  LAB="$(cd "$HERE/../../labs/order-refactoring-lab/before" && pwd)"
fi
M2="${M2:-$HOME/.m2/repository}"

if [ -z "${JAVA_HOME:-}" ] && command -v mise >/dev/null 2>&1; then
  JAVA_HOME="$(mise where java@temurin-25 2>/dev/null || true)"
fi
if [ -n "${JAVA_HOME:-}" ]; then
  export JAVA_HOME
  export PATH="$JAVA_HOME/bin:$PATH"
fi
if ! java -version 2>&1 | grep -q 'version "25'; then
  echo "Java 25가 필요합니다. java -version의 첫 줄을 확인하세요"
  exit 1
fi

# Windows(Git Bash)에서는 java에 넘기는 경로와 경로 목록을 C:\...;C:\... 꼴로 바꾼다
case "$(uname -s)" in
  MINGW* | MSYS* | CYGWIN*) WIN=1 ;;
  *) WIN= ;;
esac
jpath() {
  if [ -n "$WIN" ]; then cygpath -w -p "$1"; else printf '%s' "$1"; fi
}

need() {
  for f in "$@"; do
    if [ ! -e "$f" ]; then
      echo "없음: $f"
      echo "before 폴더에서 ./mvnw verify를 먼저 한 번 실행하세요"
      exit 1
    fi
  done
}

# before의 의존성(Spring, H2, JUnit 등) 목록. 처음 한 번 out/classpath.txt로 만든다
lab_classpath() {
  mkdir -p out
  if [ ! -s out/classpath.txt ]; then
    (cd "$LAB" && ./mvnw -q dependency:build-classpath "-Dmdep.outputFile=$(jpath "$HERE/out/classpath.txt")")
  fi
  CP="$(cat out/classpath.txt)"
  if [ -n "$WIN" ]; then CP="$(cygpath -u -p "$CP")"; fi
}

# 메서드별 복잡도를 재는 JaCoCo. before의 빌드가 내려받아 둔 것을 쓴다
newest() { ls -d "$M2/$1"/*/ | sort -V | tail -1; }
use_jacoco() {
  local jc="$M2/org/jacoco"
  JACOCO_AGENT="$jc/org.jacoco.agent/0.8.16/org.jacoco.agent-0.8.16-runtime.jar"
  need "$JACOCO_AGENT" "$jc/org.jacoco.core/0.8.16/org.jacoco.core-0.8.16.jar" "$jc/org.jacoco.report/0.8.16/org.jacoco.report-0.8.16.jar"
  local asm asm_commons asm_tree
  asm="$(newest org/ow2/asm/asm)"; asm_commons="$(newest org/ow2/asm/asm-commons)"; asm_tree="$(newest org/ow2/asm/asm-tree)"
  JACOCO_CP="$jc/org.jacoco.core/0.8.16/org.jacoco.core-0.8.16.jar:$jc/org.jacoco.report/0.8.16/org.jacoco.report-0.8.16.jar:$(ls "$asm"*.jar | head -1):$(ls "$asm_commons"*.jar | head -1):$(ls "$asm_tree"*.jar | head -1)"
}
