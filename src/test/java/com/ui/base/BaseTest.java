package com.ui.base;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.ui.browser.PlaywrightManager;
import com.ui.config.ConfigReader;
import com.ui.listeners.ScreenshotListener;
import com.ui.utils.ArtifactPaths;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Listeners;

/**
 * Parent of every test class.
 * - one Browser per test class        (@BeforeClass / @AfterClass)
 * - a fresh BrowserContext + Page per test, opened on the base URL, with a trace saved to target/traces
 *                                     (@BeforeMethod / @AfterMethod)
 * CONCEPTS: SRP (tests hold only steps + assertions), inheritance, TestNG lifecycle annotations.
 *
 * The listener is registered here, not in testng.xml, so it works however the tests are started
 * (full suite, mvn test -Dtest=..., or the IDE) and is registered exactly once.
 */
@Listeners(ScreenshotListener.class)
public abstract class BaseTest {

    @BeforeSuite(alwaysRun = true)
    public void configureAssertions() {
        // Web-first assertions (assertThat) retry until this timeout - no Thread.sleep needed anywhere
        PlaywrightAssertions.setDefaultAssertionTimeout(
                ConfigReader.getInstance().getTimeout("timeoutSeconds").toMillis());
    }

    @BeforeClass(alwaysRun = true)
    public void startBrowser() {
        PlaywrightManager.startBrowser();
    }

    @BeforeMethod(alwaysRun = true)
    public void startTest() {
        PlaywrightManager.startContext();
        PlaywrightManager.getContext().tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true));
        page().navigate("/"); // relative to baseUrl
    }

    @AfterMethod(alwaysRun = true)
    public void finishTest(ITestResult result) {
        try {
            PlaywrightManager.getContext().tracing().stop(new Tracing.StopOptions()
                    .setPath(ArtifactPaths.trace(result)));
        } finally {
            PlaywrightManager.closeContext(); // always close, even if saving the trace failed
        }
    }

    @AfterClass(alwaysRun = true)
    public void stopBrowser() {
        PlaywrightManager.closeBrowser();
    }

    /** The current test's page, for page-level assertions such as assertThat(page()).hasURL(...). */
    protected Page page() {
        return PlaywrightManager.getPage();
    }
}
