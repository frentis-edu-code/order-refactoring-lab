package solution;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

// 코드를 규칙대로 고친 뒤: 꺼 두었던 7일 테스트를 다시 켠다
class OffByOneErrorTest {

    OffByOneError loans = new OffByOneError();

    @ParameterizedTest
    @CsvSource({"6, false", "8, true"})
    void 기준값_양옆(int overdueDays, boolean suspended) {
        assertEquals(suspended, loans.isSuspended(overdueDays));
    }

    @Test
    void 연체_7일이면_정지() {
        assertTrue(loans.isSuspended(7));
    }
}
