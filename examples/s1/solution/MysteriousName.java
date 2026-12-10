package solution;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** 이름이 뜻을 말하는 코드. 하는 일은 문제 코드와 같다 */
public class MysteriousName {

    public record Loan(String title, LocalDate dueDate) {
        /** 반납 기한이 오늘보다 앞이면 연체 */
        public boolean isOverdueOn(LocalDate today) {
            return dueDate.isBefore(today);
        }
    }

    public List<Loan> overdueLoans(List<Loan> loans, LocalDate today) {
        List<Loan> overdue = new ArrayList<>();
        for (Loan loan : loans) {
            if (loan.isOverdueOn(today)) {
                overdue.add(loan);
            }
        }
        return overdue;
    }
}
