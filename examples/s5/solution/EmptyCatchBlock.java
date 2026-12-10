package solution;

import java.util.HashSet;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 빈 catch 블록(Empty Catch Block) 해결: 반납 문자가 실패하면 경고 로그로 남기고, 반납은 그대로 끝낸다. */
public class EmptyCatchBlock {

    private static final Logger log = LoggerFactory.getLogger(EmptyCatchBlock.class);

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
            log.warn("반납 문자 발송 실패 loanId={}", loan.id(), e);
        }
    }

    public boolean isReturned(long loanId) {
        return returned.contains(loanId);
    }
}
