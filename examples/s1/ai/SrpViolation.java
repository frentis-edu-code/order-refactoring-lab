package ai;

import static java.time.temporal.ChronoUnit.DAYS;

import java.time.LocalDate;

/** AI가 낸 제안. 연체료 계산을 LateFeePolicy로 나눴다 */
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

    public static class LateFeePolicy {
        public int fee(Loan loan, LocalDate returnedOn) {
            long daysLate = returnedOn.toEpochDay() - loan.dueDate().toEpochDay();
            int fee = (int) Math.max(daysLate, 0) * FEE_PER_DAY;
            fee = Math.min(fee, MAX_FEE);
            if (loan.premium()) fee = fee / 2;
            return fee;
        }
    }

    public static class ReturnService {
        private final LateFeePolicy policy = new LateFeePolicy();
        private final Db db;
        private final Sms sms;

        public ReturnService(Db db, Sms sms) {
            this.db = db;
            this.sms = sms;
        }

        public int returnBook(Loan loan, LocalDate returnedOn) {
            int fee = policy.fee(loan, returnedOn);
            db.update("UPDATE loan SET fee = ? WHERE id = ?", fee, loan.id());
            sms.send(loan.phone(), "반납 완료. 연체료 " + fee + "원");
            return fee;
        }
    }
}
