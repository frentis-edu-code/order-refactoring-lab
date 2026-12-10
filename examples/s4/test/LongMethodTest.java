package check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import problem.LongMethod;
import problem.LongMethod.Loan;
import problem.LongMethod.Receipt;

/** 반납 규칙의 회귀 테스트. 고치기 전(problem)과 고친 뒤(solution)에 같은 내용으로 돌린다. */
class LongMethodTest {

    final LocalDate dec11 = LocalDate.of(2026, 12, 11);

    @Test
    void 열흘_연체한_프리미엄_회원은_1500원이고_열흘_정지된다() {
        LongMethod service = new LongMethod();
        service.add(new Loan(1, 42, "한빛", "010-0000-0000", true, LocalDate.of(2026, 12, 1)));
        service.reserve(42, "다온");
        Receipt receipt = service.returnBook(1, dec11);
        assertEquals(1500, receipt.fee());
        assertEquals(true, receipt.suspended());
        assertEquals(LocalDate.of(2026, 12, 21), service.suspendedUntil("한빛"));
        assertEquals(2, service.sentMessages().size());
    }

    @Test
    void 딱_7일_연체하면_정지된다() {
        LongMethod service = new LongMethod();
        service.add(new Loan(1, 42, "한빛", "010-0000-0000", false, LocalDate.of(2026, 12, 4)));
        Receipt receipt = service.returnBook(1, dec11);
        assertEquals(2100, receipt.fee());
        assertEquals(true, receipt.suspended());
    }

    @Test
    void 사흘_연체는_900원이고_정지되지_않는다() {
        LongMethod service = new LongMethod();
        service.add(new Loan(2, 7, "다온", null, false, LocalDate.of(2026, 12, 8)));
        Receipt receipt = service.returnBook(2, dec11);
        assertEquals(900, receipt.fee());
        assertEquals(false, receipt.suspended());
        assertEquals(0, service.sentMessages().size());
    }

    @Test
    void 기한_안에_반납하면_연체료_없이_반납_문자만_보낸다() {
        LongMethod service = new LongMethod();
        service.add(new Loan(3, 9, "한빛", "010-0000-0000", false, LocalDate.of(2026, 12, 20)));
        Receipt receipt = service.returnBook(3, dec11);
        assertEquals(0, receipt.fee());
        assertEquals("한빛님, 반납되었습니다", receipt.message());
        assertEquals(1, service.sentMessages().size());
    }

    @Test
    void 이미_반납한_대출은_다시_반납할_수_없다() {
        LongMethod service = new LongMethod();
        service.add(new Loan(4, 9, "한빛", null, false, LocalDate.of(2026, 12, 20)));
        service.returnBook(4, dec11);
        assertThrows(IllegalStateException.class, () -> service.returnBook(4, dec11));
    }
}
