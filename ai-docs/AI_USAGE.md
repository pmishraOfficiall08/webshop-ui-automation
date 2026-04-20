# AI-Docs — Gen AI Usage Documentation

This document fulfills the submission requirement to disclose AI tools used
and include example prompts that drove the code generation and architecture decisions.

---

## Tools Used

| Tool      | Role                                              |
|-----------|---------------------------------------------------|
| **Claude (Anthropic — claude-sonnet-4-6)** | Primary code generator — framework architecture, page objects, test classes, config, CI/CD pipeline |
| **Claude.ai chat interface** | Iterative refinement, debugging edge cases, documentation |

---

## Example Prompts Used

### 1. Initial Architecture Prompt
```
You are a Senior QA Automation Engineer with 8+ years of experience.
Design a production-grade E2E Selenium + Java + TestNG framework for
https://demowebshop.tricentis.com

Requirements:
- Page Object Model (POM) with PageFactory
- Thread-safe DriverFactory using ThreadLocal for parallel execution
- Explicit waits only (WaitManager class)
- Environment-driven YAML config (dev/test/prod)
- ExtentReports with screenshot-on-failure
- Log4j2 logging
- Maven project structure
- GitHub Actions CI/CD
- Docker Selenium Grid support
- RetryAnalyzer for flaky tests

Output: full folder structure and every file with production-level code.
```

### 2. DriverFactory Refinement
```
The DriverFactory needs to support:
1. Local execution (Chrome/Firefox/Edge via WebDriverManager)
2. Remote execution (Selenium Grid via SELENIUM_GRID_URL env var)
3. Headless mode toggle from config/JVM property
4. Thread safety for parallel TestNG execution

Generate the complete DriverFactory class with ChromeOptions tuned for CI
(no-sandbox, disable-dev-shm, headless=new mode).
```

### 3. CheckoutPage Prompt
```
The Tricentis demo webshop uses one-page checkout (OPC) with AJAX step loading.
Generate a CheckoutPage POM class that:
- Fills billing address form (handles both saved-address dropdown and new address form)
- Waits for country → state AJAX update with FluentWait
- Selects first available shipping method
- Selects first available payment method (Cash on Delivery)
- Confirms order and returns OrderConfirmationPage
Include meaningful logging and robust locators.
```

### 4. E2E Test Class Prompt
```
Generate an E2EPurchaseFlowTest TestNG class that covers:
1. Full happy path (login → search → PDP → add to cart → verify cart → checkout → confirm → logout)
2. All 4 required assertions: login success, product added, cart match, order confirmation
3. Data-driven checkout with DataProvider
4. Focused subset tests (search, cart) for independent debugging
Use the page objects already defined. Group tests as smoke/regression/e2e.
```

### 5. CI/CD Pipeline Prompt
```
Generate a GitHub Actions workflow for this Selenium Java/TestNG framework:
- Triggers: push to main/develop, PRs, daily cron, manual dispatch with browser/suite inputs
- Jobs: compile validation, E2E test run, nightly cross-browser matrix
- Artifacts: ExtentReport HTML, screenshots on failure, logs
- Virtual display with Xvfb for Linux runners
- Browser setup via browser-actions marketplace actions
```

### 6. Debugging / Iteration Prompts
```
The CheckoutPage continueFromBilling() sometimes fails because the shipping
section doesn't load fast enough. Add a FluentWait that polls for the
SHIPPING_CONTINUE_BTN to be clickable with a 15-second timeout.
```

```
The cart notification after addToCart() shows "The product has been added..."
but my assertion checks for "added". Make the assertion case-insensitive
and log the actual notification text for debugging.
```

---

## How AI Accelerated Development

- **Architecture**: Instead of hand-designing the folder structure and class hierarchy,
  Claude generated a complete, consistent architecture in one pass.
- **Boilerplate elimination**: DriverFactory, WaitManager, ExtentReportManager, and
  BaseTest — traditionally 4–6 hours of work — were generated in minutes.
- **Edge case handling**: Prompts specifically asked for CI-specific ChromeOptions,
  AJAX-aware waits, and Thread-safety patterns, which Claude included correctly.
- **Documentation**: All Javadoc comments, the README, and this file were generated
  with targeted prompts rather than written manually.

**Estimated time saved**: ~6–8 hours vs. building from scratch without AI assistance.
