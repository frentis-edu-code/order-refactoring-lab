package problem;

import java.util.HashSet;
import java.util.Set;

/** 중복 코드(Duplicated Code): 같은 연체료 계산이 반납과 미리 보기에 한 벌씩 있다. */
public class DuplicatedCode {

    public record Loan(long id, boolean premium, int daysLate) {}

    public record Receipt(long loanId, int fee) {}

    private final Set<Long> returned = new HashSet<>();

    public Receipt returnBook(Loan loan) {
        int fee = loan.daysLate() * 300;
        if (loan.premium()) fee = fee / 2;
        if (fee > 10_000) fee = 10_000;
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
}
