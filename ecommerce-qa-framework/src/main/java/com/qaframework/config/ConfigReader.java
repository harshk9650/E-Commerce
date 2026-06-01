package com.qaframework.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigReader — loads config.properties and exposes typed getters.
 * Singleton pattern ensures properties are loaded once per run.
 */
public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static ConfigReader instance;
    private final Properties properties;
    private static final String CONFIG_PATH = "src/test/resources/config.properties";

    private ConfigReader() {
        properties = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_PATH)) {
            properties.load(fis);
            log.info("Configuration loaded from: {}", CONFIG_PATH);
        } catch (IOException e) {
            log.error("Failed to load config.properties: {}", e.getMessage());
            throw new RuntimeException("Cannot load config.properties", e);
        }
    }

    public static ConfigReader getInstance() {
        if (instance == null) {
            synchronized (ConfigReader.class) {
                if (instance == null) {
                    instance = new ConfigReader();
                }
            }
        }
        return instance;
    }

    public String get(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            log.warn("Property '{}' not found in config", key);
            return "";
        }
        return value.trim();
    }

    public String getBrowser()          { return get("browser"); }
    public String getBaseUrl()          { return get("base.url"); }
    public int    getImplicitWait()     { return Integer.parseInt(get("implicit.wait")); }
    public int    getExplicitWait()     { return Integer.parseInt(get("explicit.wait")); }
    public int    getPageLoadTimeout()  { return Integer.parseInt(get("page.load.timeout")); }
    public boolean isHeadless()         { return Boolean.parseBoolean(get("headless")); }

    public String getAppiumServerUrl()  { return get("appium.server.url"); }
    public String getDeviceName()       { return get("device.name"); }
    public String getPlatformName()     { return get("platform.name"); }
    public String getPlatformVersion()  { return get("platform.version"); }
    public String getAppPackage()       { return get("app.package"); }
    public String getAppActivity()      { return get("app.activity"); }
    public String getAppPath()          { return get("app.path"); }

    public String getApiBaseUrl()       { return get("api.base.url"); }
    public int    getApiTimeout()       { return Integer.parseInt(get("api.timeout")); }
    public String getApiAuthToken()     { return get("api.auth.token"); }

    public String getDbUrl()            { return get("db.url"); }
    public String getDbUsername()       { return get("db.username"); }
    public String getDbPassword()       { return get("db.password"); }
    public String getDbDriver()         { return get("db.driver"); }

    public String getScreenshotsDir()   { return get("screenshots.dir"); }
    public String getExtentReportDir()  { return get("extent.report.dir"); }
}
