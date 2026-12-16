package utils;

import com.microsoft.playwright.Page;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenshotUtils {

    public static String captureScreenshot(
            Page page, String testName) {

        if (page == null || page.isClosed()) {

            System.out.println(
                    "Screenshot unavailable: Page is closed"
            );

            return null;
        }

        try {

            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern(
                            "yyyyMMdd_HHmmss_SSS"
                    ));

            Path directory = Path.of("screenshots");

            Files.createDirectories(directory);

            String fileName = testName
                    + "_" + timestamp + ".png";

            Path screenshotPath =
                    directory.resolve(fileName);

            page.screenshot(
                    new Page.ScreenshotOptions()
                            .setPath(screenshotPath)
                            .setFullPage(true)
            );

            System.out.println(
                    "Screenshot saved: "
                            + screenshotPath
            );

            return screenshotPath
                    .toAbsolutePath()
                    .toString();

        } catch (Exception e) {

            System.out.println(
                    "Screenshot capture failed: "
                            + e.getMessage()
            );

            return null;
        }
    }
}