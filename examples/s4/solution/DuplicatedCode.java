package solution;

import java.util.HashSet;
import java.util.Set;
import solution.DuplicatedCode.Loan;

/** 중복 코드(Duplicated Code)를 클래스 추출로 고친 모습: 연체료 계산은 LateFeePolicy 한 곳에만 있다. */
public class DuplicatedCode {

    public record Loan(long id, boolean premium, int daysLate) {}

    public record Receipt(long loanId, int fee) {}

    private final Set<Long> returned = new HashSet<>();
    private final LateFeePolicy lateFeePolicy = new LateFeePolicy();

    public Receipt returnBook(Loan loan) {
        int fee = lateFeePolicy.calculate(loan);
        returned.add(loan.id());
        return new Receipt(loan.id(), fee);
    }

    public int previewFee(Loan loan) {
        return lateFeePolicy.calculate(loan);
    }

    public boolean isReturned(long loanId) {
        return returned.contains(loanId);
    }
}

/** 연체료 규칙: 하루 300원, 프리미엄 회원은 반값, 한 건 최대 10,000원. 규칙이 바뀌면 이 클래스만 고친다. */
class LateFeePolicy {

    int calculate(Loan loan) {
        int fee = loan.daysLate() * 300;
        if (loan.premium()) fee = fee / 2;
        if (fee > 10_000) fee = 10_000;
        return fee;
    }
}
