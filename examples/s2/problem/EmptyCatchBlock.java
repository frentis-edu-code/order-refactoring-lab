package problem;

import java.util.HashSet;
import java.util.Set;

/** 빈 catch 블록(Empty Catch Block): 반납 문자를 보내다 실패해도 아무 기록이 남지 않는다. */
public class EmptyCatchBlock {

    public interface SmsSender {
        void send(String phone, String text);
    }

    public record Loan(long id, String memberName, String phone) {}

    private final SmsSender sms;
    private final Set<Long> returned = new HashSet<>();

    public EmptyCatchBlock(SmsSender sms) {
        this.sms = sms;
    }

    public void returnBook(Loan loan) {
        returned.add(loan.id());
        try {
            sms.send(loan.phone(), loan.memberName() + "님, 반납되었습니다");
        } catch (Exception e) {
        }
    }

    public boolean isReturned(long loanId) {
        return returned.contains(loanId);
    }
}
