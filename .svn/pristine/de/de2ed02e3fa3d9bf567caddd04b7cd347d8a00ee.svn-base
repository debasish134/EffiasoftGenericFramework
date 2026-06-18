package appiumComponents;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.screenrecording.CanRecordScreen;
import reusableComponents.BaseTest;
import reusableComponents.IpathConstant;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Base64;

/**
 * The {@code ScreenRecorderUtility} class is responsible for starting and stopping
 * screen recording during test execution for mobile automation.
 * 
 * <p>Responsibilities:</p>
 * <ul>
 *   <li>Start recording the device screen before test execution.</li>
 *   <li>Stop recording the screen after test execution and save the recording.</li>
 *   <li>Log information and handle errors properly during recording operations.</li>
 * </ul>
 * 
 * @author Debasish
 * @version 1.0
 */
public class ScreenRecorderUtility {

//    private static final Logger logger = LogManager.getLogger(ScreenRecorderUtility.class);
//    private static final Logger errorLogger = LogManager.getLogger(IpathConstant.error); // Error logger

    private static AppiumDriver driver;

    /**
     * Constructor to initialize the ScreenRecorderUtility with the Appium driver.
     *
     * @param driver the AppiumDriver instance used for screen recording operations
     */
    public ScreenRecorderUtility(AppiumDriver driver) {
        ScreenRecorderUtility.driver = driver;
    }

    /**
     * Starts the screen recording if the driver supports it.
     * Logs success or warning if not supported.
     */
    public void startRecording() {
        try {
            if (driver instanceof CanRecordScreen) {
                ((CanRecordScreen) driver).startRecordingScreen();
                BaseTest.getLogger(ScreenRecorderUtility.class).info("Screen recording started successfully.");
            } else {
            	BaseTest.getLogger(ScreenRecorderUtility.class).warn("Driver does not support screen recording.");
            }
        } catch (Exception e) {
            BaseTest.getErrorLogger().error("Error while starting screen recording: ", e);
        }
    }

    /**
     * Stops the screen recording and saves the recorded video to a file.
     * The video file is saved in the configured screen recording directory
     * with the name based on the given test name.
     *
     * @param testName the name of the test (used for the filename)
     */
    public void stopRecording(String testName) {
        try {
            if (driver instanceof CanRecordScreen) {
                String base64Video = ((CanRecordScreen) driver).stopRecordingScreen();
                byte[] videoBytes = Base64.getDecoder().decode(base64Video);

                String folderPath = IpathConstant.screenrecordingpath;
                File folder = new File(folderPath);
                if (!folder.exists()) {
                    folder.mkdirs();
                }

                String filePath = folderPath + testName + ".mp4";
                try (FileOutputStream stream = new FileOutputStream(filePath)) {
                    stream.write(videoBytes);
                }

                BaseTest.getLogger(ScreenRecorderUtility.class).info("Screen recording stopped and saved at: " + filePath);
            } else {
            	BaseTest.getLogger(ScreenRecorderUtility.class).warn("Driver does not support screen recording.");
            }
        } catch (IOException e) {
            BaseTest.getErrorLogger().error("IO Error while saving screen recording: ", e);
        } catch (Exception e) {
            BaseTest.getErrorLogger().error("Error while stopping screen recording: ", e);
        }
    }
}
