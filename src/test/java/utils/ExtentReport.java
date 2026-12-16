package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExtentReport {

    private static ExtentReports extent;

    public static synchronized ExtentReports getReport() {

        if (extent == null) {

            try {

                Files.createDirectories(
                        Path.of("reports")
                );

            } catch (IOException e) {

                throw new RuntimeException(
                        "Unable to create reports folder", e
                );
            }

            ExtentSparkReporter spark =
                    new ExtentSparkReporter(
                            "reports/TestReport.html"
                    );

            spark.config().setDocumentTitle(
                    "AI-Assisted Software Testing"
            );

            spark.config().setReportName(
                    "SauceDemo Functional Testing Report"
            );

            spark.config().setTheme(Theme.DARK);

            extent = new ExtentReports();

            extent.attachReporter(spark);

            extent.setSystemInfo(
                    "Application", "SauceDemo"
            );

            extent.setSystemInfo(
                    "Tester", "QA Automation Tester"
            );

            extent.setSystemInfo(
                    "Operating System",
                    System.getProperty("os.name")
            );

            extent.setSystemInfo(
                    "Java Version",
                    System.getProperty("java.version")
            );

            extent.setSystemInfo(
                    "Automation Tool", "Playwright Java"
            );

            extent.setSystemInfo(
                    "Framework", "TestNG"
            );

            extent.setSystemInfo(
                    "AI Assistant", "ChatGPT Codex"
            );

            extent.setSystemInfo(
                    "MCP Server", "Playwright MCP"
            );

            extent.setSystemInfo(
                    "Browser", "Chromium"
            );
        }

        return extent;
    }

    public static synchronized void flushReport() {

        if (extent != null) {

            extent.flush();

            System.out.println(
                    "HTML Report Generated Successfully"
            );

            System.out.println(
                    "Location: reports/TestReport.html"
            );
        }
    }
}