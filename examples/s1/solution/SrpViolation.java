package solution;

import static java.time.temporal.ChronoUnit.DAYS;

import java.time.LocalDate;

/** 부서마다 클래스 하나. 하는 일은 문제 코드와 같다 */
public class SrpViolation {

    static final int FEE_PER_DAY = 300;
    static final int MAX_FEE = 10_000;

    public record Loan(long id, String phone, LocalDate dueDate, boolean premium) {}

    /** 반납 기록을 저장하는 곳. 실제로는 DB */
    public interface Db {
        void update(String sql, Object... args);
    }

    /** 문자 발송기 */
    public interface Sms {
        void send(String phone, String text);
    }

    /** 대출 정책팀이 바꾸는 곳: 연체료 규칙 */
    public static class LateFeePolicy {
        public int fee(Loan loan, LocalDate returnedOn) {
            long daysLate = DAYS.between(loan.dueDate(), returnedOn);
            int fee = (int) Math.max(daysLate, 0) * FEE_PER_DAY;
            if (loan.premium()) fee = fee / 2;
            return Math.min(fee, MAX_FEE);
        }
    }

    /** DBA가 바꾸는 곳: 반납 기록 저장 */
    public static class ReturnRecords {
        private final Db db;

        public ReturnRecords(Db db) {
            this.db = db;
        }

        public void save(Loan loan, int fee) {
            db.update("UPDATE loan SET fee = ? WHERE id = ?", fee, loan.id());
        }
    }

    /** 고객 지원팀이 바꾸는 곳: 반납 알림 */
    public static class ReturnNotice {
        private final Sms sms;

        public ReturnNotice(Sms sms) {
            this.sms = sms;
        }

        public void send(Loan loan, int fee) {
            sms.send(loan.phone(), "반납 완료. 연체료 " + fee + "원");
        }
    }

    /** 반납 순서만 정함 */
    public static class ReturnService {
        private final LateFeePolicy policy;
        private final ReturnRecords records;
        private final ReturnNotice notice;

        public ReturnService(LateFeePolicy policy, ReturnRecords records, ReturnNotice notice) {
            this.policy = policy;
            this.records = records;
            this.notice = notice;
        }

        public int returnBook(Loan loan, LocalDate returnedOn) {
            int fee = policy.fee(loan, returnedOn);
            records.save(loan, fee);
            notice.send(loan, fee);
            return fee;
        }
    }
}
