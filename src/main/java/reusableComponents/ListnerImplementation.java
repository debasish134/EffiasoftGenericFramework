package reusableComponents;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.TimeZone;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import io.appium.java_client.AppiumDriver;

/**
 * The {@code ListnerImplementation} class implements TestNG's {@link ITestListener}
 * interface to provide customized logging and reporting during test execution.
 * <p>
 * This class generates ExtentReports, logs test execution status, captures screenshots 
 * on failure or skip, and maintains detailed test reports for both Selenium and Appium executions.
 * It also reads locale, culture, and timezone details from a properties file to include 
 * in the report metadata.
 * </p>
 *
 * <ul>
 *   <li>Initializes and flushes ExtentReports</li>
 *   <li>Logs test start, success, failure, and skip events</li>
 *   <li>Captures screenshots on test failure and skip</li>
 *   <li>Supports both Selenium WebDriver and AppiumDriver</li>
 *   <li>Appends system info such as browser, locale, culture, timezone, etc. to the report</li>
 * </ul>
 *
 * <p>
 * <strong>Dependencies:</strong><br>
 * - Log4j for logging<br>
 * - ExtentReports for reporting<br>
 * - WebDriverUtility for screenshot capturing and date formatting<br>
 * - PropertyFileUtility for reading test configuration values<br>
 * </p>
 *
 * @author Debasish Panda
 * @version 1.0
 * @since 2025
 */
public class ListnerImplementation implements ITestListener {
   // private static final Logger logger = LogManager.getLogger(ListnerImplementation.class);
   // private static final Logger errorLogger = LogManager.getLogger(IpathConstant.error); // For ERROR logs
    
    
    private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();
    private static ExtentReports reports;
    PropertyFileUtility putil = new PropertyFileUtility();

    String locale = putil.getPropertyFileData("locale", IpathConstant.propertyFIlepath);
    String culture = putil.getPropertyFileData("culture", IpathConstant.propertyFIlepath);
    String timezone = putil.getPropertyFileData("timezone", IpathConstant.propertyFIlepath);

    /**
     * Ensures that the specified folder exists. If the folder does not exist, 
     * it attempts to create the directory structure. Logs the result of the 
     * folder creation attempt using {@code logger} and {@code errorLogger}.
     *
     * @param folderPath the full path of the folder to be checked or created
     */
    private void ensureFolderExists(String folderPath) {
        File folder = new File(folderPath);
        if (!folder.exists()) {
            boolean isCreated = folder.mkdirs();
            if (isCreated) {
            	BaseTest.getLogger(ListnerImplementation.class).info("Report folder created successfully at: " + folderPath);
            } else {
            	BaseTest.getErrorLogger().error("Failed to create report folder at: " + folderPath);
            }
        } else {
        	BaseTest.getLogger(ListnerImplementation.class).info("Report folder already exists at: " + folderPath);
        }
    }

    /**
     * Retrieves the current thread-local instance of {@link ExtentTest}.
     * This method is typically used to log test steps in a thread-safe manner 
     * during parallel test execution.
     *
     * @return the {@link ExtentTest} instance associated with the current thread
     */
    public static ExtentTest getTest() {
        return test.get();
    }

    /**
     * Invoked each time before a test method is invoked.
     * This method initializes a new {@link ExtentTest} instance for the current test method,
     * sets it in the thread-local storage, and logs the start of test execution.
     * If the ExtentReports instance is not initialized, it logs an error.
     *
     * @param result the {@link ITestResult} containing information about the test method
     *               that is about to be executed
     */
    public void onTestStart(ITestResult result) {
        String methodName = result.getMethod().getMethodName();
        String testClassName = result.getTestClass().getName();

        if (reports != null) {
            ExtentTest extentTest = reports.createTest(methodName);
            test.set(extentTest);
            
           /* if (BaseTest.swebDriver != null) {
                ThreadContext.put("type", "selenium");
            } else if (BaseTest.smobileDriver != null) {
                ThreadContext.put("type", "appium");
            }*/
            
            BaseTest.getLogger(ListnerImplementation.class).info(testClassName + " " + methodName + "-----> Test script execution started");
            
         // Clear context after logging
          //  ThreadContext.clearAll();
        } else {
        	BaseTest.getErrorLogger().error(testClassName + " " + methodName + "---> ExtentReports is not initialized.");
        }
    }

