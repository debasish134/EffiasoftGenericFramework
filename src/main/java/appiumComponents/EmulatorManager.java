package appiumComponents;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import reusableComponents.BaseTest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * The {@code EmulatorManager} class handles operations related to starting and stopping
 * Android emulators programmatically during test automation.
 *
 * <p>Responsibilities:</p>
 * <ul>
 *   <li>Start an Android emulator using its AVD name</li>
 *   <li>Wait for the emulator to fully boot before use</li>
 *   <li>Stop a running emulator gracefully</li>
 * </ul>
 *
 * <p>It uses {@code adb} (Android Debug Bridge) commands to control emulator behavior.</p>
 *
 * @author Debasish
 * @version 1.0
 */
public class EmulatorManager {

    //private static final Logger logger = LogManager.getLogger(EmulatorManager.class);

    private Process emulatorProcess;

    /**
     * Starts the specified Android emulator using its AVD name.
     *
     * <p>This method launches the emulator via the command line and waits until it is
     * completely booted before proceeding.</p>
     *
     * @param emulatorName The name of the Android Virtual Device (AVD) to start
     * @throws RuntimeException if the emulator fails to start or boot
     */
    public void startEmulator(String emulatorName) {
        try {
        	BaseTest.getLogger(EmulatorManager.class).info("Starting Android Emulator: " + emulatorName);

            ProcessBuilder processBuilder = new ProcessBuilder("cmd.exe", "/c", "start", "emulator -avd " + emulatorName);
            processBuilder.redirectErrorStream(true);
            emulatorProcess = processBuilder.start();

            waitForEmulatorToBoot();

            BaseTest.getLogger(EmulatorManager.class).info("Emulator " + emulatorName + " started successfully.");
        } catch (IOException | InterruptedException e) {
            BaseTest.getErrorLogger().error("Failed to start emulator: " + emulatorName, e);
            throw new RuntimeException("Failed to start emulator", e);
        }
    }

    /**
     * Waits for the Android emulator to fully boot by polling the {@code sys.boot_completed} property.
     *
     * <p>This method uses {@code adb} commands to check if the emulator has completed booting,
     * retrying up to 10 times (~1 minute total).</p>
     *
     * @throws IOException if an I/O error occurs during command execution
     * @throws InterruptedException if the thread is interrupted while sleeping or waiting
     * @throws RuntimeException if the emulator fails to boot within the expected time
     */
    private void waitForEmulatorToBoot() throws IOException, InterruptedException {
    	BaseTest.getLogger(EmulatorManager.class).info("Waiting for emulator to boot...");
        Process process = Runtime.getRuntime().exec("adb wait-for-device");
        process.waitFor();

        boolean bootCompleted = false;
        int retries = 0;

        while (!bootCompleted && retries < 10) {
            Process bootCheckProcess = Runtime.getRuntime().exec("adb shell getprop sys.boot_completed");
            BufferedReader reader = new BufferedReader(new InputStreamReader(bootCheckProcess.getInputStream()));
            String output = reader.readLine();
            if ("1".equals(output)) {
                bootCompleted = true;
                BaseTest.getLogger(EmulatorManager.class).info("Emulator boot completed.");
            } else {
                Thread.sleep(6000); // Wait 6 seconds before next check
                retries++;
            }
        }

        if (!bootCompleted) {
            throw new RuntimeException("Emulator failed to boot within expected time.");
        }
    }

    /**
     * Stops the currently running Android emulator using the default emulator ID {@code emulator-5554}.
     *
     * <p>This method uses {@code adb emu kill} command to shut down the emulator process.</p>
     */
    public static void stopEmulator() {
        try {
        	BaseTest.getLogger(EmulatorManager.class).info("Stopping Emulator...");
            Runtime.getRuntime().exec("adb -s emulator-5554 emu kill");
            BaseTest.getLogger(EmulatorManager.class).info("Emulator stopped successfully.");
        } catch (IOException e) {
            BaseTest.getErrorLogger().error("Failed to stop emulator.", e);
        }
    }
}
