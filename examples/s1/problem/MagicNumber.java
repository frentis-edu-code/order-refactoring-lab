package problem;

import static java.time.temporal.ChronoUnit.DAYS;

import java.time.LocalDate;
import java.util.List;

/** 뜻을 밝히지 않은 숫자가 섞인 코드. 연체료 계산, 도서 검색, 문자 재발송 */
public class MagicNumber {

    public record Loan(LocalDate borrowedOn, boolean premium) {}

    public int lateFee(Loan loan, LocalDate returnedOn) {
        LocalDate due = loan.borrowedOn().plusDays(14);
        long daysLate = DAYS.between(due, returnedOn);
        if (daysLate <= 0) return 0;
        int fee = (int) daysLate * 300;
        if (loan.premium()) fee = fee / 2;
        return Math.min(fee, 10_000);
    }

    public List<String> search(List<String> titles, String word) {
        return titles.stream().filter(t -> t.contains(word)).limit(300).toList();
    }

    public long smsRetryWait() {
        return 300;
    }
}
