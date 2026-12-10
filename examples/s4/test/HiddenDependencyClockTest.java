package check;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import solution.HiddenDependency;
import solution.HiddenDependency.Loan;

/** 시계를 생성자로 받은 뒤에야 쓸 수 있는 테스트. 언제 돌려도 12월 11일로 계산한다. */
class HiddenDependencyClockTest {

    final Clock dec11 = Clock.fixed(
            Instant.parse("2026-12-11T00:00:00Z"), ZoneOffset.UTC);

    @Test
    void 기한을_사흘_넘기면_900원() {
        Loan loan = new Loan(1, false, LocalDate.of(2026, 12, 8));
        assertEquals(900, new HiddenDependency(dec11).lateFee(loan));
    }

    @Test
    void 반납_기한_당일은_0원() {
        Loan loan = new Loan(2, false, LocalDate.of(2026, 12, 11));
        assertEquals(0, new HiddenDependency(dec11).lateFee(loan));
    }
}
