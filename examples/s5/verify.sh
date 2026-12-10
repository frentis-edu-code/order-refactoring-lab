#!/usr/bin/env bash
# 5교시 예제 확인: 2교시 문제 코드와 5교시 개선 코드를 같은 입력으로 돌려 비교하고, 이론 장의 프록시 동작을 실행으로 확인한다.
# 결과: out/check.txt
set -euo pipefail
cd "$(dirname "$0")"
. ../env.sh
lab_classpath

rm -rf out/classes
javac --release 25 -encoding UTF-8 -d out/classes -cp "$(jpath "$CP")" ../s2/problem/EmptyCatchBlock.java ../s2/problem/CodeScattering.java solution/*.java check/*.java
{
  echo "== check.CheckSolutions"
  java -cp "$(jpath "out/classes:$CP")" check.CheckSolutions
  echo
  echo "== check.ProxyCheck"
  java -cp "$(jpath "out/classes:$CP")" check.ProxyCheck
} 2>&1 | sed -E 's/^[0-9:.]+ \[main\] //' | tee out/check.txt
grep -q "^모두 통과$" out/check.txt
