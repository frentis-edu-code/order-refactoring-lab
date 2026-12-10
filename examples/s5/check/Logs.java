package check;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.List;
import org.slf4j.LoggerFactory;

/** 확인 코드가 쓰는 로그 도구. 스프링의 시작 로그를 끄고, 예제 클래스가 남긴 로그를 모아 본다. */
final class Logs {

    private Logs() {}

    static void quietSpring() {
        root().setLevel(Level.INFO);
        ((Logger) LoggerFactory.getLogger("org.springframework")).setLevel(Level.WARN);
    }

    static ListAppender<ILoggingEvent> capture() {
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        root().addAppender(appender);
        return appender;
    }

    static void release(ListAppender<ILoggingEvent> appender) {
        root().detachAppender(appender);
    }

    /** 걸린 시간은 실행마다 달라서 숫자를 N으로 바꿔 비교한다 */
    static List<String> messages(ListAppender<ILoggingEvent> appender) {
        return appender.list.stream()
                .map(e -> e.getLevel() + " " + e.getFormattedMessage().replaceAll("\\d+ms", "Nms"))
                .toList();
    }

    private static Logger root() {
        return (Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
    }
}
