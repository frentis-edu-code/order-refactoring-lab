package check;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import problem.DuplicatedCode;
import problem.DuplicatedCode.Loan;

/** 연체료 규칙의 회귀 테스트. 고치기 전, 걸음마다, 고친 뒤에 같은 내용으로 돌린다. */
class DuplicatedCodeTest {

    final DuplicatedCode service = new DuplicatedCode();

    @Test
    void 사흘_연체는_900원() {
        assertEquals(900, service.returnBook(new Loan(1, false, 3)).fee());
    }

    @Test
    void 프리미엄_회원은_반값() {
        assertEquals(450, service.returnBook(new Loan(2, true, 3)).fee());
    }

    @Test
    void 한_건_최대_10000원() {
        assertEquals(10_000, service.returnBook(new Loan(3, false, 40)).fee());
    }

    @Test
    void 미리_보기와_반납_연체료가_같다() {
        for (int days : new int[] {0, 3, 40}) {
            for (boolean premium : new boolean[] {false, true}) {
                Loan loan = new Loan(days, premium, days);
                assertEquals(service.previewFee(loan), service.returnBook(loan).fee());
            }
        }
    }
}
