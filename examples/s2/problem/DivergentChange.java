package problem;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.jdbc.core.JdbcTemplate;

/** 뒤엉킨 변경(Divergent Change): 연체료 규칙과 SQL이 한 클래스에 섞여, 규칙이 바뀌어도 테이블이 바뀌어도 이 파일을 고친다. */
public class DivergentChange {

    record Loan(LocalDate dueDate, boolean premium) {}

    private final JdbcTemplate jdbc;

    public DivergentChange(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public int returnBook(long loanId, LocalDate today) {
        Loan loan = jdbc.queryForObject(
                "SELECT due_date, premium FROM loan WHERE id = ?",
                (rs, row) -> new Loan(rs.getObject("due_date", LocalDate.class), rs.getBoolean("premium")),
                loanId);

        long late = Math.max(0, ChronoUnit.DAYS.between(loan.dueDate(), today));
        int fee = (int) late * 300;
        if (loan.premium()) fee = fee / 2;
        if (fee > 10_000) fee = 10_000;

        jdbc.update("UPDATE loan SET returned_on = ?, fee = ? WHERE id = ?", today, fee, loanId);
        return fee;
    }
}
