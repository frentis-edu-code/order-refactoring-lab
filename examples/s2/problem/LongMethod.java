package problem;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 긴 메서드(Long Method): 반납 한 번에 필요한 일을 메서드 하나가 모두 한다. */
public class LongMethod {

    public record Loan(long id, long bookId, String memberName, String phone, boolean premium, LocalDate dueDate) {}

    public record Receipt(long loanId, int fee, boolean suspended, String message) {}

    private final Map<Long, Loan> loans = new HashMap<>();
    private final Map<Long, LocalDate> returnedOn = new HashMap<>();
    private final Map<String, LocalDate> suspendedUntil = new HashMap<>();
    private final Map<Long, List<String>> reservations = new HashMap<>();
    private final List<String> sentMessages = new ArrayList<>();

    public void add(Loan loan) {
        loans.put(loan.id(), loan);
    }

    public void reserve(long bookId, String memberName) {
        reservations.computeIfAbsent(bookId, k -> new ArrayList<>()).add(memberName);
    }

    public List<String> sentMessages() {
        return sentMessages;
    }

    public LocalDate suspendedUntil(String memberName) {
        return suspendedUntil.get(memberName);
    }

    public Receipt returnBook(long loanId, LocalDate today) {
        Loan loan = loans.get(loanId);
        if (loan == null) {
            throw new IllegalArgumentException("대출 기록이 없습니다: " + loanId);
        }
        if (returnedOn.containsKey(loanId)) {
            throw new IllegalStateException("이미 반납했습니다: " + loanId);
        }

        // 연체 일수
        long late = ChronoUnit.DAYS.between(loan.dueDate(), today);
        if (late < 0) {
            late = 0;
        }

        // 연체료
        int fee = (int) late * 300;
        if (loan.premium()) {
            fee = fee / 2;
        }
        if (fee > 10_000) {
            fee = 10_000;
        }

        // 대출 정지
        boolean suspended = false;
        if (late >= 7) {
            suspended = true;
            suspendedUntil.put(loan.memberName(), today.plusDays(late));
        }

        // 반납 기록
        returnedOn.put(loanId, today);

        // 예약한 사람에게 알림
        List<String> waiting = reservations.getOrDefault(loan.bookId(), List.of());
        if (!waiting.isEmpty()) {
            sentMessages.add(waiting.get(0) + "님, 예약한 책이 반납되었습니다");
        }

        // 반납 문자
        String message = loan.memberName() + "님, 반납되었습니다";
        if (fee > 0) {
            message += ". 연체료 " + fee + "원";
        }
        if (suspended) {
            message += ", 대출 정지 " + late + "일";
        }
        if (loan.phone() != null) {
            sentMessages.add(message);
        }

        return new Receipt(loanId, fee, suspended, message);
    }
}
