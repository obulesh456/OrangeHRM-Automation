package utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Utility class to read configuration properties
 */
public class ConfigReader {
    
    private static Properties properties;
    private static final String CONFIG_FILE_PATH = "src/test/resources/config/config.properties";
    
    /**
     * Load properties from config file
     */
    public static void loadProperties() {
        properties = new Properties();
        try {
            FileInputStream fis = new FileInputStream(CONFIG_FILE_PATH);
            properties.load(fis);
            fis.close();
            LoggerUtils.info("Configuration properties loaded successfully");
        } catch (IOException e) {
            LoggerUtils.error("Failed to load configuration properties: " + e.getMessage());
            throw new RuntimeException("Failed to load configuration file: " + CONFIG_FILE_PATH);
        }
    }
    
    /**
     * Get property value by key
     * @param key property key
     * @return property value
     */
    public static String getProperty(String key) {
        if (properties == null) {
            loadProperties();
        }
        
        // Check for system property first (allows runtime overrides)
        String systemValue = System.getProperty(key);
        if (systemValue != null) {
            return systemValue;
        }
        
        String value = properties.getProperty(key);
        if (value == null) {
            LoggerUtils.warn("Property not found: " + key);
        }
        return value;
    }
    
    /**
     * Get property with default value
     * @param key property key
     * @param defaultValue default value if key not found
     * @return property value or default
     */
    public static String getProperty(String key, String defaultValue) {
        String value = getProperty(key);
        return (value != null) ? value : defaultValue;
    }

    /** Environment variable that holds the admin password (never stored in config.properties) */
    public static final String ADMIN_PASSWORD_ENV = "ORANGEHRM_ADMIN_PASSWORD";

    /**
     * Get the admin password from the ORANGEHRM_ADMIN_PASSWORD environment variable
     * @return admin password
     */
    public static String getAdminPassword() {
        return getSecret(ADMIN_PASSWORD_ENV);
    }

    /**
     * Read a secret (password, token) from an environment variable.
     * Secrets are never read from config.properties, so they are not committed to Git.
     * @param envVarName name of the environment variable
     * @return secret value
     * @throws IllegalStateException if the variable is not set
     */
    public static String getSecret(String envVarName) {
        String value = System.getenv(envVarName);
        if (value == null || value.isEmpty()) {
            throw new IllegalStateException("Environment variable '" + envVarName + "' is not set. "
                    + "Set it before running tests (see README: 'Credentials').");
        }
        return value;
    }

    /**
     * Replace a ${ENV_VAR_NAME} placeholder with the secret from that environment variable.
     * Any other value is returned unchanged. Used for Excel test data, so the real
     * password is never stored in the Excel file or shown as a test parameter in reports.
     * @param value cell value, for example "${ORANGEHRM_ADMIN_PASSWORD}" or "wrongPass"
     * @return resolved value
     */
    public static String resolveSecret(String value) {
        if (value != null && value.startsWith("${") && value.endsWith("}")) {
            return getSecret(value.substring(2, value.length() - 1));
        }
        return value;
    }
}
