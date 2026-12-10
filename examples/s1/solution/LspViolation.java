package solution;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** 대출 약속을 지킬 수 있는 자료만 그 약속을 구현한다 */
public class LspViolation {

    static final int LOAN_PERIOD_DAYS = 14;

    public record Loan(String title, LocalDate dueDate) {}

    /** 대출할 수 있는 자료가 지키는 약속 */
    public interface Lendable {
        Loan lend(LocalDate today);
    }

    /** 도서관이 가진 모든 자료 */
    public static class Item {
        protected final String title;

        public Item(String title) {
            this.title = title;
        }
    }

    public static class Book extends Item implements Lendable {
        public Book(String title) {
            super(title);
        }

        public Loan lend(LocalDate today) {
            return new Loan(title, today.plusDays(LOAN_PERIOD_DAYS));
        }
    }

    /** 참고 도서는 대출 약속을 하지 않는다 */
    public static class ReferenceBook extends Item {
        public ReferenceBook(String title) {
            super(title);
        }
    }

    public static class Checkout {
        public List<Loan> lendAll(List<Lendable> items, LocalDate today) {
            List<Loan> loans = new ArrayList<>();
            for (Lendable item : items) {
                loans.add(item.lend(today));
            }
            return loans;
        }
    }
}
