package step2;

import java.util.HashSet;
import java.util.Set;

/** 걸음 2: previewFee도 lateFee를 부르게 바꿔 복사본을 지웠다. 계산은 아직 DuplicatedCode 안에 있다. */
public class DuplicatedCode {

    public record Loan(long id, boolean premium, int daysLate) {}

    public record Receipt(long loanId, int fee) {}

    private final Set<Long> returned = new HashSet<>();

    public Receipt returnBook(Loan loan) {
        int fee = lateFee(loan);
        returned.add(loan.id());
        return new Receipt(loan.id(), fee);
    }

    public int previewFee(Loan loan) {
        return lateFee(loan);
    }

    public boolean isReturned(long loanId) {
        return returned.contains(loanId);
    }

    private int lateFee(Loan loan) {
        int fee = loan.daysLate() * 300;
        if (loan.premium()) fee = fee / 2;
        if (fee > 10_000) fee = 10_000;
        return fee;
    }
}
