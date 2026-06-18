package reusableComponents;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import com.fasterxml.jackson.databind.ObjectMapper;
/**
 * Utility class to handle reading from and writing to property files.
 * <p>
 * This class provides methods to add key-value pairs into a properties file
 * and to read values by key from a properties file.
 * It handles exceptions internally and logs errors using Log4j.
 * </p>
 * 
 * @author Debasish
 * @version 1.0
 * @since 2025
 */
public class PropertyFileUtility {
  //  private static final Logger logger = LogManager.getLogger(PropertyFileUtility.class);
  //  private static final Logger errorLogger = LogManager.getLogger(IpathConstant.error); // For ERROR logs
    static String className = PropertyFileUtility.class.getName();
    private static final ObjectMapper objectMapper = new ObjectMapper();
    Properties p = new Properties();

    /**
     * Adds a key-value pair into the specified property file.
     * If the file does not exist, it attempts to create it.
     * Any exceptions during the process are caught and logged.
     * 
     * @param key               the property key to add or update
     * @param value             the value to associate with the key
     * @param propertyfilepath  the path to the property file where data is stored
     */
    public void addDataIntoPropertyFile(String key, String value, String propertyfilepath) {
        p.setProperty(key, value);
        FileOutputStream fis = null;
        try {
            fis = new FileOutputStream(propertyfilepath);
        } catch (FileNotFoundException e) {
        	BaseTest.getErrorLogger().error(className + "-->FileNotFound Exception occurring while accessing property file path");
        }
        try {
            p.store(fis, "common data");
        } catch (IOException e) {
        	BaseTest.getErrorLogger().error(className + "-->IOException occurring while writing to property file:");
        }
    }

    /**
     * Reads the value associated with the given key from the specified property file.
     * Returns null if the key is not found or if any errors occur while reading the file.
     * 
     * @param key               the property key whose value needs to be retrieved
     * @param propertyfilepath  the path to the property file to read from
     * @return                  the value corresponding to the key, or null if not found
     */
    public String getPropertyFileData(String key, String propertyfilepath) {
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(propertyfilepath);
        } catch (FileNotFoundException e) {
        	BaseTest.getErrorLogger().error(className + "-->FileNotFound Exception occurring while reading property file path:");
        }
        try {
            p.load(fis);
        } catch (IOException e) {
        	BaseTest.getErrorLogger().error(className + "--->IO Exception occurring while loading property file:");
        }
        String value = p.getProperty(key);
        return value;
    }
    
    
    
    /**
     * Ensures that the specified folder exists. If the folder does not exist, 
     * it attempts to create the directory structure. Logs the result of the 
     * folder creation attempt using {@code logger} and {@code errorLogger}.
     *
     * @param folderPath the full path of the folder to be checked or created
     */
    public static void ensureFolderExists(String folderPath) {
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
    
    public static void writeDataToJson(String folderPath, String fileName, String key, String value) {
        try {

            ensureFolderExists(folderPath);

            String filePath = folderPath + File.separator + fileName;
            File file = new File(filePath);

            Map<String, String> data = new HashMap<>();

            // If file exists and has content → read old data
            if (file.exists() && file.length() > 0) {
                data = objectMapper.readValue(
                        file,
                        objectMapper.getTypeFactory().constructMapType(Map.class, String.class, String.class)
                );
            }

            // Add new key-value to JSON
            data.put(key, value);

            // Write back to file
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, data);

            BaseTest.getLogger(ListnerImplementation.class)
                    .info("JSON updated: " + key + " = " + value);

        } catch (Exception e) {
            BaseTest.getErrorLogger().error("Error writing JSON: " + e.getMessage());
            e.printStackTrace();
        }
    }

 
    /**
     * Read data by key from JSON file
     * @param filePath Path of the JSON file
     * @param key The field name to read
     * @return The field value
     */
    public static String readDataFromJson(String filePath, String key) {
        File file = new File(filePath);

        try {

            // STEP 1: Check if file exists
            if (!file.exists()) {
                BaseTest.getErrorLogger().error("JSON file not found at: " + filePath);
                return null;
            }

            // STEP 2: Check if file is empty
            if (file.length() == 0) {
                BaseTest.getErrorLogger().error("JSON file is empty: " + filePath);
                return null;
            }

            // STEP 3: Read JSON into Map
            Map<String, String> data = objectMapper.readValue(file, Map.class);

            // STEP 4: Return value
            String value = data.get(key);
            if (value == null) {
                BaseTest.getErrorLogger().error("Key '" + key + "' not found in JSON file: " + filePath);
            }

            return value;

        } catch (Exception e) {
            BaseTest.getErrorLogger().error("Error while reading JSON: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

}
