package problem;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

// 같은 코드를 기대값의 출처가 다른 두 테스트로 확인한다
class OffByOneErrorTest {

    OffByOneError loans = new OffByOneError();

    // 코드를 읽고 정한 기대값: 지금 동작이 그대로 정답이 된다
    @ParameterizedTest
    @CsvSource({"6, false", "7, false", "8, true"})
    void 코드에서_가져온_기대값(int overdueDays, boolean suspended) {
        assertEquals(suspended, loans.isSuspended(overdueDays));
    }

    // 규칙 "연체 7일 이상이면 대출 정지"에서 정한 기대값
    @ParameterizedTest
    @CsvSource({"6, false", "7, true", "8, true"})
    void 규칙에서_가져온_기대값(int overdueDays, boolean suspended) {
        assertEquals(suspended, loans.isSuspended(overdueDays));
    }
}
