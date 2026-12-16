package utils;

import base.BaseTest;

import com.aventstack.extentreports.ExtentTest;

import org.testng.IConfigurationListener;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public class TestListener implements
        ITestListener,
        IInvokedMethodListener,
        IConfigurationListener {

    private static final String REPORT_TEST =
            "extentTest";

    private static final String SCREENSHOT =
            "screenshotPath";


    // Initialize Report

    @Override
    public void onStart(ITestContext context) {

        ExtentReport.getReport();

        System.out.println(
                "Test Execution Started"
        );
    }


    // Create Report Entry

    private ExtentTest getTest(ITestResult result) {

        ExtentTest test = (ExtentTest)
                result.getAttribute(REPORT_TEST);

        if (test == null) {

            String description =
                    result.getMethod().getDescription();

            if (description == null
                    || description.isBlank()) {

                description =
                        result.getMethod().getMethodName();
            }

            test = ExtentReport.getReport()
                    .createTest(description);

            test.assignCategory(
                    result.getTestClass()
                            .getRealClass()
                            .getSimpleName()
            );

            result.setAttribute(REPORT_TEST, test);
        }

        return test;
    }


    // Test Start

    @Override
    public void onTestStart(ITestResult result) {

        ExtentTest test = getTest(result);

        test.info("Test execution started");

        System.out.println(
                "Executing: "
                        + result.getMethod().getMethodName()
        );
    }


    // Capture Screenshot Before Browser Closes

    @Override
    public void afterInvocation(
            IInvokedMethod method,
            ITestResult result) {

        if (method.isTestMethod()
                && result.getStatus() == ITestResult.FAILURE
                && result.getInstance() instanceof BaseTest) {

            BaseTest baseTest =
                    (BaseTest) result.getInstance();

            String screenshot =
                    ScreenshotUtils.captureScreenshot(
                            baseTest.getPage(),
                            result.getMethod().getMethodName()
                    );

            if (screenshot != null) {

                result.setAttribute(
                        SCREENSHOT, screenshot
                );
            }
        }
    }


    // Passed Test

    @Override
    public void onTestSuccess(ITestResult result) {

        ExtentTest test = getTest(result);

        test.pass("Test executed successfully");

        logExecutionTime(result, test);

        System.out.println(
                "PASS: "
                        + result.getMethod().getMethodName()
        );
    }


    // Failed Test

    @Override
    public void onTestFailure(ITestResult result) {

        ExtentTest test = getTest(result);

        String methodName =
                result.getMethod().getMethodName();

        Throwable error = result.getThrowable();

        String errorMessage = error != null
                ? error.toString()
                : "Unknown failure";

        boolean suspectedBug =
                (methodName.equals("problemUserCartTest")
                        || methodName.equals("problemUserCheckoutTest"))
                        && error instanceof AssertionError;


        if (suspectedBug) {

            test.assignCategory(
                    "Suspected Application Bug"
            );

            test.warning(
                    "WARNING: Possible application defect"
            );

            test.warning(
                    "Expected application behaviour "
                            + "does not match actual behaviour"
            );

            test.warning(errorMessage);

            test.info(
                    "Human validation and AI analysis required"
            );

            test.info(
                    "Original TestNG status: FAILED"
            );

            System.out.println(
                    "SUSPECTED APPLICATION BUG: "
                            + methodName
            );

        } else {

            test.assignCategory(
                    "Failure - Investigation Required"
            );

            test.fail("Test execution failed");

            if (error != null) {

                test.fail(error);
            }

            test.info(
                    "Investigate application, automation "
                            + "and environment causes"
            );

            System.out.println(
                    "FAIL: " + methodName
            );
        }

        attachScreenshot(result, test);

        logExecutionTime(result, test);
    }


    // Attach Screenshot To HTML Report

    private void attachScreenshot(
            ITestResult result,
            ExtentTest test) {

        String screenshot = (String)
                result.getAttribute(SCREENSHOT);

        if (screenshot == null) {

            test.info("Screenshot not available");

            return;
        }

        try {

            byte[] imageBytes = Files.readAllBytes(
                    Path.of(screenshot)
            );

            String base64Image = Base64.getEncoder()
                    .encodeToString(imageBytes);

            test.addScreenCaptureFromBase64String(
                    base64Image
            );

            test.info(
                    "Screenshot attached successfully"
            );

            test.info(
                    "Evidence file: " + screenshot
            );

        } catch (Exception e) {

            test.info(
                    "Unable to attach screenshot: "
                            + e.getMessage()
            );
        }
    }


    // Skipped Test

    @Override
    public void onTestSkipped(ITestResult result) {

        ExtentTest test = getTest(result);

        test.skip("Test execution skipped");

        if (result.getThrowable() != null) {

            test.skip(result.getThrowable());
        }
    }


    // Setup or Teardown Failure

    @Override
    public void onConfigurationFailure(
            ITestResult result) {

        ExtentTest test = ExtentReport.getReport()
                .createTest(
                        "Configuration Failure: "
                                + result.getMethod()
                                .getMethodName()
                );

        test.assignCategory("Framework Error");

        test.fail("Setup or teardown failed");

        if (result.getThrowable() != null) {

            test.fail(result.getThrowable());
        }
    }


    // Execution Time

    private void logExecutionTime(
            ITestResult result,
            ExtentTest test) {

        long duration = Math.max(
                0,
                result.getEndMillis()
                        - result.getStartMillis()
        );

        test.info(
                "Execution Time: "
                        + duration + " ms"
        );
    }


    // Finish Report

    @Override
    public void onFinish(ITestContext context) {

        ExtentReport.flushReport();

        System.out.println(
                "Test Execution Completed"
        );
    }
}