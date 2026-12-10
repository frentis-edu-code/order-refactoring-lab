package solution;

// 대출 규칙: 연체 7일 이상이면 대출을 정지한다
public class OffByOneError {

    public boolean isSuspended(int overdueDays) {
        return overdueDays >= 7;
    }
}
