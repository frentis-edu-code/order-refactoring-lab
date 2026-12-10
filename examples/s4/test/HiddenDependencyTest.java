package check;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import problem.HiddenDependency;
import problem.HiddenDependency.Loan;

/** 고치기 전에도 돌릴 수 있는 테스트. 오늘 날짜에 맞춰 기한을 정하는 임시 방법이라 특정 날짜는 확인하지 못한다. */
class HiddenDependencyTest {

    @Test
    void 기한이_오늘이면_연체료가_없다() {
        Loan loan = new Loan(1, false, LocalDate.now());
        assertEquals(0, new HiddenDependency().lateFee(loan));
    }

    @Test
    void 기한이_어제면_300원() {
        Loan loan = new Loan(2, false, LocalDate.now().minusDays(1));
        assertEquals(300, new HiddenDependency().lateFee(loan));
    }
}
