package solution;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/** 업무 규칙 쪽이 저장소 인터페이스를 정하고, DB 구현이 그 인터페이스를 따른다 */
public class DipViolation {

    public record Loan(long id, LocalDate dueDate, LocalDate returnedOn) {}

    /** 업무 규칙 쪽이 정한 저장소 약속 */
    public interface LoanRepository {
        Loan findById(long id);
        void save(Loan loan);
    }

    /** 반납 규칙. LoanRepository만 안다 */
    public static class ReturnService {
        private final LoanRepository loans;

        public ReturnService(LoanRepository loans) {
            this.loans = loans;
        }

        public Loan returnBook(long loanId, LocalDate today) {
            Loan loan = loans.findById(loanId);
            Loan returned = new Loan(loan.id(), loan.dueDate(), today);
            loans.save(returned);
            return returned;
        }
    }

    /** DB 쪽. 업무 규칙이 정한 약속을 따른다. 예제에서는 Map으로 흉내 낸다 */
    public static class MySqlLoanRepository implements LoanRepository {
        private final Map<Long, Loan> rows = new HashMap<>();

        public Loan findById(long id) {
            return rows.get(id);
        }

        public void save(Loan loan) {
            rows.put(loan.id(), loan);
        }
    }
}
