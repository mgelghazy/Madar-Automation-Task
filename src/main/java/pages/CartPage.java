package pages;

import core.BasePage;
import core.MoneyUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class CartPage extends BasePage {

    private final By proceedToCheckoutBtn = By.name("proceedToRetailCheckout");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage open() {
        driver.get("https://www.amazon.eg/gp/cart/view.html");
        return this;
    }

    public CartPage ensureLoaded() {

        // Any of these indicates we are in a cart / basket context
        By anyCartMarker = By.cssSelector(
                "form#activeCartViewForm, " +                 // classic cart
                        "div#sc-active-cart, " +                      // active cart container
                        "div[data-name='Active Items'], " +           // new cart layout
                        "div.sc-cart-layout, " +                      // another layout
                        "h1.sc-cart-header, " +                       // cart header
                        "span#sc-subtotal-label-activecart, " +        // subtotal label
                        "div#sw-atc-details-single-container, " +      // “Added to cart” page
                        "div#sw-atc-details-buy-box"                   // “Added to cart” buy box
        );

        waits.visible(anyCartMarker);
        return this;
    }

    public void assertAllAsinsPresent(List<String> asins) {
        ensureLoaded();

        for (String asin : asins) {
            boolean found = !driver.findElements(
                    By.xpath("//a[contains(@href,'/dp/" + asin + "') or contains(@href,'/gp/product/" + asin + "')]")
            ).isEmpty();

            if (!found) {
                throw new AssertionError(
                        "Product with ASIN " + asin + " was NOT found in cart. URL=" + driver.getCurrentUrl()
                );
            }
        }
    }


    public CheckoutPage proceedToCheckout() {
        waits.clickSafe(proceedToCheckoutBtn);
        return new CheckoutPage(driver);
    }

    private final By subtotalOffscreen = By.cssSelector(
            "span[id='sc-subtotal-amount-activecart'] span[class='a-size-medium a-color-base sc-price sc-white-space-nowrap']"
    );

    // Fallback: sometimes subtotal is plain text near “Subtotal”
    private final By subtotalTextFallback = By.cssSelector(
            "span[id='sc-subtotal-amount-buybox'] span[class='a-size-medium a-color-base sc-price sc-white-space-nowrap']"
    );

    public long getCartSubtotalEgp() {
        ensureLoaded();

        String raw = null;

        if (waits.present(subtotalOffscreen)) {
            raw = driver.findElement(subtotalOffscreen).getText();
        }

        if ((raw == null || raw.isBlank()) && waits.present(subtotalTextFallback)) {
            raw = driver.findElement(subtotalTextFallback).getText();
        }

        if (raw == null) raw = "";
        long value = MoneyUtils.parseEgpToLong(raw);

        System.out.println("CART SUBTOTAL raw='" + raw + "' parsed=" + value);
        return value;
    }
}