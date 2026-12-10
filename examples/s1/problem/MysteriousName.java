package problem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** 이름이 뜻을 말하지 않는 코드. 연체된 대출만 골라낸다 */
public class MysteriousName {

    public record Loan(String title, LocalDate due) {
        public LocalDate getDue() {
            return due;
        }
    }

    public List<Loan> getThem(List<Loan> list, LocalDate d) {
        List<Loan> list1 = new ArrayList<>();
        for (Loan x : list) {
            if (x.getDue().isBefore(d)) {
                list1.add(x);
            }
        }
        return list1;
    }
}
