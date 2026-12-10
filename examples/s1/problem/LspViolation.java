package problem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** 자식 클래스가 부모 클래스의 약속을 깨는 코드 */
public class LspViolation {

    static final int LOAN_PERIOD_DAYS = 14;

    public record Loan(String title, LocalDate dueDate) {}

    /** 대출할 수 있는 책 */
    public static class Book {
        protected final String title;

        public Book(String title) {
            this.title = title;
        }

        /** 대출을 만들어 돌려준다 */
        public Loan lend(LocalDate today) {
            return new Loan(title, today.plusDays(LOAN_PERIOD_DAYS));
        }
    }

    /** 열람실에서만 보는 참고 도서 */
    public static class ReferenceBook extends Book {
        public ReferenceBook(String title) {
            super(title);
        }

        @Override
        public Loan lend(LocalDate today) {
            throw new UnsupportedOperationException("열람 전용");
        }
    }

    /** 대출 처리. 목록에 담은 책을 한 번에 대출한다 */
    public static class Checkout {
        public List<Loan> lendAll(List<Book> books, LocalDate today) {
            List<Loan> loans = new ArrayList<>();
            for (Book book : books) {
                loans.add(book.lend(today));
            }
            return loans;
        }
    }
}
