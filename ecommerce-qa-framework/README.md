# 🧪 E-Commerce QA Automation Framework

> A production-grade test automation framework built for a QA Analyst Intern portfolio.  
> Covers **Web UI**, **Mobile (Appium)**, **REST API**, **Database validation**, and **CI/CD** — all in Java.

[![CI Pipeline](https://github.com/your-username/ecommerce-qa-framework/actions/workflows/qa-pipeline.yml/badge.svg)](https://github.com/your-username/ecommerce-qa-framework/actions)
![Java](https://img.shields.io/badge/Java-11-blue)
![Selenium](https://img.shields.io/badge/Selenium-4.18-green)
![Appium](https://img.shields.io/badge/Appium-8.6-orange)
![REST Assured](https://img.shields.io/badge/REST--Assured-5.4-purple)
![TestNG](https://img.shields.io/badge/TestNG-7.9-red)

---

## 📁 Project Structure

```
ecommerce-qa-framework/
├── src/
│   ├── main/java/com/qaframework/
│   │   ├── base/               # BaseTest, BaseApiTest, BaseMobileTest
│   │   ├── config/             # ConfigReader (singleton)
│   │   ├── pages/              # Page Object Model (POM) classes
│   │   │   ├── BasePage.java
│   │   │   ├── LoginPage.java
│   │   │   ├── HomePage.java
│   │   │   ├── ProductSearchResultPage.java
│   │   │   ├── CartPage.java
│   │   │   └── CheckoutPage.java
│   │   ├── api/model/          # POJO models (User, etc.)
│   │   └── utils/              # ScreenshotUtil, DatabaseUtil, TestDataUtil, ExtentReportManager
│   └── test/
│       ├── java/com/qaframework/
│       │   ├── web/            # Selenium UI tests
│       │   ├── api/            # REST Assured API tests
│       │   ├── db/             # JDBC SQL validation tests
│       │   └── mobile/         # Appium Android tests
│       └── resources/
│           ├── config.properties
│           ├── testng.xml
│           ├── log4j2.xml
│           └── sql/schema.sql
├── .github/workflows/
│   └── qa-pipeline.yml         # GitHub Actions CI/CD
└── pom.xml
```

---

## 🛠️ Tech Stack

| Layer         | Tool/Library                 | Version  |
|---------------|------------------------------|----------|
| Language      | Java                         | 11       |
| Build         | Maven                        | 3.9+     |
| Web UI        | Selenium WebDriver           | 4.18.1   |
| Driver Mgmt   | WebDriverManager             | 5.7.0    |
| Mobile        | Appium (UiAutomator2)        | 8.6.0    |
| API           | REST Assured                 | 5.4.0    |
| Test Runner   | TestNG                       | 7.9.0    |
| Reporting     | Allure + ExtentReports       | 2.25.0   |
| Coverage      | JaCoCo                       | 0.8.11   |
| Database      | MySQL + JDBC                 | 8.3.0    |
| Logging       | Log4j2                       | 2.23.1   |
| CI/CD         | GitHub Actions               | -        |

---

## ✅ Test Coverage

### Web UI Tests (`src/test/java/.../web`)
| Test Class         | Scenarios                                         |
|--------------------|---------------------------------------------------|
| LoginTest          | Valid login, invalid credentials, logout          |
| ProductSearchTest  | Search results, no results, add to cart           |
| CartCheckoutTest   | View cart, remove item, end-to-end checkout       |

### API Tests (`src/test/java/.../api`)
| Test Class       | Endpoints                                           |
|------------------|-----------------------------------------------------|
| UserApiTest      | GET list, GET by ID, POST, PUT, PATCH, DELETE       |
| AuthApiTest      | POST /register, POST /login, response time SLA      |
| ProductApiTest   | GET list, GET by ID, schema validation, 404         |

### Database Tests (`src/test/java/.../db`)
| Test Class             | Validations                                        |
|------------------------|----------------------------------------------------|
| UserDbValidationTest   | Record exists, data integrity, no duplicates       |
| OrderDbValidationTest  | FK integrity, valid status, positive totals        |

### Mobile Tests (`src/test/java/.../mobile`)
| Test Class       | Scenarios                                           |
|------------------|-----------------------------------------------------|
| MobileLoginTest  | Valid login, invalid login, empty fields            |

---

## 🚀 Getting Started

### Prerequisites
- Java 11+
- Maven 3.9+
- Chrome/Firefox browser
- (Optional) MySQL 8+ for DB tests
- (Optional) Appium 2.x + Android emulator for mobile tests

### 1. Clone the repository
```bash
git clone https://github.com/your-username/ecommerce-qa-framework.git
cd ecommerce-qa-framework
```

### 2. Configure the framework
Edit `src/test/resources/config.properties`:
```properties
base.url=https://demowebshop.tricentis.com
browser=chrome
headless=false
```

### 3. Run all tests
```bash
mvn test
```

### 4. Run specific test groups
```bash
# API tests only
mvn test -Dgroups=api

# Smoke tests
mvn test -Dgroups=smoke

# Regression suite headless
mvn test -Dgroups=regression -Dheadless=true

# Database tests only
mvn test -Dgroups=db
```

### 5. Generate Allure report
```bash
mvn allure:serve
```

---

## 🗄️ Database Setup (for DB tests)

```bash
mysql -u root -p < src/test/resources/sql/schema.sql
```
Update `db.url`, `db.username`, `db.password` in `config.properties`.

---

## 📱 Mobile Testing Setup

1. Start Appium server:
```bash
appium --address 127.0.0.1 --port 4723
```
2. Connect Android device or start emulator:
```bash
adb devices
```
3. Update `config.properties` with device name, app package, and APK path.
4. Uncomment the mobile test in `testng.xml`.
5. Run:
```bash
mvn test -Dgroups=mobile
```

---

## 🔁 CI/CD Pipeline

GitHub Actions runs automatically on every push and pull request:
- **API Tests** — runs on every push
- **Web UI Tests** — runs headless on Chrome
- **Allure Report** — published as artifact
- **JaCoCo Coverage** — published as artifact
- **Nightly regression** — scheduled at 1:00 AM UTC

Pipeline file: `.github/workflows/qa-pipeline.yml`

---

## 📊 Reporting

| Report       | Location                          |
|--------------|-----------------------------------|
| Allure HTML  | `target/site/allure-maven-plugin` |
| ExtentReport | `test-output/extent-reports/`     |
| JaCoCo       | `target/site/jacoco/`             |
| Surefire     | `target/surefire-reports/`        |
| Logs         | `test-output/logs/`               |
| Screenshots  | `test-output/screenshots/`        |

---

## 🧠 Framework Design Patterns

- **Page Object Model (POM)** — clean separation of test logic from UI locators
- **Singleton ConfigReader** — single property file load, thread-safe
- **ThreadLocal WebDriver** — parallel test execution support
- **Base classes** — DRY setup/teardown across all test types
- **Allure + ExtentReports** — dual reporting for maximum visibility
- **Parameterised tests** — TestNG `@DataProvider` ready for data-driven testing

---

## 👤 Author

**[Your Name]**  
QA Automation Engineer  
📧 your.email@gmail.com  
🔗 [LinkedIn](https://linkedin.com/in/your-profile) | [GitHub](https://github.com/your-username)
