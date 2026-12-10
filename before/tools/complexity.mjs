#!/usr/bin/env node
// JaCoCo 보고서(target/site/jacoco/jacoco.xml)에서 메서드별 순환 복잡도(CC), 줄 수, 줄 커버리지를 뽑아
// 복잡도 내림차순 Markdown 표로 출력한다. 외부 패키지가 필요 없다.
//
// 사용법: node tools/complexity.mjs [--json] [--top N] [--file 경로]
//   --json      Markdown 표 대신 JSON 배열 출력
//   --top N     상위 N개만 출력
//   --file 경로 jacoco.xml 위치 (기본값 target/site/jacoco/jacoco.xml)

import { existsSync, readFileSync } from 'node:fs';

const args = process.argv.slice(2);
const option = (name) => {
  const i = args.indexOf(name);
  return i >= 0 ? args[i + 1] : undefined;
};
const asJson = args.includes('--json');
const top = option('--top') ? Number(option('--top')) : Infinity;
const file = option('--file') ?? 'target/site/jacoco/jacoco.xml';

if (!existsSync(file)) {
  console.error(`${file} 파일이 없습니다. 먼저 mvnw verify (macOS는 ./mvnw verify)를 실행하세요.`);
  process.exit(1);
}

const decode = (s) => s.replaceAll('&lt;', '<').replaceAll('&gt;', '>').replaceAll('&quot;', '"').replaceAll('&amp;', '&');

const counter = (xml, type) => {
  const m = new RegExp(`<counter type="${type}" missed="(\\d+)" covered="(\\d+)"/>`).exec(xml);
  return m ? { missed: Number(m[1]), covered: Number(m[2]) } : { missed: 0, covered: 0 };
};

const xml = readFileSync(file, 'utf8');
const rows = [];

for (const [, rawClass, classBody] of xml.matchAll(/<class name="([^"]*)" sourcefilename="[^"]*">(.*?)<\/class>/gs)) {
  const className = decode(rawClass).replaceAll('/', '.').replace(/^com\.example\.shop\./, '');
  const simpleName = className.slice(className.lastIndexOf('.') + 1);
  for (const [, rawName, , line, body] of classBody.matchAll(/<method name="([^"]*)" desc="([^"]*)"(?: line="(\d+)")?>(.*?)<\/method>/gs)) {
    const name = decode(rawName);
    const cc = counter(body, 'COMPLEXITY');
    const lines = counter(body, 'LINE');
    const lineTotal = lines.missed + lines.covered;
    rows.push({
      class: className,
      method: name === '<init>' ? simpleName + ' (생성자)' : name,
      line: line ? Number(line) : null,
      complexity: cc.missed + cc.covered,
      lines: lineTotal,
      lineCoverage: lineTotal === 0 ? null : Math.round((lines.covered / lineTotal) * 100),
    });
  }
}

rows.sort((a, b) => b.complexity - a.complexity || b.lines - a.lines || a.class.localeCompare(b.class));
const shown = rows.slice(0, top);

if (asJson) {
  console.log(JSON.stringify(shown, null, 2));
} else {
  console.log('| 순위 | 클래스 | 메서드 | 시작 줄 | CC | 줄 수 | 줄 커버리지 |');
  console.log('|---:|---|---|---:|---:|---:|---:|');
  shown.forEach((r, i) => {
    const coverage = r.lineCoverage === null ? '-' : `${r.lineCoverage}%`;
    console.log(`| ${i + 1} | ${r.class} | ${r.method} | ${r.line ?? '-'} | ${r.complexity} | ${r.lines} | ${coverage} |`);
  });
  const over = rows.filter((r) => r.complexity >= 10).length;
  console.log('');
  console.log(`메서드 ${rows.length}개, 최대 CC ${rows[0]?.complexity ?? 0}, CC 10 이상 ${over}개`);
}
