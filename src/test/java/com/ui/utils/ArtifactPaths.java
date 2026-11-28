package com.ui.utils;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.testng.ITestResult;

/**
 * Builds file paths for test artifacts (traces, screenshots) in one place (DRY).
 * Names look like target/traces/LoginTest_validLogin_20261128_164312_123.zip:
 * the timestamp keeps DataProvider rows and parallel runs from overwriting each other.
 */
public final class ArtifactPaths {

    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ArtifactPaths() {
        // utility class - no instances
    }

    public static Path trace(ITestResult result) {
        return Path.of("target", "traces", baseName(result) + ".zip");
    }

    public static Path screenshot(ITestResult result) {
        return Path.of("target", "screenshots", baseName(result) + ".png");
    }

    private static String baseName(ITestResult result) {
        return result.getTestClass().getRealClass().getSimpleName()
                + "_" + result.getMethod().getMethodName()
                + "_" + LocalDateTime.now().format(TIMESTAMP);
    }
}
