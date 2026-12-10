package solution;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** 숨은 의존성(Hidden Dependency)을 의존성 주입으로 고친 모습: 오늘 날짜를 읽을 시계를 생성자로 받는다. */
public class HiddenDependency {

    public record Loan(long id, boolean premium, LocalDate dueDate) {}

    private final Clock clock;

    public HiddenDependency(Clock clock) {
        this.clock = clock;
    }

    public HiddenDependency() {
        this(Clock.systemDefaultZone());
    }

    public int lateFee(Loan loan) {
        LocalDate today = LocalDate.now(clock);
        long late = Math.max(0, ChronoUnit.DAYS.between(loan.dueDate(), today));
        int fee = (int) late * 300;
        if (loan.premium()) fee = fee / 2;
        if (fee > 10_000) fee = 10_000;
        return fee;
    }
}
