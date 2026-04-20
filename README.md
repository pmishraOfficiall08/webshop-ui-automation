# 🛒 Webshop E2E Automation Framework

> Production-grade Selenium WebDriver + Java + TestNG framework  
> for end-to-end testing of [https://demowebshop.tricentis.com](https://demowebshop.tricentis.com)

---

## 📐 Framework Architecture

```
webshop-automation/
│
├── src/
│   ├── main/
│   │   ├── java/com/qa/webshop/
│   │   │   ├── config/
│   │   │   │   ├── AppConfig.java           # Strongly-typed YAML config model
│   │   │   │   └── ConfigLoader.java        # Thread-safe singleton YAML loader
│   │   │   │
│   │   │   ├── core/
│   │   │   │   ├── DriverFactory.java       # ThreadLocal WebDriver factory
│   │   │   │   └── WaitManager.java         # Centralised explicit wait library
│   │   │   │
│   │   │   ├── pages/
│   │   │   │   ├── BasePage.java            # Parent POM: common WebDriver interactions
│   │   │   │   ├── HomePage.java            # Homepage + header navigation
│   │   │   │   ├── LoginPage.java           # Login form actions + validation
│   │   │   │   ├── SearchResultsPage.java   # Search results listing
│   │   │   │   ├── ProductPage.java         # Product Detail Page + add-to-cart
│   │   │   │   ├── CartPage.java            # Shopping cart verification + proceed
│   │   │   │   ├── CheckoutPage.java        # Full OPC checkout flow
│   │   │   │   └── OrderConfirmationPage.java # Success page validation
│   │   │   │
│   │   │   ├── models/
│   │   │   │   └── CheckoutDetails.java     # Immutable data model (Builder pattern)
│   │   │   │
│   │   │   ├── utils/
│   │   │   │   ├── ExtentReportManager.java # ThreadLocal ExtentReports singleton
│   │   │   │   ├── ScreenshotUtil.java      # Screenshot capture (file + base64)
│   │   │   │   └── TestDataUtil.java        # JavaFaker dynamic test data
│   │   │   │
│   │   │   └── listeners/
│   │   │       ├── ExtentReportListener.java # TestNG ITestListener — report lifecycle
│   │   │       ├── RetryAnalyzer.java        # IRetryAnalyzer — flaky test retry
│   │   │       └── RetryListener.java        # IAnnotationTransformer — auto-apply retry
│   │   │
│   │   └── resources/
│   │       ├── config-test.yml              # Test environment config
│   │       ├── config-dev.yml               # Dev environment config
│   │       └── log4j2.xml                   # Log4j2 logging configuration
│   │
│   └── test/
│       ├── java/com/qa/webshop/tests/
│       │   ├── BaseTest.java                # Abstract base: driver + report lifecycle
│       │   ├── LoginTest.java               # Login positive + negative tests
│       │   ├── CartTest.java                # Cart verification tests
│       │   └── E2EPurchaseFlowTest.java     # Full E2E + data-driven checkout tests
│       │
│       └── resources/
│           ├── testng-suites/
│           │   ├── regression-suite.xml     # Full regression — all tests, parallel
│           │   └── smoke-suite.xml          # Smoke — critical path only
│           └── testdata/                    # Placeholder for CSV/Excel data files
│
├── .github/
│   └── workflows/
│       └── e2e-tests.yml                    # GitHub Actions CI/CD pipeline
│
├── ai-docs/
│   └── AI_USAGE.md                          # Gen AI tools used + example prompts
│
├── docker-compose.yml                       # Selenium Grid 4 (Hub + Chrome + Firefox)
├── pom.xml                                  # Maven project descriptor
└── README.md                                # This file
```

---

## 🧠 Design Decisions

| Decision | Rationale |
|----------|-----------|
| **ThreadLocal DriverFactory** | Enables safe parallel test execution without cross-thread driver contamination |
| **Explicit waits only** | Eliminates the `implicit + explicit wait` conflict. All waits are in `WaitManager` |
| **YAML config per environment** | `config-test.yml`, `config-dev.yml` — no hardcoded values anywhere in test code |
| **Builder pattern for models** | `CheckoutDetails.builder()` is readable, immutable, and safe for DataProviders |
| **PageFactory + FindBy** | Standard Selenium pattern. `BasePage` calls `initElements()` once |
| **RetryListener (not per-@Test)** | Centralised retry policy — no annotation scattered across test methods |
| **ThreadLocal ExtentTest** | Each parallel thread writes to its own report node — no race conditions |
| **JS fallback click** | Handles `ElementClickInterceptedException` from sticky headers / overlays |
| **FluentWait for AJAX steps** | Checkout step transitions are AJAX-driven — standard waits are not enough |

---

## ⚙️ Prerequisites

| Tool | Version |
|------|---------|
| Java (JDK) | 11+ |
| Maven | 3.8+ |
| Chrome / Firefox | Latest stable |
| Docker (optional) | 20+ (for Grid) |

---

## 🚀 How to Run

### 1. Clone and build
```bash
git clone <repo-url>
cd webshop-automation
mvn clean compile
```

### 2. Run smoke suite (default Chrome, test env)
```bash
mvn test
```

### 3. Run full regression suite
```bash
mvn test -Dtestng.suite=src/test/resources/testng-suites/regression-suite.xml
```

### 4. Override browser
```bash
mvn test -Dbrowser=firefox
mvn test -Dbrowser=edge
```

### 5. Run headless (CI mode)
```bash
mvn test -Dheadless=true
```

### 6. Run against dev environment
```bash
mvn test -Denv=dev
```

### 7. Run a specific test class
```bash
mvn test -Dtest=LoginTest
mvn test -Dtest=E2EPurchaseFlowTest#testCompletePurchaseFlow
```

### 8. Run with Selenium Grid (Docker)
```bash
# Start the grid
docker-compose up -d

# Run tests remotely
SELENIUM_GRID_URL=http://localhost:4444 mvn test -Dheadless=true

# Stop grid
docker-compose down
```

---

## 📊 Reports & Logs

| Artifact | Location |
|----------|----------|
| **ExtentReport (HTML)** | `target/reports/ExtentReport.html` |
| **TestNG Surefire XML** | `target/surefire-reports/` |
| **Application log** | `logs/automation.log` |
| **Test execution log** | `logs/test-execution.log` |
| **Failure screenshots** | `target/reports/screenshots/` |

Open the HTML report in any browser after test execution:
```bash
open target/reports/ExtentReport.html   # macOS
xdg-open target/reports/ExtentReport.html   # Linux
```

---

## 🔁 CI/CD

The GitHub Actions workflow at `.github/workflows/e2e-tests.yml` provides:

- **PR gate**: smoke suite on every pull request to `main`
- **Post-merge**: smoke suite on push to `main` / `develop`
- **Nightly**: full regression + cross-browser matrix (Chrome + Firefox) at 2am UTC
- **Manual dispatch**: choose browser, suite, and environment from GitHub UI

Artifacts (report, screenshots, logs) are retained for 14 days.

---

## 🐳 Docker / Selenium Grid

```bash
# Scale Chrome nodes for higher parallelism
docker-compose up -d --scale chrome-node=3

# View browser sessions via noVNC (debug)
open http://localhost:7900   # Chrome node 1
open http://localhost:7901   # Firefox node
```

---

## 📈 Scalability Suggestions

1. **Page Object coverage** — Add `AccountPage`, `WishlistPage`, `OrderHistoryPage`
2. **API-seeded state** — Use REST calls to pre-create orders/users instead of UI setup
3. **BDD layer** — Add Cucumber on top of the existing POM layer for business-readable specs
4. **Visual regression** — Integrate Percy or Applitools for screenshot comparison
5. **Performance tagging** — Add WebDriver timing metrics per step to ExtentReport
6. **Allure Reports** — Alternative to ExtentReports with richer history and trends
7. **Cloud grid** — Swap Docker grid for BrowserStack/Sauce Labs by changing `SELENIUM_GRID_URL`
8. **Test data management** — Replace Faker with a dedicated test data service / database seeding
