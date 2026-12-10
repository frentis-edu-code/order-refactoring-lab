package check;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import java.util.ArrayList;
import java.util.List;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

/** 인자로 받은 테스트 클래스를 JUnit으로 돌리고 Maven과 같은 모양의 결과 줄을 찍는다. 실패가 있으면 종료 코드 1. */
public class RunTests {

    public static void main(String[] args) throws Exception {
        String label = args[0];
        List<Class<?>> classes = new ArrayList<>();
        for (int i = 1; i < args.length; i++) classes.add(Class.forName(args[i]));
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(classes.stream().map(c -> selectClass(c)).toList())
                .build();
        int[] count = new int[2];
        Launcher launcher = LauncherFactory.create();
        launcher.execute(request, new TestExecutionListener() {
            @Override
            public void executionFinished(TestIdentifier id, TestExecutionResult result) {
                if (!id.isTest()) return;
                count[0]++;
                boolean ok = result.getStatus() == TestExecutionResult.Status.SUCCESSFUL;
                if (!ok) count[1]++;
                String cls = id.getUniqueId().replaceAll(".*class:check\\.([A-Za-z]+).*", "$1");
                System.out.printf("  %s %s.%s%s%n", ok ? "통과" : "실패", cls, id.getDisplayName().replace("()", ""),
                        ok ? "" : "  " + result.getThrowable().map(Throwable::getMessage).orElse(""));
            }
        });
        System.out.printf("[%s] Tests run: %d, Failures: %d%n", label, count[0], count[1]);
        System.exit(count[1] == 0 ? 0 : 1);
    }
}
