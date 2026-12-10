#!/usr/bin/env bash
# 1교시 예제 확인: 문제 코드와 개선 코드를 같은 입력으로 돌려 결과를 비교하고,
# 리스코프 치환 원칙 개선 코드가 참고 도서를 대출 목록에 넣는 코드를 컴파일 단계에서 막는지 본다.
set -euo pipefail
cd "$(dirname "$0")"
. ../env.sh

rm -rf out && mkdir -p out/bad
javac -encoding UTF-8 -d out problem/*.java solution/*.java ai/*.java check/CheckS1.java
java -cp out check.CheckS1
cp check/LspCompileError.java.txt out/bad/LspCompileError.java
if javac -encoding UTF-8 -cp out -d out/bad out/bad/LspCompileError.java 2> out/bad/error.txt; then
  echo "실패  LspViolation 컴파일 오류 : 참고 도서가 대출 목록에 들어감"
  exit 1
fi
echo "통과  LspViolation 컴파일 오류 : $(grep -m1 'error' out/bad/error.txt)"
