package solution;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 뒤엉킨 변경(Divergent Change)을 고친 모습. 문제 코드 examples/s2/problem/DivergentChange.java와 동작이 같다.
 * 반납 흐름(DivergentChange)은 저장소 인터페이스(LoanRepository, 포트)만 알고, SQL은 JDBC 어댑터(JdbcLoanRepository) 한 곳에만 있다.
 * 예제라서 한 파일에 담았다. 프로젝트에서는 타입마다 패키지를 나눈다(domain: Loan, LateFeePolicy / application: DivergentChange, LoanRepository / adapter.out: JdbcLoanRepository).
 */
public class DivergentChange {

    private final LoanRepository loans;

    public DivergentChange(LoanRepository loans) {
        this.loans = loans;
    }

    public int returnBook(long loanId, LocalDate today) {
        Loan loan = loans.findById(loanId);
        int fee = LateFeePolicy.feeFor(loan, today);
        loans.saveReturn(loanId, today, fee);
        return fee;
    }
}

/** 나가는 포트. 반납 흐름이 저장소에 바라는 일을 업무 쪽이 정한다. SQL도 JDBC도 모른다. */
interface LoanRepository {

    Loan findById(long loanId);

    void saveReturn(long loanId, LocalDate returnedOn, int fee);
}

/** 대출 한 건. 업무 규칙이 쓰는 값만 담는다. */
record Loan(LocalDate dueDate, boolean premium) {}

/** 연체료 규칙: 하루 300원, 프리미엄 회원은 반값, 한 건 최대 10,000원(반값 뒤에 상한). */
final class LateFeePolicy {

    private LateFeePolicy() {}

    static int feeFor(Loan loan, LocalDate today) {
        long late = Math.max(0, ChronoUnit.DAYS.between(loan.dueDate(), today));
        int fee = (int) late * 300;
        if (loan.premium()) fee = fee / 2;
        if (fee > 10_000) fee = 10_000;
        return fee;
    }
}

/** DB 어댑터. 이 예제에서 SQL과 JdbcTemplate을 아는 클래스는 이것 하나다. DB를 바꾸면 이 클래스만 고친다. */
class JdbcLoanRepository implements LoanRepository {

    private final JdbcTemplate jdbc;

    JdbcLoanRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Loan findById(long loanId) {
        return jdbc.queryForObject(
                "SELECT due_date, premium FROM loan WHERE id = ?",
                (rs, row) -> new Loan(rs.getObject("due_date", LocalDate.class), rs.getBoolean("premium")),
                loanId);
    }

    @Override
    public void saveReturn(long loanId, LocalDate returnedOn, int fee) {
        jdbc.update("UPDATE loan SET returned_on = ?, fee = ? WHERE id = ?", returnedOn, fee, loanId);
    }
}
