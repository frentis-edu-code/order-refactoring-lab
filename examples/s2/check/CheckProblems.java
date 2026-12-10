package check;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.h2.jdbcx.JdbcDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import problem.CodeScattering;
import problem.DivergentChange;
import problem.DuplicatedCode;
import problem.EmptyCatchBlock;
import problem.HiddenDependency;
import problem.LongMethod;

/** examples/s2/problem의 여섯 파일이 예제 세계 값대로 동작하는지 확인한다. 하나라도 어긋나면 종료 코드 1. */
public class CheckProblems {

    static int failures = 0;

    static void expect(String name, Object expected, Object actual) {
        boolean ok = expected.equals(actual);
        if (!ok) failures++;
        System.out.printf("%s %s: 기대 %s, 실제 %s%n", ok ? "OK  " : "FAIL", name, expected, actual);
    }

    public static void main(String[] args) {
        LocalDate dec11 = LocalDate.of(2026, 12, 11);

        // 긴 메서드: 열흘 연체한 프리미엄 회원, 예약자 한 명
        LongMethod longMethod = new LongMethod();
        longMethod.add(new LongMethod.Loan(1, 42, "한빛", "010-0000-0000", true, LocalDate.of(2026, 12, 1)));
        longMethod.reserve(42, "다온");
        LongMethod.Receipt receipt = longMethod.returnBook(1, dec11);
        expect("LongMethod 연체료(10일, 프리미엄)", 1500, receipt.fee());
        expect("LongMethod 대출 정지", true, receipt.suspended());
        expect("LongMethod 정지 끝나는 날", LocalDate.of(2026, 12, 21), longMethod.suspendedUntil("한빛"));
        expect("LongMethod 보낸 문자 수", 2, longMethod.sentMessages().size());
        longMethod.add(new LongMethod.Loan(2, 7, "다온", null, false, LocalDate.of(2026, 12, 8)));
        LongMethod.Receipt shortLate = longMethod.returnBook(2, dec11);
        expect("LongMethod 연체료(3일)", 900, shortLate.fee());
        expect("LongMethod 정지 없음(3일)", false, shortLate.suspended());

        // 중복 코드: 반납과 미리 보기가 같은 금액
        DuplicatedCode dup = new DuplicatedCode();
        for (int days : new int[] {0, 3, 40}) {
            for (boolean premium : new boolean[] {false, true}) {
                DuplicatedCode.Loan loan = new DuplicatedCode.Loan(days, premium, days);
                expect("DuplicatedCode 미리 보기 = 반납(" + days + "일, " + (premium ? "프리미엄" : "일반") + ")",
                        dup.previewFee(loan), dup.returnBook(loan).fee());
            }
        }
        expect("DuplicatedCode 상한(40일)", 10_000, dup.previewFee(new DuplicatedCode.Loan(9, false, 40)));

        // 숨은 의존성: 같은 대출도 돌리는 날에 따라 금액이 달라진다
        HiddenDependency hidden = new HiddenDependency();
        LocalDate due = LocalDate.of(2026, 12, 10);
        int expectedToday = (int) Math.min(Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(due, LocalDate.now())) * 300, 10_000);
        expect("HiddenDependency 오늘(" + LocalDate.now() + ") 기준 연체료", expectedToday, hidden.lateFee(new HiddenDependency.Loan(1, false, due)));
        expect("HiddenDependency 기한이 오늘이면 0원", 0, hidden.lateFee(new HiddenDependency.Loan(2, false, LocalDate.now())));

        // 빈 catch 블록: 문자 발송이 실패해도 반납은 끝나고, 실패는 어디에도 남지 않는다
        List<String> sent = new ArrayList<>();
        EmptyCatchBlock emptyCatch = new EmptyCatchBlock((phone, text) -> {
            if (phone == null) throw new IllegalArgumentException("전화번호 없음");
            sent.add(text);
        });
        emptyCatch.returnBook(new EmptyCatchBlock.Loan(1, "한빛", null));
        expect("EmptyCatchBlock 반납은 끝남", true, emptyCatch.isReturned(1));
        expect("EmptyCatchBlock 보낸 문자 없음", 0, sent.size());

        // 코드 분산: 세 메서드가 모두 측정 로그를 남긴다(로그는 표준 출력에 보인다)
        CodeScattering scattering = new CodeScattering();
        long id = scattering.borrow(42, true, LocalDate.of(2026, 11, 20));
        expect("CodeScattering 연장한 반납 기한", LocalDate.of(2026, 12, 18), scattering.extend(id));
        expect("CodeScattering 연체료(5일, 프리미엄)", 750, scattering.returnBook(id, LocalDate.of(2026, 12, 23)));

        // 뒤엉킨 변경: 규칙 계산과 SQL이 한 메서드에 있다. 메모리 DB로 확인
        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:loan;DB_CLOSE_DELAY=-1");
        JdbcTemplate jdbc = new JdbcTemplate(ds);
        jdbc.execute("CREATE TABLE loan (id BIGINT PRIMARY KEY, due_date DATE, premium BOOLEAN, returned_on DATE, fee INT)");
        jdbc.update("INSERT INTO loan (id, due_date, premium) VALUES (1, DATE '2026-12-01', FALSE)");
        int fee = new DivergentChange(jdbc).returnBook(1, dec11);
        expect("DivergentChange 연체료(10일)", 3000, fee);
        expect("DivergentChange 저장한 연체료", 3000, jdbc.queryForObject("SELECT fee FROM loan WHERE id = 1", Integer.class));

        System.out.println(failures == 0 ? "모두 통과" : failures + "건 실패");
        System.exit(failures == 0 ? 0 : 1);
    }
}
