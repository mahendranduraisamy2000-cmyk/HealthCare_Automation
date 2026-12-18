package com.egypt.listener;

import java.awt.Desktop;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestNGMethod;

/**
 * Reusable opt-in TestNG listener that automatically isolates Allure results per module run,
 * generates a standalone single-file Allure HTML report using the local or PATH Allure CLI,
 * saves it under {@code target/individual-allure-reports} (configurable), and opens
 * it in Chrome — even when scenarios fail or are broken.
 *
 * <p>Opt-in usage on any individual module runner:</p>
 * <pre>{@code
 * @Listeners(AllureReportListener.class)
 * public class MyModuleRunner extends AbstractTestNGCucumberTests { ... }
 * }</pre>
 *
 * <p>Optional system properties / environment variables:</p>
 * <ul>
 *   <li>{@code -Dallure.auto.report=false} — disables automatic report generation.</li>
 *   <li>{@code -Dallure.auto.open=false} — generates and saves the report without launching Chrome.</li>
 *   <li>{@code -Dallure.individual.report.dir=<path>} or {@code ALLURE_INDIVIDUAL_REPORT_DIR} — overrides the output directory.</li>
 *   <li>{@code -Dallure.cli.path=<path>} or {@code ALLURE_HOME} — overrides the Allure CLI location (otherwise checks bundled {@code .allure} and {@code PATH}).</li>
 * </ul>
 */
public class AllureReportListener implements ISuiteListener {

    private static final String DEFAULT_OUTPUT_DIR = "target/individual-allure-reports";
    private static final String ALLURE_RESULTS_PROP = "allure.results.directory";
    private static final DateTimeFormatter RUN_TS_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private final AtomicBoolean initialized = new AtomicBoolean(false);
    private final AtomicBoolean generated = new AtomicBoolean(false);

    private volatile String moduleName = "Module";
    private volatile String runTimestamp = "";
    private volatile Path isolatedResultsDir;
    private volatile String previousAllureResultsDir;

