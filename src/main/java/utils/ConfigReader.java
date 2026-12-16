package utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads configuration.
 *
 * Order (first found wins):
 *   1. System property, e.g. -Dbrowser=firefox
 *   2. Environment file config/{env}.properties (env from -Denv, default "qa")
 *   3. Common file config/config.properties
 *
 * Secrets (passwords) are never read from files: see getSecret().
 */
public class ConfigReader {

    private static final String CONFIG_DIR = "src/test/resources/config/";
    private static final String COMMON_FILE = CONFIG_DIR + "config.properties";
    public static final String DEFAULT_ENV = "qa";

    private static Properties properties;

    /**
     * Load the common config file, then the environment file on top of it
     */
    public static synchronized void loadProperties() {
        Properties loaded = new Properties();
        loadFile(loaded, COMMON_FILE);
        String envFile = CONFIG_DIR + getEnvironment() + ".properties";
        loadFile(loaded, envFile);
        properties = loaded;
        LoggerUtils.info("Configuration loaded: " + COMMON_FILE + " + " + envFile);
    }

    private static void loadFile(Properties target, String path) {
        try (InputStream in = new FileInputStream(path)) {
            target.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read config file '" + path + "'. "
                    + "Check the file exists and -Denv is one of: qa, stage.", e);
        }
    }

    /**
     * Get the environment name from -Denv (default "qa")
     * @return environment name, for example "qa" or "stage"
     */
    public static String getEnvironment() {
        String env = System.getProperty("env");
        return (env == null || env.trim().isEmpty()) ? DEFAULT_ENV : env.trim().toLowerCase();
    }

    private static Properties properties() {
        if (properties == null) {
            loadProperties();
        }
        return properties;
    }

    /**
     * Get a required property
     * @param key property key
     * @return property value (never null)
     * @throws IllegalStateException if the key is in no config file and not given with -D
     */
    public static String getProperty(String key) {
        String value = findProperty(key);
        if (value == null) {
            throw new IllegalStateException("Missing config key '" + key + "'. Add it to "
                    + COMMON_FILE + " or " + CONFIG_DIR + getEnvironment() + ".properties"
                    + ", or pass -D" + key + "=...");
        }
        return value;
    }

    /**
     * Get an optional property
     * @param key property key
     * @param defaultValue value to use when the key is not set anywhere
     * @return property value or default
     */
    public static String getProperty(String key, String defaultValue) {
        String value = findProperty(key);
        return (value != null) ? value : defaultValue;
    }

    /** System property first (runtime override), then the loaded files; null if not found */
    private static String findProperty(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null) {
            return systemValue;
        }
        String value = properties().getProperty(key);
        return value == null ? null : value.trim();
    }

    /** Environment variable that holds the admin password (never stored in config files) */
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
     * Secrets are never read from config files, so they are not committed to Git.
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
