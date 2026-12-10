package check;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/** 5교시 이론 장의 두 주장을 실행으로 확인한다. 스프링이 건네주는 객체는 프록시이고, 클래스 안에서 this로 부른 메서드는 프록시를 거치지 않는다. */
public class ProxyCheck {

    public static void main(String[] args) {
        Logs.quietSpring();
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            LoanService loanService = context.getBean(LoanService.class);
            System.out.println(loanService.getClass().getSimpleName());

            System.out.println("-- returnBook 호출 (안에서 this.previewFee)");
            loanService.returnBook(42L);
            System.out.println("-- previewFee 직접 호출");
            loanService.previewFee(42L);
        }
    }

    @Configuration
    @EnableAspectJAutoProxy
    static class AppConfig {
        @Bean
        LoanService loanService() {
            return new LoanService();
        }

        @Bean
        TimingAspect timingAspect() {
            return new TimingAspect();
        }
    }
}

class LoanService {

    int returnBook(long loanId) {
        int fee = this.previewFee(loanId);
        return fee;
    }

    int previewFee(long loanId) {
        return 900;
    }
}

@Aspect
class TimingAspect {

    private static final Logger log = LoggerFactory.getLogger(TimingAspect.class);

    @Around("execution(* *..LoanService.*(..))")
    Object time(ProceedingJoinPoint jp) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = jp.proceed();
        log.info("{} {}ms", jp.getSignature().getName(),
                System.currentTimeMillis() - start);
        return result;
    }
}
