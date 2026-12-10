package problem;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** 숨은 의존성(Hidden Dependency): 연체료가 메서드 안에서 읽은 오늘 날짜에 따라 달라진다. */
public class HiddenDependency {

    public record Loan(long id, boolean premium, LocalDate dueDate) {}

    public int lateFee(Loan loan) {
        LocalDate today = LocalDate.now();
        long late = Math.max(0, ChronoUnit.DAYS.between(loan.dueDate(), today));
        int fee = (int) late * 300;
        if (loan.premium()) fee = fee / 2;
        if (fee > 10_000) fee = 10_000;
        return fee;
    }
}
