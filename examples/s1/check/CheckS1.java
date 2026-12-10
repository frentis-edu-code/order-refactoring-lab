package check;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 1교시 예제 확인. 문제 코드와 개선 코드가 같은 입력에 같은 결과를 내는지 본다.
 * AI 제안(ai/SrpViolation)은 연체료 규칙표와 비교해 어긋나는 경우를 보인다.
 * 기대와 다르면 종료 코드 1.
 */
public class CheckS1 {

    static int failures = 0;
    static final LocalDate TODAY = LocalDate.of(2026, 12, 11);

    static void expect(String name, boolean ok, String detail) {
        System.out.println((ok ? "통과  " : "실패  ") + name + " : " + detail);
        if (!ok) failures++;
    }

    public static void main(String[] args) {
        mysteriousName();
        magicNumber();
        srp();
        aiProposal();
        ocp();
        lsp();
        isp();
        dip();
        System.out.println(failures == 0 ? "모두 기대대로" : "기대와 다름 " + failures + "건");
        System.exit(failures == 0 ? 0 : 1);
    }

    static void mysteriousName() {
        List<problem.MysteriousName.Loan> a = new ArrayList<>();
        List<solution.MysteriousName.Loan> b = new ArrayList<>();
        for (int d = -3; d <= 3; d++) {
            a.add(new problem.MysteriousName.Loan("책" + d, TODAY.plusDays(d)));
            b.add(new solution.MysteriousName.Loan("책" + d, TODAY.plusDays(d)));
        }
        List<String> x = new problem.MysteriousName().getThem(a, TODAY).stream().map(problem.MysteriousName.Loan::title).toList();
        List<String> y = new solution.MysteriousName().overdueLoans(b, TODAY).stream().map(solution.MysteriousName.Loan::title).toList();
        expect("MysteriousName", x.equals(y), "연체 목록 " + y);
    }

    static void magicNumber() {
        var p = new problem.MagicNumber();
        var s = new solution.MagicNumber();
        int same = 0, total = 0;
        for (int day = 0; day <= 90; day++) {
            for (boolean premium : new boolean[] {false, true}) {
                LocalDate borrowed = TODAY.minusDays(day);
                total++;
                if (p.lateFee(new problem.MagicNumber.Loan(borrowed, premium), TODAY)
                        == s.lateFee(new solution.MagicNumber.Loan(borrowed, premium), TODAY)) same++;
            }
        }
        List<String> titles = new ArrayList<>();
        for (int i = 0; i < 500; i++) titles.add("자바 " + i);
        boolean search = p.search(titles, "자바").equals(s.search(titles, "자바"));
        boolean retry = p.smsRetryWait() == s.smsRetryWait();
        expect("MagicNumber", same == total && search && retry, "연체료 " + same + "/" + total + "건 같음, 검색 " + search + ", 재발송 대기 " + retry);
    }

    /** 연체료 규칙표: 하루 300원, 프리미엄 회원은 반값, 반값 뒤에 한 건 최대 10,000원 */
    static int feeByRule(long daysLate, boolean premium) {
        int fee = (int) Math.max(daysLate, 0) * 300;
        if (premium) fee = fee / 2;
        return Math.min(fee, 10_000);
    }

