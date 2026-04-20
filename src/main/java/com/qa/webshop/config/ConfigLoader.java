package com.qa.webshop.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;

/**
 * Thread-safe singleton config loader.
 *
 * Loads the YAML config for the active environment at startup.
 * Environment is driven by the JVM system property: -Denv=test|dev|prod
 *
 * Usage:
 *   AppConfig config = ConfigLoader.getInstance().getConfig();
 *   String baseUrl  = config.getApplication().getBaseUrl();
 */
public class ConfigLoader {

    private static final Logger log = LogManager.getLogger(ConfigLoader.class);

    // Thread-safe lazy initialization via holder pattern
    private static class Holder {
        static final ConfigLoader INSTANCE = new ConfigLoader();
    }

    private final AppConfig config;

    private ConfigLoader() {
        String env = resolveEnvironment();
        String configFile = String.format("config-%s.yml", env);
        log.info("Loading configuration for environment: [{}] from file: [{}]", env, configFile);
        this.config = loadYaml(configFile);
    }

    public static ConfigLoader getInstance() {
        return Holder.INSTANCE;
    }

    public AppConfig getConfig() {
        return config;
    }

    /**
     * Resolves the active environment.
     * Priority: JVM system property (-Denv) > ENV variable > default "test"
     */
    private String resolveEnvironment() {
        String sysProp = System.getProperty("env");
        if (sysProp != null && !sysProp.isBlank()) {
            return sysProp.trim().toLowerCase();
        }
        String envVar = System.getenv("QA_ENV");
        if (envVar != null && !envVar.isBlank()) {
            return envVar.trim().toLowerCase();
        }
        log.warn("No environment specified. Defaulting to 'test'.");
        return "test";
    }

    private AppConfig loadYaml(String fileName) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) {
                throw new RuntimeException("Configuration file not found on classpath: " + fileName);
            }
            ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            mapper.findAndRegisterModules();
            AppConfig loaded = mapper.readValue(is, AppConfig.class);
            // Override specific values with JVM properties if explicitly passed (CI override support)
            applySystemPropertyOverrides(loaded);
            log.info("Configuration loaded successfully.");
            return loaded;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load configuration file: " + fileName, e);
        }
    }

    /**
     * Allows individual config properties to be overridden via JVM -D flags.
     * Useful for CI pipeline where browser or headless mode might differ.
     */
    private void applySystemPropertyOverrides(AppConfig config) {
        String browser = System.getProperty("browser");
        if (browser != null && !browser.isBlank()) {
            log.info("Overriding browser from system property: {}", browser);
            config.getBrowser().setDefault(browser);
        }

        String headless = System.getProperty("headless");
        if (headless != null && !headless.isBlank()) {
            log.info("Overriding headless mode from system property: {}", headless);
            config.getBrowser().setHeadless(Boolean.parseBoolean(headless));
        }
    }
}
