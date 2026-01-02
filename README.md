# Amazon Egypt Automation Task

## Overview
This project is a simple **end-to-end UI automation test** for **amazon.eg** using:

- Java
- Selenium WebDriver
- TestNG
- Maven
- Page Object Model (POM)

The test automates searching for products, applying filters, adding items to the cart, and proceeding to checkout without placing an order.

---

## Project Structure
```
src
 ├─ main/java
 │   ├─ core    (driver, waits, utilities)
 │   └─ pages   (page objects)
 └─ test/java
     └─ tests   (test classes)
```

---

## Prerequisites
- Java JDK 11 or higher
- Maven
- Google Chrome
- ChromeDriver (must match Chrome version)

Download ChromeDriver from:
https://chromedriver.chromium.org/downloads

Make sure ChromeDriver is added to your system PATH.

---

## Setup
1. Extract or clone the project
2. Open it as a **Maven project** in your IDE
3. Run:
```bash
mvn clean install
```

---

## Credentials
Amazon login credentials are **hardcoded in the test class** for demonstration purposes.

If login fails, update the email and password in the test file before running.

---

## Running the Test

### From IDE
- Navigate to `src/test/java/tests`
- Right-click the test class
- Click **Run**

### From Terminal
```bash
mvn test
```

---

## Notes
- Amazon UI may change and affect locators
- CAPTCHA or OTP may appear during login
- Test does not place an actual order
- Explicit waits are used for stability

---

## Author
Mahmoud ElGhazy
