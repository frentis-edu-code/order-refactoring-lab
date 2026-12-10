package solution;

import static java.time.temporal.ChronoUnit.DAYS;

import java.time.LocalDate;
import java.util.List;

/** 숫자마다 뜻을 밝히는 이름을 붙인 코드. 하는 일은 문제 코드와 같다 */
public class MagicNumber {

    static final int LOAN_PERIOD_DAYS = 14;
    static final int FEE_PER_DAY = 300;
    static final int MAX_FEE = 10_000;
    static final int SEARCH_LIMIT = 300;
    static final long SMS_RETRY_WAIT_MILLIS = 300;

    public record Loan(LocalDate borrowedOn, boolean premium) {}

    public int lateFee(Loan loan, LocalDate returnedOn) {
        LocalDate due = loan.borrowedOn().plusDays(LOAN_PERIOD_DAYS);
        long daysLate = DAYS.between(due, returnedOn);
        if (daysLate <= 0) return 0;
        int fee = (int) daysLate * FEE_PER_DAY;
        if (loan.premium()) fee = fee / 2;
        return Math.min(fee, MAX_FEE);
    }

    public List<String> search(List<String> titles, String word) {
        return titles.stream().filter(t -> t.contains(word)).limit(SEARCH_LIMIT).toList();
    }

    public long smsRetryWait() {
        return SMS_RETRY_WAIT_MILLIS;
    }
}
