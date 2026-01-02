package pages;

import core.BasePage;
import core.MoneyUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class CheckoutPage extends BasePage {

    private final By addNewAddressBtn = By.cssSelector("#add-new-address-desktop-sasp-tango-link");
    private final By changeAddressBtn = By.cssSelector("a[aria-label='Change delivery address']");
    private final By fullName = By.id("address-ui-widgets-enterAddressFullName");
    private final By phone = By.id("address-ui-widgets-enterAddressPhoneNumber");
    private final By street = By.id("address-ui-widgets-enterAddressLine1");
    private final By building = By.id("address-ui-widgets-enter-building-name-or-number");
    private final By city = By.id("address-ui-widgets-enterAddressCity");
    private final By district = By.id("address-ui-widgets-enterAddressDistrictOrCounty");
    private final By useThisAddress = By.xpath("//span[@data-checkout-continue-button-click-action='{\"showTransition\":false}']//input[@type='submit']");
    private final By cashOption = By.xpath("//*[contains(.,'Cash') or contains(.,'الدفع عند الاستلام')]/ancestor::*[self::label or self::div][1]//input | " + "//span[contains(.,'Cash') or contains(.,'الدفع عند الاستلام')]/ancestor::label//input");
    private final By itemsTotal = By.cssSelector("span[class='a-list-item a-size-medium a-color-base a-text-bold'] div[class='order-summary-line-definition']");
    private final By shippingTotal = By.cssSelector("body > div:nth-child(5) > div:nth-child(51) > div:nth-child(1) > div:nth-child(2) > div:nth-child(2) > div:nth-child(1) > div:nth-child(3) > div:nth-child(1) > ul:nth-child(3) > li:nth-child(2) > span:nth-child(1) > div:nth-child(1) > div:nth-child(2) > span:nth-child(2)");
    private final By orderTotal = By.cssSelector("span[class='a-list-item a-size-medium a-color-base a-text-bold'] div[class='order-summary-line-definition']");
    private final By freeShipping = By.cssSelector("div[class='a-column a-span8']");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public void addAddressIfNeeded(String n, String p, String s, String b, String c, String d) {

        if (waits.present(addNewAddressBtn)) {
            waits.clickSafe(addNewAddressBtn);
        } else {
            waits.clickable(changeAddressBtn).click();
            waits.clickable(addNewAddressBtn).click();
        }

        waits.visible(fullName);
        typeClear(fullName, n);
        typeClear(phone, p);
        typeClear(street, s);
        typeClear(building, b);

        if (waits.present(building) && b != null) typeClear(building, b);
        if (waits.present(city) && c != null) typeClear(city, c);

        if (waits.present(district) && d != null) typeAndPickFirstSuggestion(district, d);


        waits.clickable(useThisAddress).click();

    }

    public void chooseCashPaymentIfPresent() {
        if (waits.present(cashOption)) {
            waits.clickSafe(cashOption);
        } else {
            System.out.println("This order can not be paid in cash");
        }
    }

    public long readItemsTotal() {
        return MoneyUtils.parseEgpToLong(waits.visible(itemsTotal).getText());
    }

    public long readShippingTotalOrZero() {
        if (waits.visible(freeShipping).getText().equals("Free Delivery")) return 0;
        return MoneyUtils.parseEgpToLong(waits.visible(shippingTotal).getText());
    }

    public long readOrderTotal() {
        return MoneyUtils.parseEgpToLong(waits.visible(orderTotal).getText());
    }

    private void typeClear(By locator, String value) {
        WebElement el = waits.visible(locator);
        el.clear();
        el.sendKeys(value);
    }

    private void typeAndPickFirstSuggestion(By input, String value) {
        WebElement el = waits.visible(input);

        // scroll to avoid interception by sticky containers
        try {
            waits.scrollIntoView(el);
        } catch (Exception ignored) {
        }

        // Focus safely (click can be intercepted)
        safeFocus(el);

        // Remove readonly/tabindex/autoCompleteDisabled when Amazon sets it
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].removeAttribute('readonly');" + "arguments[0].removeAttribute('tabindex');" + "arguments[0].classList.remove('autoCompleteDisabled');", el);
        } catch (Exception ignored) {
        }

        // Clear & type
        try {
            el.sendKeys(Keys.chord(Keys.CONTROL, "a"));
            el.sendKeys(Keys.BACK_SPACE);
        } catch (Exception ignored) {
        }
        el.sendKeys(value);

        // Pick first suggestion (best effort)
        try {
            el.sendKeys(Keys.ARROW_DOWN);
            el.sendKeys(Keys.ENTER);
            el.sendKeys(Keys.TAB);
        } catch (Exception ignored) {
        }
    }

    private void safeFocus(WebElement el) {
        try {
            el.click();
        } catch (Exception e) {
            try {
                ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", el);
            } catch (Exception ignored) {
            }
            try {
                new Actions(driver).moveToElement(el).click().perform();
            } catch (Exception ignored) {
            }
        }
    }
}