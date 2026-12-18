package com.egypt.utills;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Module-level synchronization and optional execution pacing.
 *
 * <p><b>Timeout:</b> 15 seconds by default. Override per run with {@code -Dwait.module.timeout=20}.
 *
 * <p><b>Pacing (learning / demo only):</b> reads {@code action.delay.ms} from config.properties
 * (default 0 = disabled). Turn it on for a run with {@code -Daction.delay.ms=1000}.
 * Pacing is applied only <i>after</i> the proper explicit wait has completed; it is never a
 * replacement for synchronization. This class holds the only sleep used for pacing, so page
 * objects and step definitions stay free of {@code Thread.sleep()}.
 */
public final class UiSync {

    public static final int DEFAULT_TIMEOUT_SECONDS = 15;

    private static final By BUSY_INDICATORS = By.cssSelector(
            ".ant-spin-spinning, .ant-btn-loading, .ant-skeleton-active, .ant-table-loading .ant-spin-spinning");

    private UiSync() {
    }

    /** Explicit wait timeout in seconds (15 locally; auto-scales to wait.explicit in headless/CI unless -Dwait.module.timeout is set). */
    public static int timeoutSeconds() {
        int configured = readInt("wait.module.timeout", -1);
        if (configured > 0) {
            return configured;
        }
        if (BaseClass.isHeadlessMode()) {
            return Math.max(DEFAULT_TIMEOUT_SECONDS, readInt("wait.explicit", 30));
        }
        return DEFAULT_TIMEOUT_SECONDS;
    }

    public static Duration timeout() {
        return Duration.ofSeconds(timeoutSeconds());
    }

    /** Configured pacing delay in milliseconds; 0 or a missing key disables pacing. */
    public static long actionDelayMs() {
        return Math.max(0, readInt("action.delay.ms", 0));
    }

    public static boolean isPacingEnabled() {
        return actionDelayMs() > 0;
    }

    /** Optional pause between meaningful UI actions. Does nothing when pacing is disabled. */
    public static void pace() {
        long ms = actionDelayMs();
        if (ms <= 0) {
            return;
        }
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Waits until no loading spinner, loading button or skeleton placeholder is visible. */
    public static void waitForBusyIndicatorsToClear(WebDriver driver) {
        new WebDriverWait(driver, timeout()).until(d -> {
            List<WebElement> busy = d.findElements(BUSY_INDICATORS);
            for (WebElement el : busy) {
                try {
                    if (el.isDisplayed()) {
                        return false;
                    }
                } catch (StaleElementReferenceException ignored) {
                    return false;
                }
            }
            return true;
        });
    }

    private static int readInt(String key, int fallback) {
        try {
            return Integer.parseInt(ConfigReader.get(key));
        } catch (RuntimeException e) {
            return fallback;
        }
    }
}
