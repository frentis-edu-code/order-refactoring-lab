package solution;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 긴 메서드(Long Method)를 메서드 추출로 고친 모습: 주석이 나누던 구획마다 이름을 붙여 메서드로 꺼냈다. */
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
        Loan loan = findUnreturned(loanId);
        long late = daysLate(loan, today);
        int fee = lateFee(loan, late);
        boolean suspended = suspendIfLate(loan, late, today);
        returnedOn.put(loanId, today);
        notifyReservation(loan);
        String message = sendReturnMessage(loan, fee, suspended, late);
        return new Receipt(loanId, fee, suspended, message);
    }

    private Loan findUnreturned(long loanId) {
        Loan loan = loans.get(loanId);
        if (loan == null) {
            throw new IllegalArgumentException("대출 기록이 없습니다: " + loanId);
        }
        if (returnedOn.containsKey(loanId)) {
            throw new IllegalStateException("이미 반납했습니다: " + loanId);
        }
        return loan;
    }

    private long daysLate(Loan loan, LocalDate today) {
        long late = ChronoUnit.DAYS.between(loan.dueDate(), today);
        if (late < 0) {
            late = 0;
        }
        return late;
    }

    private int lateFee(Loan loan, long late) {
        int fee = (int) late * 300;
        if (loan.premium()) {
            fee = fee / 2;
        }
        if (fee > 10_000) {
            fee = 10_000;
        }
        return fee;
    }

    private boolean suspendIfLate(Loan loan, long late, LocalDate today) {
        if (late >= 7) {
            suspendedUntil.put(loan.memberName(), today.plusDays(late));
            return true;
        }
        return false;
    }

    private void notifyReservation(Loan loan) {
        List<String> waiting = reservations.getOrDefault(loan.bookId(), List.of());
        if (!waiting.isEmpty()) {
            sentMessages.add(waiting.get(0) + "님, 예약한 책이 반납되었습니다");
        }
    }

    private String sendReturnMessage(Loan loan, int fee, boolean suspended, long late) {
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
        return message;
    }
}
