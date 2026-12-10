import java.io.File;
import java.io.FileOutputStream;
import org.jacoco.core.analysis.Analyzer;
import org.jacoco.core.analysis.CoverageBuilder;
import org.jacoco.core.tools.ExecFileLoader;
import org.jacoco.report.DirectorySourceFileLocator;
import org.jacoco.report.IReportVisitor;
import org.jacoco.report.xml.XMLFormatter;

/**
 * JaCoCo 실행 기록(.exec)을 jacoco.xml로 바꾼다. 실습 저장소의 tools/complexity.mjs가 이 XML을 읽는다.
 * 사용법: java -cp (jacoco core, report, asm) tools/JacocoXml.java 실행기록 클래스폴더 소스폴더 출력.xml
 */
public class JacocoXml {
    public static void main(String[] args) throws Exception {
        ExecFileLoader loader = new ExecFileLoader();
        loader.load(new File(args[0]));
        CoverageBuilder builder = new CoverageBuilder();
        new Analyzer(loader.getExecutionDataStore(), builder).analyzeAll(new File(args[1]));
        try (FileOutputStream out = new FileOutputStream(args[3])) {
            IReportVisitor visitor = new XMLFormatter().createVisitor(out);
            visitor.visitInfo(loader.getSessionInfoStore().getInfos(), loader.getExecutionDataStore().getContents());
            visitor.visitBundle(builder.getBundle("examples-s2"), new DirectorySourceFileLocator(new File(args[2]), "utf-8", 4));
            visitor.visitEnd();
        }
    }
}
