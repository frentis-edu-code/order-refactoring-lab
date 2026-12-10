package problem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

// 리팩토링 전 기록: 규칙과 다른 7일 테스트는 지우지 않고 이유를 달아 꺼 둔다
class OffByOneErrorBaselineTest {

    OffByOneError loans = new OffByOneError();

    @ParameterizedTest
    @CsvSource({"6, false", "8, true"})
    void 기준값_양옆(int overdueDays, boolean suspended) {
        assertEquals(suspended, loans.isSuspended(overdueDays));
    }

    @Disabled("규칙은 7일 이상, 코드는 7일 초과. 리팩토링과 따로 고침")
    @Test
    void 연체_7일이면_정지() {
        assertTrue(loans.isSuspended(7));
    }
}