    static void srp() {
        int same = 0, total = 0, rule = 0;
        for (int late = -5; late <= 90; late++) {
            for (boolean premium : new boolean[] {false, true}) {
                List<String> logA = new ArrayList<>();
                List<String> logB = new ArrayList<>();
                problem.SrpViolation.Db dbA = (sql, a) -> logA.add(sql + List.of(a));
                problem.SrpViolation.Sms smsA = (ph, t) -> logA.add(ph + t);
                solution.SrpViolation.Db dbB = (sql, a) -> logB.add(sql + List.of(a));
                solution.SrpViolation.Sms smsB = (ph, t) -> logB.add(ph + t);
                var a = new problem.SrpViolation.ReturnService(dbA, smsA);
                var b = new solution.SrpViolation.ReturnService(
                        new solution.SrpViolation.LateFeePolicy(),
                        new solution.SrpViolation.ReturnRecords(dbB),
                        new solution.SrpViolation.ReturnNotice(smsB));
                LocalDate due = TODAY.minusDays(late);
                int fa = a.returnBook(new problem.SrpViolation.Loan(7, "010", due, premium), TODAY);
                int fb = b.returnBook(new solution.SrpViolation.Loan(7, "010", due, premium), TODAY);
                total++;
                if (fa == fb && logA.equals(logB)) same++;
                if (fb == feeByRule(late, premium)) rule++;
            }
        }
        expect("SrpViolation", same == total && rule == total, "반환값과 DB, 문자 호출 " + same + "/" + total + "건 같음, 규칙표와 " + rule + "/" + total + "건 같음");
    }

    static void aiProposal() {
        var ai = new ai.SrpViolation.LateFeePolicy();
        var sol = new solution.SrpViolation.LateFeePolicy();
        List<String> wrong = new ArrayList<>();
        int total = 0, plainSame = 0, plainTotal = 0;
        for (int late = -5; late <= 90; late++) {
            for (boolean premium : new boolean[] {false, true}) {
                LocalDate due = TODAY.minusDays(late);
                int got = ai.fee(new ai.SrpViolation.Loan(7, "010", due, premium), TODAY);
                int want = feeByRule(late, premium);
                total++;
                if (got != want) wrong.add((premium ? "프리미엄 " : "일반 ") + late + "일: 규칙 " + want + "원, 제안 " + got + "원");
                if (!premium) {
                    plainTotal++;
                    if (got == sol.fee(new solution.SrpViolation.Loan(7, "010", due, false), TODAY)) plainSame++;
                }
            }
        }
        // 일수 계산(toEpochDay 뺄셈)은 일반 회원 전 구간에서 개선 코드와 같아야 하고, 규칙 위반은 프리미엄 회원에서만 나와야 한다
        boolean onlyPremium = wrong.stream().allMatch(w -> w.startsWith("프리미엄"));
        expect("ai/SrpViolation 일수 계산", plainSame == plainTotal, "일반 회원 " + plainSame + "/" + plainTotal + "건 개선 코드와 같음");
        expect("ai/SrpViolation 규칙 위반", !wrong.isEmpty() && onlyPremium, total + "건 중 " + wrong.size() + "건 어긋남. 예: " + wrong.stream().filter(w -> w.contains(" 50일")).findFirst().orElse(""));
    }

    static void ocp() {
        List<String> a = new ArrayList<>();
        List<String> b = new ArrayList<>();
        var pa = new problem.OcpViolation.ReturnNotice((addr, t) -> a.add(addr + " " + t));
        var sb = new solution.OcpViolation.ReturnNotice((addr, t) -> b.add(addr + " " + t));
        pa.send(new problem.OcpViolation.Member("김", problem.OcpViolation.Channel.SMS, "010-1", "k@x"), "반납 완료");
        pa.send(new problem.OcpViolation.Member("이", problem.OcpViolation.Channel.EMAIL, "010-2", "l@x"), "반납 완료");
        sb.send(new solution.OcpViolation.Member("김", solution.OcpViolation.Channel.SMS, "010-1", "k@x"), "반납 완료");
        sb.send(new solution.OcpViolation.Member("이", solution.OcpViolation.Channel.EMAIL, "010-2", "l@x"), "반납 완료");
        boolean same = a.equals(b);
        sb.send(new solution.OcpViolation.Member("박", solution.OcpViolation.Channel.KAKAO, "010-3", "p@x"), "반납 완료");
        expect("OcpViolation", same && b.get(2).startsWith("kakao:010-3"), "문자와 메일은 같음, 새 채널 " + b.get(2));
    }