    @Override
    public void onStart(ISuite suite) {
        if (!isAutoReportEnabled() || !initialized.compareAndSet(false, true)) {
            return;
        }
        try {
            this.moduleName = resolveModuleName(suite);
            this.runTimestamp = LocalDateTime.now().format(RUN_TS_FORMAT);
            this.previousAllureResultsDir = System.getProperty(ALLURE_RESULTS_PROP);

            Path projectRoot = resolveProjectRoot();
            this.isolatedResultsDir = projectRoot
                    .resolve("target")
                    .resolve("allure-results-isolated")
                    .resolve(moduleName + "_" + runTimestamp);

            if (Files.exists(isolatedResultsDir)) {
                deleteDirectoryQuietly(isolatedResultsDir);
            }
            Files.createDirectories(isolatedResultsDir);

            // Set BEFORE AbstractTestNGCucumberTests.setUpClass() initializes AllureCucumber7Jvm.
            System.setProperty(ALLURE_RESULTS_PROP, isolatedResultsDir.toAbsolutePath().toString());
            System.out.println("[AllureReportListener] Module detected: " + moduleName);
            System.out.println("[AllureReportListener] Isolated Allure results -> "
                    + isolatedResultsDir.toAbsolutePath());
        } catch (Exception e) {
            System.err.println("[AllureReportListener] STATUS: FAILED (onStart) - Unable to isolate Allure results: "
                    + e.getMessage());
            e.printStackTrace(System.err);
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        if (!isAutoReportEnabled() || !generated.compareAndSet(false, true)) {
            return;
        }
        try {
            if (isolatedResultsDir == null || !Files.exists(isolatedResultsDir)) {
                System.err.println("[AllureReportListener] Isolated results directory not found; skipping report.");
                return;
            }

            if (isDryRun()) {
                System.out.println("[AllureReportListener] Cucumber dry-run detected; skipping HTML generation.");
                return;
            }

            if (!waitForAllureResultsFinalized(isolatedResultsDir, 5000L)) {
                System.err.println("[AllureReportListener] STATUS: FAILED - No Allure result files found in "
                        + isolatedResultsDir.toAbsolutePath());
                return;
            }

            Path projectRoot = resolveProjectRoot();
            copyOptionalAllureMetadata(projectRoot.resolve("target").resolve("allure-results"), isolatedResultsDir);

            Path allureBat = resolveAllureExecutable(projectRoot);
            if (allureBat == null || !Files.exists(allureBat)) {
                System.err.println("[AllureReportListener] STATUS: FAILED - Allure CLI not found. "
                        + "Configure -Dallure.cli.path, ALLURE_HOME, add allure to PATH, or place it under .allure/allure-2.30.0/bin.");
                return;
            }

            Path tempReportDir = projectRoot
                    .resolve("target")
                    .resolve("allure-report-isolated")
                    .resolve(moduleName + "_" + runTimestamp);
            if (Files.exists(tempReportDir)) {
                deleteDirectoryQuietly(tempReportDir);
            }
            Files.createDirectories(tempReportDir);

            boolean ok = generateSingleFileReport(allureBat, isolatedResultsDir, tempReportDir, projectRoot);
            if (!ok) {
                System.err.println("[AllureReportListener] STATUS: FAILED - Allure CLI report generation failed for "
                        + moduleName);
                return;
            }

            Path generatedIndex = tempReportDir.resolve("index.html");
            if (!Files.exists(generatedIndex)) {
                System.err.println("[AllureReportListener] STATUS: FAILED - Expected single-file report missing: "
                        + generatedIndex.toAbsolutePath());
                return;
            }

            Path outputDir = resolveOutputDirectory(projectRoot);
            Files.createDirectories(outputDir);

            String reportFileName = moduleName + "_AllureReport_" + runTimestamp + ".html";
            Path finalReportPath = outputDir.resolve(reportFileName);
            Files.copy(generatedIndex, finalReportPath, StandardCopyOption.REPLACE_EXISTING);

            System.out.println("========================================================================");
            System.out.println("[AllureReportListener] STATUS: SUCCESS (" + moduleName + ")");
            System.out.println("[AllureReportListener] Report Path: " + finalReportPath.toAbsolutePath());
            System.out.println("========================================================================");

            if (isAutoOpenEnabled()) {
                openReportInChrome(finalReportPath);
            }
        } catch (Exception e) {
            // Preserve genuine TestNG pass/fail/broken outcomes, while printing full error details.
            System.err.println("[AllureReportListener] STATUS: FAILED - Error while generating/opening Allure report: "
                    + e.getMessage());
            e.printStackTrace(System.err);
        } finally {
            restoreAllureProperty();
        }
    }

    /**
     * Resolves a clean module name from the executing TestNG runner class.
     * Example: {@code AutoInsurancePostingRunner} -> {@code AutoInsurancePosting}.
     */
    static String resolveModuleName(ISuite suite) {
        if (suite != null) {
            List<ITestNGMethod> methods = suite.getAllMethods();
            if (methods != null) {
                for (ITestNGMethod method : methods) {
                    if (method.getTestClass() != null && method.getTestClass().getRealClass() != null) {
                        String simple = method.getTestClass().getRealClass().getSimpleName();
                        if (!"AbstractTestNGCucumberTests".equals(simple)) {
                            return sanitizeModuleName(simple);
                        }
                    }
                    if (method.getRealClass() != null) {
                        String simple = method.getRealClass().getSimpleName();
                        if (!"AbstractTestNGCucumberTests".equals(simple)) {
                            return sanitizeModuleName(simple);
                        }
                    }
                }
            }
            if (suite.getXmlSuite() != null && suite.getXmlSuite().getTests() != null) {
                for (org.testng.xml.XmlTest xmlTest : suite.getXmlSuite().getTests()) {
                    if (xmlTest.getXmlClasses() != null) {
                        for (org.testng.xml.XmlClass xmlClass : xmlTest.getXmlClasses()) {
                            String fqcn = xmlClass.getName();
                            if (fqcn != null && !fqcn.isBlank()) {
                                int dot = fqcn.lastIndexOf('.');
                                String simple = dot >= 0 ? fqcn.substring(dot + 1) : fqcn;
                                if (!"AbstractTestNGCucumberTests".equals(simple)) {
                                    return sanitizeModuleName(simple);
                                }
                            }
                        }
                    }
                }
            }
            if (suite.getName() != null && !suite.getName().isBlank()) {
                return sanitizeModuleName(suite.getName());
            }
        }
        return "Module";
    }

    static String sanitizeModuleName(String rawName) {
        String name = rawName == null ? "Module" : rawName.trim();
        name = name.replaceAll("(TestRunner|Runner|Tests|Test)$", "");
        name = name.replaceAll("[^A-Za-z0-9_-]", "_");
        name = name.replaceAll("_+", "_").replaceAll("^_|_$", "");
        return name.isEmpty() ? "Module" : name;
    }

    /**
     * Polls the isolated Allure results directory until at least one {@code *-result.json} exists
     * and the directory file count and total size remain stable across consecutive checks.
     */
    private boolean waitForAllureResultsFinalized(Path resultsDir, long maxWaitMs) {
        long deadline = System.currentTimeMillis() + maxWaitMs;
        long lastCount = -1;
        long lastBytes = -1;
        int stableChecks = 0;

        while (System.currentTimeMillis() < deadline) {
            long[] stats = inspectResultsDir(resultsDir);
            long resultJsonCount = stats[0];
            long totalFileCount = stats[1];
            long totalBytes = stats[2];

            if (resultJsonCount > 0 && totalFileCount == lastCount && totalBytes == lastBytes) {
                stableChecks++;
                if (stableChecks >= 2) {
                    return true;
                }
            } else {
                stableChecks = 0;
            }
            lastCount = totalFileCount;
            lastBytes = totalBytes;

            try {
                TimeUnit.MILLISECONDS.sleep(250L);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        return inspectResultsDir(resultsDir)[0] > 0;
    }

    private long[] inspectResultsDir(Path dir) {
        long resultJson = 0;
        long files = 0;
        long bytes = 0;
        try (Stream<Path> stream = Files.list(dir)) {
            for (Path p : (Iterable<Path>) stream::iterator) {
                if (Files.isRegularFile(p)) {
                    files++;
                    bytes += Files.size(p);
                    if (p.getFileName().toString().endsWith("-result.json")) {
                        resultJson++;
                    }
                }
            }
        } catch (IOException ignored) {
            // Directory temporarily busy
        }
        return new long[] { resultJson, files, bytes };
    }

    private boolean generateSingleFileReport(Path allureExe, Path resultsDir, Path reportDir, Path workDir)
            throws IOException, InterruptedException {
        ProcessBuilder pb = isWindows()
                ? new ProcessBuilder(
                        "cmd.exe", "/c",
                        allureExe.toAbsolutePath().toString(),
                        "generate",
                        resultsDir.toAbsolutePath().toString(),
                        "--clean",
                        "--single-file",
                        "-o",
                        reportDir.toAbsolutePath().toString())
                : new ProcessBuilder(
                        allureExe.toAbsolutePath().toString(),
                        "generate",
                        resultsDir.toAbsolutePath().toString(),
                        "--clean",
                        "--single-file",
                        "-o",
                        reportDir.toAbsolutePath().toString());
        pb.directory(workDir.toFile());
        pb.redirectErrorStream(true);

        Process proc = pb.start();
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append(System.lineSeparator());
            }
        }
        boolean finished = proc.waitFor(120, TimeUnit.SECONDS);
        if (!finished) {
            proc.destroyForcibly();
            System.err.println("[AllureReportListener] Allure CLI timed out after 120s.");
            return false;
        }
        if (proc.exitValue() != 0) {
            System.err.println("[AllureReportListener] Allure CLI exited with code "
                    + proc.exitValue() + ":\n" + output);
            return false;
        }
        return true;
    }

    private void openReportInChrome(Path reportHtml) {
        String reportUri = reportHtml.toAbsolutePath().toUri().toString();
        String chromeExe = findChromeExecutable();
        try {
            if (chromeExe != null) {
                new ProcessBuilder(chromeExe, reportUri).start();
                System.out.println("[AllureReportListener] Opened report in Chrome: " + reportUri);
                return;
            }
            new ProcessBuilder("cmd.exe", "/c", "start", "chrome", reportUri).start();
            System.out.println("[AllureReportListener] Launched Chrome via shell for: " + reportUri);
        } catch (Exception e) {
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(reportHtml.toAbsolutePath().toUri());
                    System.out.println("[AllureReportListener] Opened report in default browser: " + reportUri);
                    return;
                }
            } catch (Exception ignored) {
                // Fall through to log
            }
            System.err.println("[AllureReportListener] Report saved, but could not auto-open Chrome: "
                    + e.getMessage());
        }
    }

    private String findChromeExecutable() {
        String localAppData = System.getenv("LOCALAPPDATA");
        String[] candidates = new String[] {
                "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe",
                "C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe",
                localAppData == null ? "" : localAppData + "\\Google\\Chrome\\Application\\chrome.exe"
        };
        for (String path : candidates) {
            if (path != null && !path.isEmpty() && new File(path).isFile()) {
                return path;
            }
        }
        return null;
    }

    private Path resolveProjectRoot() {
        return Paths.get(System.getProperty("user.dir")).toAbsolutePath();
    }

    private Path resolveOutputDirectory(Path projectRoot) {
        String configured = System.getProperty("allure.individual.report.dir", "").trim();
        if (configured.isEmpty()) {
            String env = System.getenv("ALLURE_INDIVIDUAL_REPORT_DIR");
            configured = env == null ? "" : env.trim();
        }
        if (configured.isEmpty()) {
            return projectRoot.resolve("target").resolve("individual-allure-reports");
        }
        Path p = Paths.get(configured);
        return p.isAbsolute() ? p : projectRoot.resolve(p);
    }

    private Path resolveAllureExecutable(Path projectRoot) {
        boolean win = isWindows();
        String configured = System.getProperty("allure.cli.path", "").trim();
        if (!configured.isEmpty()) {
            Path custom = Paths.get(configured);
            if (Files.isDirectory(custom)) {
                custom = custom.resolve("bin").resolve(win ? "allure.bat" : "allure");
            }
            if (Files.isRegularFile(custom)) {
                return custom;
            }
        }
        Path bundled = projectRoot.resolve(".allure").resolve("allure-2.30.0").resolve("bin")
                .resolve(win ? "allure.bat" : "allure");
        if (Files.isRegularFile(bundled)) {
            return bundled;
        }
        String allureHome = System.getenv("ALLURE_HOME");
        if (allureHome != null && !allureHome.isBlank()) {
            Path envExe = Paths.get(allureHome, "bin", win ? "allure.bat" : "allure");
            if (Files.isRegularFile(envExe)) {
                return envExe;
            }
        }
        String pathEnv = System.getenv("PATH");
        if (pathEnv != null && !pathEnv.isBlank()) {
            String[] names = win ? new String[] { "allure.bat", "allure.cmd", "allure.exe", "allure" }
                    : new String[] { "allure" };
            for (String dir : pathEnv.split(File.pathSeparator)) {
                if (dir == null || dir.isBlank()) {
                    continue;
                }
                for (String name : names) {
                    Path candidate = Paths.get(dir.trim(), name);
                    if (Files.isRegularFile(candidate)) {
                        return candidate;
                    }
                }
            }
        }
        return null;
    }

    private boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).contains("win");
    }

    private boolean isAutoReportEnabled() {
        return !"false".equalsIgnoreCase(System.getProperty("allure.auto.report", "true"));
    }

    private boolean isAutoOpenEnabled() {
        return !"false".equalsIgnoreCase(System.getProperty("allure.auto.open", "true"));
    }

    private boolean isDryRun() {
        return "true".equalsIgnoreCase(System.getProperty("cucumber.execution.dry-run", "false"));
    }

    private void restoreAllureProperty() {
        if (previousAllureResultsDir == null) {
            System.clearProperty(ALLURE_RESULTS_PROP);
        } else {
            System.setProperty(ALLURE_RESULTS_PROP, previousAllureResultsDir);
        }
    }

    private void copyOptionalAllureMetadata(Path defaultResultsDir, Path targetIsolatedDir) {
        for (String metaFile : new String[] { "environment.properties", "categories.json" }) {
            Path src = defaultResultsDir.resolve(metaFile);
            Path dst = targetIsolatedDir.resolve(metaFile);
            if (Files.isRegularFile(src) && !Files.exists(dst)) {
                try {
                    Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException ignored) {
                    // Metadata is optional
                }
            }
        }
    }

    private void deleteDirectoryQuietly(Path dir) {
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {
                    // Best-effort cleanup
                }
            });
        } catch (IOException ignored) {
            // Best-effort cleanup
        }
    }
}
