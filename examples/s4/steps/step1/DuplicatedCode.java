package step1;

import java.util.HashSet;
import java.util.Set;

/** 걸음 1: returnBook의 연체료 계산 세 줄을 lateFee 메서드로 꺼냈다. previewFee에는 아직 복사본이 있다. */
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
        int fee = loan.daysLate() * 300;
        if (loan.premium()) fee = fee / 2;
        if (fee > 10_000) fee = 10_000;
        return fee;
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
