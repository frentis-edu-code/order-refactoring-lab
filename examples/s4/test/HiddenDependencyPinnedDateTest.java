package check;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import problem.HiddenDependency;
import problem.HiddenDependency.Loan;

/**
 * 12월 10일에 쓴 테스트. 그날을 기한으로 박아 두고 연체료 0원을 기대한다.
 * lateFee가 오늘 날짜를 스스로 읽으므로 12월 10일이 아닌 날에는 실패한다. verify.sh는 이 실패를 그대로 기록한다.
 */
class HiddenDependencyPinnedDateTest {

    @Test
    void 기한이_12월_10일이면_0원() {
        Loan loan = new Loan(2, false, LocalDate.of(2026, 12, 10));
        assertEquals(0, new HiddenDependency().lateFee(loan));
    }
}
