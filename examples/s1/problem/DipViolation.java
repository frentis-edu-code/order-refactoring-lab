package problem;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/** 업무 규칙 클래스가 DB 구현 클래스를 직접 아는 코드 */
public class DipViolation {

    public record Loan(long id, LocalDate dueDate, LocalDate returnedOn) {}

    /** MySQL에 대출 기록을 읽고 쓰는 클래스. 예제에서는 Map으로 흉내 낸다 */
    public static class MySqlLoanDao {
        private final Map<Long, Loan> rows = new HashMap<>();

        public Loan selectById(long id) {
            return rows.get(id);
        }

        public void update(Loan loan) {
            rows.put(loan.id(), loan);
        }
    }

    /** 반납 규칙 */
    public static class ReturnService {
        private final MySqlLoanDao dao;

        public ReturnService(MySqlLoanDao dao) {
            this.dao = dao;
        }

        public Loan returnBook(long loanId, LocalDate today) {
            Loan loan = dao.selectById(loanId);
            Loan returned = new Loan(loan.id(), loan.dueDate(), today);
            dao.update(returned);
            return returned;
        }
    }
}
