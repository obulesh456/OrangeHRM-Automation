package utils;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Saves screenshots to the screenshots/ folder (CI uploads this folder as an artifact)
 */
public class ScreenshotUtils {

    private static final String SCREENSHOT_DIR = "screenshots/";

    /**
     * Capture a screenshot and save it to screenshots/{testName}_{time}_t{thread}.png
     *
     * Used from the failure listener, so it never throws: if the screenshot cannot be
     * taken (for example the browser has crashed) the reason is logged with its stack
     * trace and null is returned. The original test failure is still reported.
     *
     * @return file path, or null if no screenshot could be taken
     */
    public static String captureScreenshot(WebDriver driver, String testName) {
        // millis + thread id: unique even when parallel tests fail at the same second
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date())
                + "_t" + Thread.currentThread().getId();
        String filePath = SCREENSHOT_DIR + testName + "_" + timestamp + ".png";

        try {
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(source, new File(filePath)); // creates the folder if needed
            LoggerUtils.info("Screenshot captured: " + filePath);
            return filePath;
        } catch (IOException | WebDriverException e) {
            LoggerUtils.error("Failed to capture screenshot for " + testName + ": " + e.getMessage(), e);
            return null;
        }
    }
}
