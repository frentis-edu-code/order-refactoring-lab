package solution;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** 쓰는 쪽마다 필요한 메서드만 담은 인터페이스 */
public class IspViolation {

    public record Loan(long id, String phone, LocalDate dueDate) {}

    /** 문자 발송기 */
    public interface Sms {
        void send(String phone, String text);
    }

    /** 대출 조회와 저장 */
    public interface LoanStore {
        Loan findById(long id);
        void save(Loan loan);
    }

    /** 연체 안내가 쓰는 것만 담았다 */
    public interface OverdueLoans {
        List<Loan> findOverdue(LocalDate today);
    }

    /** 통계팀이 쓰는 것 */
    public interface LoanReports {
        int countByMonth(YearMonth month);
        byte[] exportExcel(YearMonth month);
    }

    public static class OverdueReminder {
        private final OverdueLoans loans;
        private final Sms sms;

        public OverdueReminder(OverdueLoans loans, Sms sms) {
            this.loans = loans;
            this.sms = sms;
        }

        public int remind(LocalDate today) {
            List<Loan> overdue = loans.findOverdue(today);
            for (Loan loan : overdue) {
                sms.send(loan.phone(), "반납 기한이 지났습니다");
            }
            return overdue.size();
        }
    }

    /** 메모리에 담아 두는 저장소. 실제로는 DB. 구현 클래스 하나가 세 인터페이스를 모두 구현한다 */
    public static class MemoryLoans implements LoanStore, OverdueLoans, LoanReports {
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
