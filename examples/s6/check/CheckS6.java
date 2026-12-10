package solution;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.h2.jdbcx.JdbcDataSource;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * examples/s6 확인. 개선 코드의 package-private 타입을 만들어야 해서 solution 패키지에 둔다.
 * 1. 문제와 해결이 같은 대출에 같은 연체료를 돌려주고 같은 값을 DB에 남기는지(예제 세계 값으로 기대값을 정함)
 * 2. 반납 흐름은 그대로 두고 저장소만 메모리로 바꿔 꽂아도 같은 결과인지(DB 교체 영향 범위)
 * 3. ArchUnit으로 의존 방향: 해결은 JDBC를 어댑터만 알고, 문제는 반납 흐름이 JDBC를 안다
 * 하나라도 어긋나면 종료 코드 1.
 */
public class CheckS6 {

    static int failures = 0;

    static void expect(String name, Object expected, Object actual) {
        boolean ok = expected.equals(actual);
        if (!ok) failures++;
        System.out.printf("%s %s: 기대 %s, 실제 %s%n", ok ? "OK  " : "FAIL", name, expected, actual);
    }

    record Case(String name, LocalDate due, boolean premium, int fee) {}

    static final LocalDate DEC11 = LocalDate.of(2026, 12, 11);

    /** 기대값은 코드가 아니라 예제 세계 규칙(하루 300원, 프리미엄 반값, 한 건 최대 10,000원)에서 셈했다 */
    static final Case[] CASES = {
        new Case("10일 연체, 일반", LocalDate.of(2026, 12, 1), false, 3_000),
        new Case("10일 연체, 프리미엄", LocalDate.of(2026, 12, 1), true, 1_500),
        new Case("40일 연체, 일반(12,000원이 상한에 걸림)", LocalDate.of(2026, 11, 1), false, 10_000),
        new Case("101일 연체, 프리미엄(15,150원이 상한에 걸림)", LocalDate.of(2026, 9, 1), true, 10_000),
        new Case("기한 당일 반납", DEC11, false, 0),
        new Case("기한 전 반납", LocalDate.of(2026, 12, 20), false, 0),
    };

    static JdbcTemplate freshDb(String name) {
        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:" + name + ";DB_CLOSE_DELAY=-1");
        JdbcTemplate jdbc = new JdbcTemplate(ds);
        jdbc.execute("CREATE TABLE loan (id BIGINT PRIMARY KEY, due_date DATE, premium BOOLEAN, returned_on DATE, fee INT)");
        for (int i = 0; i < CASES.length; i++) {
            jdbc.update("INSERT INTO loan (id, due_date, premium) VALUES (?, ?, ?)", i + 1, CASES[i].due(), CASES[i].premium());
        }
        return jdbc;
    }

    /** 저장소를 바꿔 꽂는 시범. 반납 흐름(DivergentChange)과 연체료 규칙은 한 줄도 고치지 않는다 */
    static class MemoryLoanRepository implements LoanRepository {
        final Map<Long, Loan> rows = new HashMap<>();
        final Map<Long, Integer> fees = new HashMap<>();

        @Override
        public Loan findById(long loanId) {
            return rows.get(loanId);
        }

        @Override
        public void saveReturn(long loanId, LocalDate returnedOn, int fee) {
            fees.put(loanId, fee);
        }
    }

    public static void main(String[] args) {
        // 1. 문제와 해결의 동작 비교
        JdbcTemplate before = freshDb("before");
        JdbcTemplate after = freshDb("after");
        problem.DivergentChange problemService = new problem.DivergentChange(before);
        DivergentChange solutionService = new DivergentChange(new JdbcLoanRepository(after));
        for (int i = 0; i < CASES.length; i++) {
            Case c = CASES[i];
            long id = i + 1;
            expect("문제 연체료(" + c.name() + ")", c.fee(), problemService.returnBook(id, DEC11));
            expect("해결 연체료(" + c.name() + ")", c.fee(), solutionService.returnBook(id, DEC11));
            String row = "SELECT fee || '/' || returned_on FROM loan WHERE id = ?";
            expect("DB에 남긴 값이 같음(" + c.name() + ")",
                    before.queryForObject(row, String.class, id), after.queryForObject(row, String.class, id));
        }

        // 2. 저장소만 메모리로 바꿔 꽂음
        MemoryLoanRepository memory = new MemoryLoanRepository();
        for (int i = 0; i < CASES.length; i++) memory.rows.put(i + 1L, new Loan(CASES[i].due(), CASES[i].premium()));
        DivergentChange onMemory = new DivergentChange(memory);
        for (int i = 0; i < CASES.length; i++) {
            expect("메모리 저장소로 바꿔 꽂은 반납(" + CASES[i].name() + ")", CASES[i].fee(), onMemory.returnBook(i + 1L, DEC11));
        }

        // 3. 의존 방향
        JavaClasses solutionClasses = new ClassFileImporter()
                .importClasses(DivergentChange.class, LoanRepository.class, Loan.class, LateFeePolicy.class, JdbcLoanRepository.class);
        ArchRule onlyAdapterKnowsJdbc = noClasses().that().doNotHaveSimpleName("JdbcLoanRepository")
                .should().dependOnClassesThat().resideInAnyPackage("org.springframework.jdbc..", "java.sql..");
        expect("해결: JDBC를 아는 클래스는 JdbcLoanRepository 하나", false, onlyAdapterKnowsJdbc.evaluate(solutionClasses).hasViolation());
        ArchRule nobodyKnowsJdbc = noClasses().should().dependOnClassesThat().resideInAnyPackage("org.springframework.jdbc..", "java.sql..");
        expect("대조: 어댑터까지 넣고 검사하면 위반이 잡힘(위 규칙이 빈 검사가 아님)", true, nobodyKnowsJdbc.evaluate(solutionClasses).hasViolation());
        ArchRule domainKnowsNothingOutside = noClasses().that().haveSimpleName("Loan").or().haveSimpleName("LateFeePolicy")
                .should().dependOnClassesThat().haveNameMatching("solution\\.(DivergentChange|LoanRepository|JdbcLoanRepository)");
        expect("해결: Loan과 LateFeePolicy는 반납 흐름, 포트, 어댑터를 모름", false, domainKnowsNothingOutside.evaluate(solutionClasses).hasViolation());
        ArchRule adapterPointsInward = noClasses().that().haveSimpleName("DivergentChange").or().haveSimpleName("LoanRepository")
                .should().dependOnClassesThat().haveSimpleName("JdbcLoanRepository");
        expect("해결: 반납 흐름과 포트는 어댑터 이름을 모름", false, adapterPointsInward.evaluate(solutionClasses).hasViolation());

        JavaClasses problemClasses = new ClassFileImporter().importClasses(problem.DivergentChange.class);
        ArchRule serviceKnowsNoJdbc = noClasses().that().haveSimpleName("DivergentChange")
                .should().dependOnClassesThat().resideInAnyPackage("org.springframework.jdbc..");
        expect("문제: 반납 흐름이 JDBC를 직접 앎(규칙 위반이 잡힘)", true, serviceKnowsNoJdbc.evaluate(problemClasses).hasViolation());

        System.out.printf("%n확인 %d건 중 실패 %d건%n", CASES.length * 4 + 5, failures);
        if (failures > 0) System.exit(1);
    }
}
