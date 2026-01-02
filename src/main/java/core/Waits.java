package core;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Objects;

public class Waits {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public Waits(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, timeout);
    }

    public WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement clickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public boolean present(By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    public void scrollIntoView(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
    }

    public void waitUntilStale(WebElement element) {
        wait.until(ExpectedConditions.stalenessOf(element));
    }

    public void waitForUrlChangeFrom(String oldUrl) {
        wait.until(d -> !Objects.requireNonNull(d.getCurrentUrl()).equals(oldUrl));
    }

    public void clickWithJs(By locator) {
        WebElement el = visible(locator);
        scrollIntoView(el);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    public void anyVisible(By... locators) {
        wait.until(d -> {
            for (By by : locators) {
                try {
                    if (!d.findElements(by).isEmpty() && d.findElement(by).isDisplayed()) return true;
                } catch (Exception ignored) {
                }
            }
            return false;
        });
    }

    public void clickSafe(By locator) {
        WebElement el = visible(locator);
        scrollIntoView(el);

        try {
            clickable(locator).click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }
}