    static void lsp() {
        var pc = new problem.LspViolation.Checkout();
        var sc = new solution.LspViolation.Checkout();
        var x = pc.lendAll(List.of(new problem.LspViolation.Book("자바"), new problem.LspViolation.Book("SQL")), TODAY);
        var y = sc.lendAll(List.of(new solution.LspViolation.Book("자바"), new solution.LspViolation.Book("SQL")), TODAY);
        boolean same = x.toString().replace("problem", "").equals(y.toString().replace("solution", ""))
                && x.get(0).dueDate().equals(TODAY.plusDays(14));
        String thrown = "예외 없음";
        try {
            pc.lendAll(List.of(new problem.LspViolation.Book("자바"), new problem.LspViolation.ReferenceBook("백과사전")), TODAY);
        } catch (UnsupportedOperationException e) {
            thrown = "UnsupportedOperationException: " + e.getMessage();
        }
        expect("LspViolation", same && thrown.startsWith("Unsupported"), "책만 담으면 같음, 문제 코드에 참고 도서를 섞으면 " + thrown);
    }

    static void isp() {
        List<String> a = new ArrayList<>();
        List<String> b = new ArrayList<>();
        var storeA = new problem.IspViolation.MemoryLoanStore();
        var storeB = new solution.IspViolation.MemoryLoans();
        for (int d = -2; d <= 2; d++) {
            storeA.save(new problem.IspViolation.Loan(d, "010-" + d, TODAY.plusDays(d)));
            storeB.save(new solution.IspViolation.Loan(d, "010-" + d, TODAY.plusDays(d)));
        }
        int na = new problem.IspViolation.OverdueReminder(storeA, (p, t) -> a.add(p + t)).remind(TODAY);
        int nb = new solution.IspViolation.OverdueReminder(storeB, (p, t) -> b.add(p + t)).remind(TODAY);
        // 개선 코드에서는 테스트용 가짜 저장소를 한 줄로 만든다
        solution.IspViolation.OverdueLoans fake = today -> List.of(new solution.IspViolation.Loan(1, "010-9", today.minusDays(1)));
        int nf = new solution.IspViolation.OverdueReminder(fake, (p, t) -> {}).remind(TODAY);
        expect("IspViolation", na == nb && a.equals(b) && nf == 1, "연체 안내 " + nb + "건 같음, 가짜 저장소 한 줄로 " + nf + "건");
    }

    static void dip() {
        var daoA = new problem.DipViolation.MySqlLoanDao();
        daoA.update(new problem.DipViolation.Loan(1, TODAY.minusDays(3), null));
        var repoB = new solution.DipViolation.MySqlLoanRepository();
        repoB.save(new solution.DipViolation.Loan(1, TODAY.minusDays(3), null));
        var ra = new problem.DipViolation.ReturnService(daoA).returnBook(1, TODAY);
        var rb = new solution.DipViolation.ReturnService(repoB).returnBook(1, TODAY);
        boolean same = Objects.equals(ra.returnedOn(), rb.returnedOn()) && ra.id() == rb.id();
        // 개선 코드의 ReturnService는 DB 없이 메모리 저장소로도 돌아간다
        var memory = new java.util.HashMap<Long, solution.DipViolation.Loan>();
        memory.put(2L, new solution.DipViolation.Loan(2, TODAY, null));
        solution.DipViolation.LoanRepository fake = new solution.DipViolation.LoanRepository() {
            public solution.DipViolation.Loan findById(long id) { return memory.get(id); }
            public void save(solution.DipViolation.Loan loan) { memory.put(loan.id(), loan); }
        };
        new solution.DipViolation.ReturnService(fake).returnBook(2, TODAY);
        expect("DipViolation", same && TODAY.equals(memory.get(2L).returnedOn()), "반납 결과 같음, 메모리 저장소로도 반납 " + memory.get(2L).returnedOn());
    }
}
