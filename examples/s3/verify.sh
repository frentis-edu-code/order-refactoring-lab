#!/usr/bin/env bash
# 3교시 예제 확인: 경계값 오류 예제의 테스트를 교재 순서대로 네 번 돌린다.
# 앞의 두 번은 BUILD FAILURE가 기대한 결과다. 줄마다 Tests run 요약과 빌드 결과만 보여 준다.
set -uo pipefail
cd "$(dirname "$0")"
. ../env.sh

step() { # $1 설명, 나머지 mvnw 인자
  local label="$1"; shift
  echo "== $label"
  "$LAB/mvnw" -B -f pom.xml test "$@" 2>&1 | grep -E "^\[(INFO|ERROR|WARNING)\] (Tests run:|BUILD)" | grep -v " -- in " | sort -u
}
step "예제 3: 같은 코드, 두 테스트. 규칙에서 가져온 7일 행만 실패" -Dtest=problem.OffByOneErrorTest
step "예제 4: 꺼 둔 테스트를 켜고 돌림" -Dtest=problem.OffByOneErrorBaselineTest "-DargLine=-Djunit.jupiter.conditions.deactivate=org.junit.*DisabledCondition"
step "예제 4: 이유를 달아 꺼 둔 상태" -Dtest=problem.OffByOneErrorBaselineTest
step "예제 5: 고친 코드, 다시 켠 테스트" -Dtest=solution.OffByOneErrorTest
