package com.ui.listeners;

import java.nio.file.Path;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.ui.browser.PlaywrightManager;
import com.ui.utils.ArtifactPaths;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Saves a full-page screenshot whenever a test fails, for a quick look without opening the trace.
 * PATTERN: Observer - TestNG publishes test events; this listener subscribes to "test failed".
 * TestNG calls onTestFailure BEFORE @AfterMethod, so the page is still open here.
 */
public class ScreenshotListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();

        Page page;
        try {
            page = PlaywrightManager.getPage();
        } catch (IllegalStateException e) {
            System.out.println("[Screenshot] No page for " + testName + " - screenshot skipped");
            return;
        }

        // Never let the listener itself crash the run
        try {
            Path file = ArtifactPaths.screenshot(result);
            page.screenshot(new Page.ScreenshotOptions().setPath(file).setFullPage(true));
            System.out.println("[Screenshot] " + testName + " failed - saved " + file.toAbsolutePath());
        } catch (PlaywrightException e) {
            System.out.println("[Screenshot] Could not save screenshot for " + testName + ": " + e.getMessage());
        }
    }
}
