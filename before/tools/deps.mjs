#!/usr/bin/env node
// jdeps로 target/classes의 패키지 간 의존을 뽑아 Mermaid graph LR로 출력한다. 외부 패키지가 필요 없다.
// mvnw package (또는 verify)로 target/classes를 먼저 만들어 두어야 한다.
// JDK는 JAVA_HOME이 있으면 그것을, 없으면 PATH의 jdeps를 쓴다.
//
// 사용법: node tools/deps.mjs [--classes 경로] [--no-external]
//   --classes 경로   분석할 클래스 폴더 (기본값 target/classes)
//   --no-external    스프링·JDBC 같은 외부 의존 노드를 빼고 프로젝트 패키지만 그린다

import { execFileSync } from 'node:child_process';
import { existsSync } from 'node:fs';
import { join } from 'node:path';

const args = process.argv.slice(2);
const option = (name) => {
  const i = args.indexOf(name);
  return i >= 0 ? args[i + 1] : undefined;
};
const classesDir = option('--classes') ?? 'target/classes';
const withExternal = !args.includes('--no-external');
const ROOT = 'com.example.shop';

if (!existsSync(classesDir)) {
  console.error(`${classesDir} 폴더가 없습니다. 먼저 mvnw verify (macOS는 ./mvnw verify)를 실행하세요.`);
  process.exit(1);
}

const exe = process.platform === 'win32' ? 'jdeps.exe' : 'jdeps';
const jdeps = process.env.JAVA_HOME ? join(process.env.JAVA_HOME, 'bin', exe) : exe;

let output;
try {
  output = execFileSync(jdeps, ['-verbose:package', '-include', 'com\\.example\\.shop.*', classesDir], {
    encoding: 'utf8',
    stdio: ['ignore', 'pipe', 'pipe'],
    maxBuffer: 64 * 1024 * 1024,
  });
} catch (e) {
  console.error(`jdeps 실행에 실패했습니다(${jdeps}). JAVA_HOME 설정을 확인하세요.\n${e.message}`);
  process.exit(1);
}

// 외부 패키지는 의미 단위로 묶는다. 묶음에 속하지 않는 java.* 등은 그리지 않는다.
const externalGroup = (pkg) => {
  if (pkg.startsWith('org.springframework.jdbc')) return 'Spring JDBC';
  if (pkg.startsWith('org.springframework.transaction')) return 'Spring TX';
  if (pkg.startsWith('org.springframework') || pkg.startsWith('org.aspectj')) return 'Spring';
  if (pkg === 'java.sql' || pkg === 'javax.sql') return 'JDBC API';
  return null;
};
const shortName = (pkg) => (pkg === ROOT ? 'app' : pkg.slice(ROOT.length + 1));
const nodeId = (label) => label.replace(/[^A-Za-z0-9]/g, '_');

const edges = new Map();
for (const raw of output.split('\n')) {
  const m = /^\s+(\S+)\s+->\s+(\S+)\s+\S+/.exec(raw);
  if (!m) continue;
  const [, from, to] = m;
  if (!from.startsWith(ROOT) || from === to) continue;
  let target;
  if (to.startsWith(ROOT)) {
    target = shortName(to);
  } else if (withExternal) {
    target = externalGroup(to);
  }
  if (!target) continue;
  edges.set(`${shortName(from)}\u0000${target}`, [shortName(from), target]);
}

const internal = new Set([...edges.values()].flat().filter((l) => !['Spring', 'Spring JDBC', 'Spring TX', 'JDBC API'].includes(l)));
const lines = ['graph LR'];
for (const [from, to] of [...edges.values()].sort((a, b) => a[0].localeCompare(b[0]) || a[1].localeCompare(b[1]))) {
  const toLabel = internal.has(to) ? `${nodeId(to)}["${to}"]` : `${nodeId(to)}(["${to}"])`;
  lines.push(`  ${nodeId(from)}["${from}"] --> ${toLabel}`);
}
console.log('```mermaid');
console.log(lines.join('\n'));
console.log('```');
