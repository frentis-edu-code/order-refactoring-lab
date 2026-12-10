#!/usr/bin/env bash
# 6교시 예제 확인: 2교시 문제 코드(../s2/problem/DivergentChange.java)와 6교시 개선 코드를 함께 컴파일하고,
# 같은 대출에 같은 연체료를 내는지, 저장소를 바꿔 꽂아도 같은지, 의존 방향이 맞는지(ArchUnit) 확인한다.
# 결과: out/check.txt
set -euo pipefail
cd "$(dirname "$0")"
. ../env.sh
lab_classpath

rm -rf out/classes
javac --release 25 -encoding UTF-8 -Xlint:all,-auxiliaryclass -Werror -d out/classes -cp "$(jpath "$CP")" ../s2/problem/DivergentChange.java solution/*.java check/*.java theory/*.java
java -cp "$(jpath "out/classes:$CP")" solution.CheckS6 | tee out/check.txt
