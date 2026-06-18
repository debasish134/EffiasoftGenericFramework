package appiumComponents;

import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import reusableComponents.BaseTest;
import reusableComponents.IpathConstant;
import reusableComponents.PropertyFileUtility;
import seleniumComponents.SeleniumDriverSetup;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.time.Duration;

/**
 * The {@code AppiumServermanager} class is responsible for managing the lifecycle of the Appium server.
 * <p>
 * It provides methods to start and stop the server, as well as retrieve the running instance.
 * This class uses {@link AppiumDriverLocalService} to handle the Appium server internally.
 * </p>
 *
 * <p><strong>Responsibilities:</strong></p>
 * <ul>
 *   <li>Start the Appium server on a specified IP address and port</li>
 *   <li>Stop the Appium server if it is running</li>
 *   <li>Provide access to the running Appium server instance</li>
 * </ul>
 *
 * <p>The class uses two loggers:</p>
 * <ul>
 *   <li>A general logger for standard operations</li>
 *   <li>An error logger for exception handling and failure messages</li>
 * </ul>
 *
 * @author Debasish
 * @version 1.0
 */

public class AppiumServermanager {

//    private static final Logger logger = LogManager.getLogger(AppiumServermanager.class);
//    private static final Logger errorLogger = LogManager.getLogger(IpathConstant.error); // For error logger

    private static AppiumDriverLocalService service;

    /**
     * Starts the Appium server with the specified configuration.
     * <p>
     * This method initializes the {@link AppiumDriverLocalService} with:
     * <ul>
     *     <li>The Appium main JS file path</li>
     *     <li>IP address and port</li>
     *     <li>Server timeout duration</li>
     * </ul>
     * Logs whether the server was successfully started.
     */
    public static void startServer() {
        try {
        	//int port = Integer.parseInt(portNo);
        	BaseTest.getLogger(AppiumServermanager.class).info("Starting Appium server...");

            service = new AppiumServiceBuilder()
                    .withAppiumJS(new File(new PropertyFileUtility().getPropertyFileData("appiumserverpath", IpathConstant.propertyFIlepath)))
                    .withIPAddress("127.0.0.1")
                    .usingPort(4723)
                    //.withArgument(() -> "--use-plugins=images,execute-driver,relaxed-caps,universal-xml")
                    .withTimeout(Duration.ofSeconds(300))
                    .build();
            service.start();

            if (service.isRunning()) {
            	BaseTest.getLogger(AppiumServermanager.class).info("Appium server started successfully on port: " + service.getUrl());
            } else {
                BaseTest.getErrorLogger().error("Appium server failed to start.");
            }
        } catch (Exception e) {
            BaseTest.getErrorLogger().error("Exception occurred while starting Appium server: ", e);
        }
    }

    /**
     * Stops the Appium server if it is currently running.
     * <p>
     * Logs success if stopped properly or a warning if it was not running.
     */
    public static void stopServer() {
        try {
        	BaseTest.getLogger(AppiumServermanager.class).info("Stopping Appium server...");
            if (service != null && service.isRunning()) {
                service.stop();
                BaseTest.getLogger(AppiumServermanager.class).info("Appium server stopped successfully.");
            } else {
            	BaseTest.getLogger(AppiumServermanager.class).info("Appium server was not running.");
            }
        } catch (Exception e) {
            BaseTest.getErrorLogger().error("Exception occurred while stopping Appium server: ", e);
        }
    }

    /**
     * Returns the current instance of the {@link AppiumDriverLocalService}.
     *
     * @return the AppiumDriverLocalService instance if available
     */
    public static AppiumDriverLocalService getService() {
        return service;
    }
}