    /**
     * Invoked each time a test method succeeds.
     * Logs the test status as PASS in the associated {@link ExtentTest} instance
     * and writes an info-level log message indicating successful execution.
     * If the ExtentTest is not initialized, a warning is logged.
     *
     * @param result the {@link ITestResult} containing information about the successfully executed test method
     */
    public void onTestSuccess(ITestResult result) {
        String methodName = result.getMethod().getMethodName();
        String testClassName = result.getTestClass().getName();
        
     /*   if (getTest() != null) {
            // Set context for logging
            if (BaseTest.swebDriver != null) {
                ThreadContext.put("type", "selenium");
            } else if (BaseTest.smobileDriver != null) {
                ThreadContext.put("type", "appium");
            }
        }*/

        if (getTest() != null) {
            getTest().log(Status.PASS, methodName + " ----> pass");
        } else {
        	BaseTest.getErrorLogger().warn(testClassName + " " + methodName + " ----> ExtentTest is not initialized.");
        }

        BaseTest.getLogger(ListnerImplementation.class).info(testClassName + " " + methodName + " -----> Test script execution success");
        ThreadContext.clearAll();
    }

    /**
     * Invoked each time a test method fails.
     * Logs the failure status and exception in the associated {@link ExtentTest} instance,
     * captures a screenshot of the failure (either from Selenium WebDriver or AppiumDriver),
     * and attaches it to the report. Logs the failure event and any errors encountered during
     * screenshot capture or attachment.
     *
     * @param result the {@link ITestResult} containing information about the failed test method,
     *               including the exception thrown
     */
    public void onTestFailure(ITestResult result) {
        String methodName = result.getMethod().getMethodName();
        String testClassName = result.getTestClass().getName();
        Throwable throwable = result.getThrowable();

        ExtentTest extentTest = getTest();
        if (extentTest != null) {
            extentTest.log(Status.FAIL, testClassName + " " + methodName + " ----> Failed");
            extentTest.log(Status.FAIL, "Exception: " + throwable);
            extentTest.fail(throwable);
        }

        
        // Set context before error logging
       /* if (BaseTest.swebDriver != null) {
            ThreadContext.put("type", "selenium");
        } else if (BaseTest.smobileDriver != null) {
            ThreadContext.put("type", "appium");
        }*/
        
        BaseTest.getErrorLogger().error(testClassName + " " + methodName + " -----> Test failed", throwable);
        
       // ThreadContext.clearAll();
        
        String screenshotName = methodName + "-" + new WebDriverUtility().getModiedDate();
        String path = null;

        try {
            if (BaseTest.swebDriver != null) {
                path = new WebDriverUtility().screenshotEntirePage(BaseTest.swebDriver, screenshotName);
            } else if (BaseTest.smobileDriver != null) {
                path = new WebDriverUtility().screenshotEntirePage(BaseTest.smobileDriver, screenshotName);
            }

            if (extentTest != null && path != null) {
                extentTest.addScreenCaptureFromPath(path);
                extentTest.log(Status.INFO, "Screenshot captured at failure.");
            }
        } catch (Exception e) {
        	BaseTest.getErrorLogger().error("Failed to capture or attach screenshot", e);
            if (extentTest != null) {
                extentTest.log(Status.WARNING, "Screenshot attachment failed.");
            }
        }
    }

    /**
     * Invoked each time a test method is skipped.
     * Logs the skip status and reason in the associated {@link ExtentTest} instance,
     * captures a screenshot using either Selenium WebDriver or AppiumDriver,
     * and attaches it to the test report. Logs a warning about the skip event
     * and any issues that occur during screenshot capture or attachment.
     *
     * @param result the {@link ITestResult} containing information about the skipped test method,
     *               including the reason for skipping (if any)
     */
    @Override
    public void onTestSkipped(ITestResult result) {
        String methodName = result.getMethod().getMethodName();
        String testClassName = result.getTestClass().getName();
        Throwable throwable = result.getThrowable();

        ExtentTest extentTest = getTest();
        if (extentTest != null) {
            extentTest.log(Status.SKIP, testClassName + " " + methodName + " ----> Skipped");
            extentTest.log(Status.SKIP, "Skip Reason: " + throwable);
            extentTest.skip(throwable);
        }
        
        
   /*  // Set context before logging skip warning
        if (BaseTest.swebDriver != null) {
            ThreadContext.put("type", "selenium");
        } else if (BaseTest.smobileDriver != null) {
            ThreadContext.put("type", "appium");
        }*/

        BaseTest.getErrorLogger().warn(testClassName + " " + methodName + " -----> Test skipped", throwable);
        
       // ThreadContext.clearAll();

        String screenshotName = methodName + "-" + new WebDriverUtility().getModiedDate();
        String path = null;

        try {
            if (BaseTest.swebDriver != null) {
                path = new WebDriverUtility().screenshotEntirePage(BaseTest.swebDriver, screenshotName);
            } else if (BaseTest.smobileDriver != null) {
                path = new WebDriverUtility().screenshotEntirePage(BaseTest.smobileDriver, screenshotName);
            }

            if (extentTest != null && path != null) {
                extentTest.addScreenCaptureFromPath(path);
                extentTest.log(Status.INFO, "Screenshot captured at test skip.");
            }
        } catch (Exception e) {
        	BaseTest.getErrorLogger().error("Failed to capture or attach screenshot", e);
            if (extentTest != null) {
                extentTest.log(Status.WARNING, "Screenshot attachment failed.");
            }
        }
    }

