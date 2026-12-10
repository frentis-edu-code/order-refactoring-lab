package check;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * examples/s2/problem의 문제 코드와 examples/s5/solution의 개선 코드를 같은 입력으로 돌려 비교한다.
 * 하나라도 어긋나면 종료 코드 1.
 */
public class CheckSolutions {

    static int failures = 0;

    static void expect(String name, Object expected, Object actual) {
        boolean ok = expected.equals(actual);
        if (!ok) failures++;
        System.out.printf("%s %s: 기대 %s, 실제 %s%n", ok ? "OK  " : "FAIL", name, expected, actual);
    }

    public static void main(String[] args) {
        Logs.quietSpring();
        emptyCatchBlock();
        codeScattering();
        System.out.println(failures == 0 ? "모두 통과" : "실패 " + failures + "건");
        if (failures > 0) System.exit(1);
    }

    /** 문자 서버가 멈춘 날: 반납은 둘 다 끝나야 하고, 개선 코드만 실패를 경고 로그로 남긴다 */
    static void emptyCatchBlock() {
        ListAppender<ILoggingEvent> logs = Logs.capture();

        problem.EmptyCatchBlock before = new problem.EmptyCatchBlock((phone, text) -> {
            throw new IllegalStateException("문자 서버 응답 없음");
        });
        before.returnBook(new problem.EmptyCatchBlock.Loan(1, "한빛", "010-0000-0000"));
        expect("EmptyCatchBlock 문제: 반납은 끝남", true, before.isReturned(1));
        expect("EmptyCatchBlock 문제: 남은 로그", List.of(), Logs.messages(logs));
        logs.list.clear();

        solution.EmptyCatchBlock after = new solution.EmptyCatchBlock((phone, text) -> {
            throw new IllegalStateException("문자 서버 응답 없음");
        });
        after.returnBook(new solution.EmptyCatchBlock.Loan(1, "한빛", "010-0000-0000"));
        expect("EmptyCatchBlock 해결: 반납은 끝남", true, after.isReturned(1));
        expect("EmptyCatchBlock 해결: 남은 로그", List.of("WARN 반납 문자 발송 실패 loanId=1"), Logs.messages(logs));
        expect("EmptyCatchBlock 해결: 로그에 붙은 원인", "문자 서버 응답 없음",
                logs.list.isEmpty() ? null : logs.list.get(0).getThrowableProxy().getMessage());
        logs.list.clear();

        List<String> sent = new ArrayList<>();
        solution.EmptyCatchBlock normal = new solution.EmptyCatchBlock((phone, text) -> sent.add(text));
        normal.returnBook(new solution.EmptyCatchBlock.Loan(2, "다온", "010-1111-1111"));
        expect("EmptyCatchBlock 해결: 문자가 나가면 보낸 문자", List.of("다온님, 반납되었습니다"), sent);
        expect("EmptyCatchBlock 해결: 문자가 나가면 남은 로그", List.of(), Logs.messages(logs));
        Logs.release(logs);
    }

    @Configuration
    @EnableAspectJAutoProxy
    @ComponentScan("solution")
    static class SolutionConfig {}

    /** 같은 대출, 연장, 반납을 돌려 결과와 측정 로그가 같은지 본다. 개선 코드는 메서드가 예외로 끝나도 측정 로그를 남긴다 */
    static void codeScattering() {
        ListAppender<ILoggingEvent> logs = Logs.capture();

        problem.CodeScattering before = new problem.CodeScattering();
        long id = before.borrow(42, true, LocalDate.of(2026, 11, 20));
        LocalDate dueBefore = before.extend(id);
        int feeBefore = before.returnBook(id, LocalDate.of(2026, 12, 23));
        List<String> logsBefore = Logs.messages(logs);
        logs.list.clear();

        try (var context = new AnnotationConfigApplicationContext(SolutionConfig.class)) {
            solution.CodeScattering after = context.getBean(solution.CodeScattering.class);
            expect("CodeScattering 해결: 스프링이 건넨 객체", "CodeScattering$$SpringCGLIB$$0", after.getClass().getSimpleName());
            long id2 = after.borrow(42, true, LocalDate.of(2026, 11, 20));
            expect("CodeScattering 연장한 반납 기한(문제와 같음)", dueBefore, after.extend(id2));
            expect("CodeScattering 연체료 5일, 프리미엄(문제와 같음)", feeBefore, after.returnBook(id2, LocalDate.of(2026, 12, 23)));
            expect("CodeScattering 측정 로그(문제와 같음)", logsBefore, Logs.messages(logs));
            logs.list.clear();

            expect("CodeScattering 문제: 없는 대출을 연장하면 남는 로그", List.of(), extendMissing(() -> before.extend(999), logs));
            expect("CodeScattering 해결: 없는 대출을 연장하면 남는 로그", List.of("INFO extend Nms"), extendMissing(() -> after.extend(999), logs));
        }
        System.out.println("CodeScattering 측정 로그: " + logsBefore);
        Logs.release(logs);
    }

    static List<String> extendMissing(Runnable call, ListAppender<ILoggingEvent> logs) {
        logs.list.clear();
        try {
            call.run();
        } catch (NullPointerException expected) {
            // 없는 대출이라 두 파일 모두 예외로 끝난다
        }
        return Logs.messages(logs);
    }
}
