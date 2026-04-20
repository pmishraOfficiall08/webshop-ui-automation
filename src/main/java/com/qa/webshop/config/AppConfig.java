package com.qa.webshop.config;

/**
 * Strongly-typed model for the YAML configuration file.
 * Jackson deserializes the loaded YAML into this structure.
 *
 * Each nested static class maps to a YAML section.
 */
public class AppConfig {

    private Application application;
    private Credentials credentials;
    private Browser browser;
    private Timeouts timeouts;
    private Product product;
    private Checkout checkout;
    private Reporting reporting;
    private Logging logging;

    // ========== Getters / Setters ==========

    public Application getApplication() { return application; }
    public void setApplication(Application application) { this.application = application; }

    public Credentials getCredentials() { return credentials; }
    public void setCredentials(Credentials credentials) { this.credentials = credentials; }

    public Browser getBrowser() { return browser; }
    public void setBrowser(Browser browser) { this.browser = browser; }

    public Timeouts getTimeouts() { return timeouts; }
    public void setTimeouts(Timeouts timeouts) { this.timeouts = timeouts; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public Checkout getCheckout() { return checkout; }
    public void setCheckout(Checkout checkout) { this.checkout = checkout; }

    public Reporting getReporting() { return reporting; }
    public void setReporting(Reporting reporting) { this.reporting = reporting; }

    public Logging getLogging() { return logging; }
    public void setLogging(Logging logging) { this.logging = logging; }

    // ========== Nested Config Models ==========

    public static class Application {
        private String baseUrl;
        private String loginPath;
        private String searchPath;
        private String cartPath;

        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

        public String getLoginPath() { return loginPath; }
        public void setLoginPath(String loginPath) { this.loginPath = loginPath; }

        public String getSearchPath() { return searchPath; }
        public void setSearchPath(String searchPath) { this.searchPath = searchPath; }

        public String getCartPath() { return cartPath; }
        public void setCartPath(String cartPath) { this.cartPath = cartPath; }
    }

    public static class Credentials {
        private String email;
        private String password;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class Browser {
        private String defaultBrowser;
        private boolean headless;
        private int windowWidth;
        private int windowHeight;
        private int implicitWait;

        // Jackson uses field name "default" — mapped via @JsonProperty if needed
        public String getDefault() { return defaultBrowser; }
        public void setDefault(String defaultBrowser) { this.defaultBrowser = defaultBrowser; }

        public boolean isHeadless() { return headless; }
        public void setHeadless(boolean headless) { this.headless = headless; }

        public int getWindowWidth() { return windowWidth; }
        public void setWindowWidth(int windowWidth) { this.windowWidth = windowWidth; }

        public int getWindowHeight() { return windowHeight; }
        public void setWindowHeight(int windowHeight) { this.windowHeight = windowHeight; }

        public int getImplicitWait() { return implicitWait; }
        public void setImplicitWait(int implicitWait) { this.implicitWait = implicitWait; }
    }

    public static class Timeouts {
        private int explicitWait;
        private int pageLoad;
        private int scriptTimeout;

        public int getExplicitWait() { return explicitWait; }
        public void setExplicitWait(int explicitWait) { this.explicitWait = explicitWait; }

        public int getPageLoad() { return pageLoad; }
        public void setPageLoad(int pageLoad) { this.pageLoad = pageLoad; }

        public int getScriptTimeout() { return scriptTimeout; }
        public void setScriptTimeout(int scriptTimeout) { this.scriptTimeout = scriptTimeout; }
    }

    public static class Product {
        private String searchKeyword;
        private String expectedProductName;

        public String getSearchKeyword() { return searchKeyword; }
        public void setSearchKeyword(String searchKeyword) { this.searchKeyword = searchKeyword; }

        public String getExpectedProductName() { return expectedProductName; }
        public void setExpectedProductName(String expectedProductName) { this.expectedProductName = expectedProductName; }
    }

    public static class Checkout {
        private String firstName;
        private String lastName;
        private String email;
        private String company;
        private String country;
        private String state;
        private String city;
        private String address;
        private String zip;
        private String phone;

        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }

        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getCompany() { return company; }
        public void setCompany(String company) { this.company = company; }

        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }

        public String getState() { return state; }
        public void setState(String state) { this.state = state; }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }

        public String getZip() { return zip; }
        public void setZip(String zip) { this.zip = zip; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }

    public static class Reporting {
        private boolean screenshotOnFailure;
        private String screenshotsPath;
        private String extentReportPath;

        public boolean isScreenshotOnFailure() { return screenshotOnFailure; }
        public void setScreenshotOnFailure(boolean screenshotOnFailure) { this.screenshotOnFailure = screenshotOnFailure; }

        public String getScreenshotsPath() { return screenshotsPath; }
        public void setScreenshotsPath(String screenshotsPath) { this.screenshotsPath = screenshotsPath; }

        public String getExtentReportPath() { return extentReportPath; }
        public void setExtentReportPath(String extentReportPath) { this.extentReportPath = extentReportPath; }
    }

    public static class Logging {
        private String level;

        public String getLevel() { return level; }
        public void setLevel(String level) { this.level = level; }
    }
}