    /**
     * Invoked before any test methods in the suite are run.
     * Initializes the ExtentReports configuration by setting up the report file path,
     * customizing the report appearance and metadata, and attaching a {@link ExtentSparkReporter}.
     * Also logs suite-level execution start and includes system/environment details
     * like locale, culture, and timezone in the report.
     *
     * @param context the {@link ITestContext} providing context for the test suite execution
     */
    public void onStart(ITestContext context) {
        ensureFolderExists(IpathConstant.extenreportpath);

        ExtentSparkReporter htmlReport = new ExtentSparkReporter(IpathConstant.extenreportpath + "Report-" + new WebDriverUtility().getModiedDate() + ".html");
        htmlReport.config().setDocumentTitle("JB App Execution report");
        htmlReport.config().setTheme(Theme.DARK);
        htmlReport.config().setReportName("JB_App_Execution_report");

        reports = new ExtentReports();
        reports.attachReporter(htmlReport);
        reports.setSystemInfo("ProjectName", "JB_POS_App");
        reports.setSystemInfo("Execution date", new WebDriverUtility().getModiedDate());
        reports.setSystemInfo("Environment", "QA");
        reports.setSystemInfo("BaseBrowser", "chrome");
        reports.setSystemInfo("Executed By", "Automation Team");

        reports.setSystemInfo("Locale", locale != null ? locale : Locale.getDefault().toString());
        reports.setSystemInfo("Culture", culture != null ? culture : Locale.getDefault().toString());
        reports.setSystemInfo("Timezone", timezone != null ? timezone : TimeZone.getDefault().getID());

       // logger.info("Suite level execution started");
    }

    /**
     * Invoked after all the test methods in the suite have run.
     * Logs the execution summary including the total number of tests, passed tests, 
     * failed tests, skipped tests, and pass percentage in the ExtentReports.
     * Also logs the overall status based on the results (passed, failed, or skipped).
     * Finally, flushes the report to ensure all the logged data is written to the report file.
     *
     * @param context the {@link ITestContext} containing information about the entire test suite execution
     */
    

    
    public void onFinish(ITestContext context) {
    	
    	// Set logging type depending on driver presence
        if (BaseTest.swebDriver != null) {
            ThreadContext.put("type", "selenium");
        } else if (BaseTest.smobileDriver != null) {
            ThreadContext.put("type", "appium");
        }
        int totalTests = context.getAllTestMethods().length;
        int passedTests = context.getPassedTests().size();
        int failedTests = context.getFailedTests().size();
        int skippedTests = context.getSkippedTests().size();
        double passPercentage = (passedTests * 100.0) / totalTests;

        ExtentTest summaryTest = reports.createTest("Execution Summary");
        summaryTest.log(Status.INFO, "Total Tests: " + totalTests);
        summaryTest.log(Status.INFO, "Passed: " + passedTests);
        summaryTest.log(Status.INFO, "Failed: " + failedTests);
        summaryTest.log(Status.INFO, "Skipped: " + skippedTests);
        summaryTest.log(Status.INFO, "Pass Percentage: " + passPercentage + "%");

        if (failedTests > 0) {
            summaryTest.log(Status.FAIL, "Execution Summary: Some tests failed");
        } else if (skippedTests > 0 && passedTests == 0) {
            summaryTest.log(Status.SKIP, "Execution Summary: All tests were skipped");
        } else {
            summaryTest.log(Status.PASS, "Execution Summary: All tests passed");
        }

        
        // Example of logging this info to the appropriate log file (selenium or appium)
        BaseTest.getLogger(ListnerImplementation.class).info("Test Suite finished with summary: Total=" + totalTests + ", Passed=" + passedTests 
                    + ", Failed=" + failedTests + ", Skipped=" + skippedTests + ", Pass %=" + passPercentage);
        
        if (reports != null) {
            reports.flush();
        } else {
        	BaseTest.getErrorLogger().error("ExtentReports is not initialized. Unable to flush.");
        }
        // Clear the thread context so it does not leak
       // ThreadContext.clearAll();
    }
    
       
    
}
