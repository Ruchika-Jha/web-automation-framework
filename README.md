# Web Automation Framework

Production-ready Selenium WebDriver framework with Java, TestNG, and Maven.

## Features

✅ **Page Object Model (POM)** design pattern
✅ **Parallel execution** with TestNG
✅ **Multi-browser support** (Chrome, Firefox, Edge)
✅ **WebDriverManager** for automatic driver management
✅ **ExtentReports** for HTML reporting
✅ **Log4j2** logging
✅ **Thread-safe** WebDriver management
✅ **Configurable** via properties file

## Tech Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| Language | Java | 11 |
| Build Tool | Maven | 3.9.x |
| Test Framework | TestNG | 7.10.2 |
| Browser Automation | Selenium WebDriver | 4.16.1 |
| Driver Management | WebDriverManager | 5.6.3 |
| Reporting | ExtentReports | 5.1.2 |
| Logging | Log4j2 | 2.24.1 |

## Project Structure

```
web-automation-framework/
├── src/
│   ├── main/java/com/web/framework/
│   │   ├── config/          # Configuration reader
│   │   ├── listeners/       # TestNG listeners
│   │   ├── pages/           # Page Object classes
│   │   └── utils/           # Utilities (DriverManager, etc.)
│   ├── main/resources/
│   │   ├── config.properties
│   │   └── log4j2.xml
│   └── test/java/com/web/tests/
│       ├── BaseTest.java
│       ├── LoginTest.java
│       └── ProductTest.java
├── reports/                 # ExtentReports (auto-generated)
├── logs/                    # Test logs
├── screenshots/             # Screenshots on failure
├── testng.xml              # TestNG suite configuration
└── pom.xml                 # Maven dependencies
```

## Quick Start

### Prerequisites

- Java 11+
- Maven 3.6+

### Installation

```bash
# Clone repository
cd web-automation-framework

# Install dependencies
mvn clean install
```

### Run Tests

### Local Execution

```bash
# Run all tests (parallel execution)
mvn clean test -Dexecution.mode=local

# Run specific browser
mvn clean test -Dexecution.mode=local -Dbrowser=chrome
mvn clean test -Dexecution.mode=local -Dbrowser=firefox
mvn clean test -Dexecution.mode=local -Dbrowser=edge

# Run headless
mvn clean test -Dexecution.mode=local -Dheadless=true

# Run specific test class
mvn test -Dexecution.mode=local -Dtest=LoginTest

# Run specific test method
mvn test -Dexecution.mode=local -Dtest=LoginTest#testValidLogin
```

### BrowserStack Execution

```bash
# Set environment variables (recommended)
export BROWSERSTACK_USERNAME=your_username
export BROWSERSTACK_ACCESS_KEY=your_access_key

# Run all tests on BrowserStack
mvn clean test -Dexecution.mode=browserstack

# Run with specific browser
mvn clean test -Dexecution.mode=browserstack -Dbrowser=chrome
mvn clean test -Dexecution.mode=browserstack -Dbrowser=firefox
mvn clean test -Dexecution.mode=browserstack -Dbrowser=edge
mvn clean test -Dexecution.mode=browserstack -Dbrowser=safari

# Run with custom build name
mvn clean test -Dexecution.mode=browserstack -Dbrowserstack.build="Release 2.0"

# Run specific test on BrowserStack
mvn test -Dexecution.mode=browserstack -Dtest=LoginTest
```

## Configuration

Edit `src/main/resources/config.properties`:

```properties
# Execution Mode: local or browserstack
execution.mode=local

# Browser: chrome, firefox, edge
browser=chrome

# Headless mode (local only)
headless=false

# Application URL
app.url=https://www.saucedemo.com

# Wait times (seconds)
implicit.wait=10
explicit.wait=15
page.load.timeout=30

# Parallel threads
thread.count=3

# BrowserStack Configuration
browserstack.username=<your_username>
browserstack.access.key=<your_access_key>
browserstack.project=Web Automation Framework
browserstack.build=Build 1.0
```

**BrowserStack Setup:**

1. **Get Credentials**: Sign up at [BrowserStack](https://www.browserstack.com) and get your username and access key from [Account Settings](https://www.browserstack.com/accounts/settings)

2. **Set Credentials** (choose one method):
   - **Environment Variables** (recommended):
     ```bash
     export BROWSERSTACK_USERNAME=your_username
     export BROWSERSTACK_ACCESS_KEY=your_access_key
     ```
   - **Config File**: Update `config.properties` with your credentials

3. **Run Tests**:
   ```bash
   mvn clean test -Dexecution.mode=browserstack
   ```

4. **View Results**: Check test execution and videos at [BrowserStack Dashboard](https://automate.browserstack.com/dashboard)

## Test Application

Tests run against [SauceDemo](https://www.saucedemo.com)

**Valid Credentials:**
- Username: `standard_user`
- Password: `secret_sauce`

## Reports

After execution, find reports in:
- **ExtentReports**: `reports/Web-Automation-Test-Report_*.html`
- **Logs**: `logs/automation.log`
- **Screenshots**: `screenshots/` (on failure)

Open report:
```bash
open reports/Web-Automation-Test-Report_*.html
```

## Parallel Execution

Configured in `testng.xml`:

```xml
<suite name="Web Automation Test Suite" parallel="methods" thread-count="3">
```

Adjust thread count:
```bash
mvn test -Dthread.count=5
```

## Writing Tests

### Example Test

```java
public class SampleTest extends BaseTest {

    @Test(description = "Verify login functionality")
    public void testLogin() {
        LoginPage loginPage = new LoginPage();
        ProductsPage productsPage = loginPage.login("standard_user", "secret_sauce");

        Assert.assertTrue(productsPage.isProductsPageDisplayed());
    }
}
```

### Page Object Example

```java
public class LoginPage extends BasePage {

    @FindBy(id = "user-name")
    private WebElement usernameField;

    public void enterUsername(String username) {
        sendKeys(usernameField, username);
    }
}
```

## Best Practices

1. **Page Object Model** - All page elements in page classes
2. **Thread-safe** - ThreadLocal WebDriver for parallel execution
3. **Explicit waits** - All interactions wait for elements
4. **Logging** - Comprehensive logging at all levels
5. **Screenshots** - Automatic on test failure
6. **Reporting** - ExtentReports with test details

## CI/CD Integration

### GitHub Actions

```yaml
name: Web Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest

    steps:
      - uses: actions/checkout@v3

      - name: Set up JDK 11
        uses: actions/setup-java@v3
        with:
          java-version: '11'

      - name: Run tests
        run: mvn clean test -Dheadless=true

      - name: Upload reports
        uses: actions/upload-artifact@v3
        with:
          name: test-reports
          path: reports/
```

## Troubleshooting

### WebDriver Issues

```bash
# Clear WebDriverManager cache
rm -rf ~/.cache/selenium
```

### Port Already in Use

```bash
# Kill processes on port 4444
lsof -ti:4444 | xargs kill -9
```

## Extending the Framework

### Add New Browser

Edit `DriverManager.java`:

```java
case "safari":
    WebDriverManager.safaridriver().setup();
    webDriver = new SafariDriver();
    break;
```

### Add New Page

```java
public class CheckoutPage extends BasePage {
    @FindBy(id = "checkout-button")
    private WebElement checkoutButton;

    public void clickCheckout() {
        click(checkoutButton);
    }
}
```

## Contributing

1. Fork the repository
2. Create feature branch
3. Commit changes
4. Push to branch
5. Create Pull Request

## License

MIT License

---

**Happy Testing!** 🚀
