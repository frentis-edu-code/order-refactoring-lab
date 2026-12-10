package problem;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** 쓰지 않는 메서드까지 한 인터페이스에 묶인 코드 */
public class IspViolation {

    public record Loan(long id, String phone, LocalDate dueDate) {}

    /** 문자 발송기 */
    public interface Sms {
        void send(String phone, String text);
    }

    /** 대출 저장소. 조회, 저장, 통계, 내보내기가 한 인터페이스에 있다 */
    public interface LoanStore {
        Loan findById(long id);
        void save(Loan loan);
        List<Loan> findOverdue(LocalDate today);
        int countByMonth(YearMonth month);
        byte[] exportExcel(YearMonth month);
    }

    /** 연체 안내 문자를 보낸다. LoanStore에서 findOverdue 하나만 쓴다 */
    public static class OverdueReminder {
        private final LoanStore store;
        private final Sms sms;

        public OverdueReminder(LoanStore store, Sms sms) {
            this.store = store;
            this.sms = sms;
        }

        public int remind(LocalDate today) {
            List<Loan> overdue = store.findOverdue(today);
            for (Loan loan : overdue) {
                sms.send(loan.phone(), "반납 기한이 지났습니다");
            }
            return overdue.size();
        }
    }

    /** 메모리에 담아 두는 저장소. 실제로는 DB */
    public static class MemoryLoanStore implements LoanStore {
        private final List<Loan> rows = new ArrayList<>();

        public Loan findById(long id) {
            return rows.stream().filter(l -> l.id() == id).findFirst().orElse(null);
        }

        public void save(Loan loan) {
            rows.add(loan);
        }

        public List<Loan> findOverdue(LocalDate today) {
            return rows.stream().filter(l -> l.dueDate().isBefore(today)).toList();
        }

        public int countByMonth(YearMonth month) {
            return (int) rows.stream().filter(l -> YearMonth.from(l.dueDate()).equals(month)).count();
        }

        public byte[] exportExcel(YearMonth month) {
            return new byte[0];
        }
    }
}
