package problem;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 코드 분산(Code Scattering): 실행 시간 측정 코드가 메서드마다 흩어져 있다. 원인은 횡단 관심사다. */
public class CodeScattering {

    private static final Logger log = LoggerFactory.getLogger(CodeScattering.class);

    public record Loan(long id, long bookId, boolean premium, LocalDate dueDate) {}

    private final Map<Long, Loan> loans = new HashMap<>();
    private long nextId = 1;

    public long borrow(long bookId, boolean premium, LocalDate today) {
        long start = System.currentTimeMillis();
        long id = nextId++;
        loans.put(id, new Loan(id, bookId, premium, today.plusDays(14)));
        log.info("borrow {}ms", System.currentTimeMillis() - start);
        return id;
    }

    public int returnBook(long loanId, LocalDate today) {
        long start = System.currentTimeMillis();
        Loan loan = loans.remove(loanId);
        int fee = lateFee(loan, today);
        log.info("returnBook {}ms", System.currentTimeMillis() - start);
        return fee;
    }

    public LocalDate extend(long loanId) {
        long start = System.currentTimeMillis();
        Loan loan = loans.get(loanId);
        Loan extended = new Loan(loan.id(), loan.bookId(), loan.premium(), loan.dueDate().plusDays(14));
        loans.put(loanId, extended);
        log.info("extend {}ms", System.currentTimeMillis() - start);
        return extended.dueDate();
    }

    private int lateFee(Loan loan, LocalDate today) {
        long late = Math.max(0, ChronoUnit.DAYS.between(loan.dueDate(), today));
        int fee = (int) late * 300;
        if (loan.premium()) fee = fee / 2;
        return Math.min(fee, 10_000);
    }
}
