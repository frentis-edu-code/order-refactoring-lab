#!/usr/bin/env bash
# 2교시 예제 확인: 문제 코드를 확인 코드로 실행하고, 그동안 JaCoCo로 메서드별 복잡도와 커버리지를 잰다.
# 결과: out/check.txt(확인), out/complexity.md(측정 표)
set -euo pipefail
cd "$(dirname "$0")"
. ../env.sh
lab_classpath
use_jacoco

rm -rf out/classes out/jacoco.exec
javac --release 25 -encoding UTF-8 -g -d out/classes -cp "$(jpath "$CP")" problem/*.java check/*.java
java "-javaagent:$(jpath "$JACOCO_AGENT")=destfile=out/jacoco.exec,includes=problem.*" -cp "$(jpath "out/classes:$CP")" check.CheckProblems | tee out/check.txt
java -cp "$(jpath "$JACOCO_CP")" tools/JacocoXml.java out/jacoco.exec out/classes/problem . out/jacoco.xml
node "$LAB/tools/complexity.mjs" --file out/jacoco.xml | tee out/complexity.md
