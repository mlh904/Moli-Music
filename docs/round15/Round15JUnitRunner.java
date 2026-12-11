import java.nio.file.*;
import org.junit.runner.*;
import org.junit.runner.notification.*;
import org.json.*;

/** No environment failures are treated as passes. Protocol tests use in-process HTTP responses. */
public class Round15JUnitRunner {
    public static void main(String[] args) throws Exception {
        Class<?>[] classes = new Class<?>[args.length];
        for (int i = 0; i < args.length; i++) classes[i] = Class.forName(args[i]);
        JSONArray assumptions = new JSONArray();
        JUnitCore core = new JUnitCore();
        core.addListener(new RunListener() {
            public void testAssumptionFailure(Failure failure) { assumptions.put(failure.toString()); }
        });
        Result result = core.run(classes);
        JSONArray failures = new JSONArray();
        for (Failure failure : result.getFailures()) {
            failures.put(failure.toString());
            System.out.println(failure.getTrace());
        }
        JSONObject report = new JSONObject()
            .put("runner", "Current main/test Kotlin + JUnitCore; cached dependencies/generated code; no Gradle or APK")
            .put("testsRun", result.getRunCount())
            .put("passed", result.getRunCount() - result.getFailureCount() - assumptions.length())
            .put("failed", result.getFailureCount()).put("failures", failures)
            .put("ignored", result.getIgnoreCount()).put("assumptionSkips", assumptions)
            .put("testDurationMs", result.getRunTime());
        Files.writeString(Path.of(".codex-work/round15-validation/junit.json"), report.toString(2) + "\n");
        System.out.println(report.toString(2));
        if (result.getFailureCount() > 0 || assumptions.length() > 0 || result.getIgnoreCount() > 0) System.exit(1);
    }
}
