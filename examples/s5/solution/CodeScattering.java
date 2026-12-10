package solution;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/** 코드 분산(Code Scattering) 해결: 실행 시간 측정은 TimingAspect 한 곳이 맡고, 대출 메서드에는 업무만 남는다. */
@Service
public class CodeScattering {

    public record Loan(long id, long bookId, boolean premium, LocalDate dueDate) {}

    private final Map<Long, Loan> loans = new HashMap<>();
    private long nextId = 1;

    public long borrow(long bookId, boolean premium, LocalDate today) {
        long id = nextId++;
        loans.put(id, new Loan(id, bookId, premium, today.plusDays(14)));
        return id;
    }

    public int returnBook(long loanId, LocalDate today) {
        Loan loan = loans.remove(loanId);
        int fee = lateFee(loan, today);
        return fee;
    }

    public LocalDate extend(long loanId) {
        Loan loan = loans.get(loanId);
        Loan extended = new Loan(loan.id(), loan.bookId(), loan.premium(), loan.dueDate().plusDays(14));
        loans.put(loanId, extended);
        return extended.dueDate();
    }

    private int lateFee(Loan loan, LocalDate today) {
        long late = Math.max(0, ChronoUnit.DAYS.between(loan.dueDate(), today));
        int fee = (int) late * 300;
        if (loan.premium()) fee = fee / 2;
        return Math.min(fee, 10_000);
    }
}

@Aspect
@Component
class TimingAspect {

    private static final Logger log = LoggerFactory.getLogger(TimingAspect.class);

    @Around("execution(public * *..CodeScattering.*(..))")
    Object time(ProceedingJoinPoint jp) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return jp.proceed();
        } finally {
            log.info("{} {}ms", jp.getSignature().getName(),
                    System.currentTimeMillis() - start);
        }
    }
}
