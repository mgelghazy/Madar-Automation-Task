package pages;

import core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductPage extends BasePage {

    private final By addToCartBtn = By.id("add-to-cart-button");

    private final By protectionModal =
            By.xpath("//*[contains(.,'Add to your order') or contains(.,'أضف إلى طلبك')]");

    private final By noThanksBtn = By.xpath(
            "//button[.//span[normalize-space()='No thanks' or contains(normalize-space(),'لا شك')]]"
                    + " | //input[@type='button' and (@aria-labelledby='attachSiNoCoverage-announce' or @id='attachSiNoCoverage')]"
                    + " | //*[@id='attachSiNoCoverage' or @name='attachSiNoCoverage']"
    );

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public ProductPage ensureLoaded() {
        waits.visible(addToCartBtn);
        return this;
    }

    public void addToCart() {
        waits.clickSafe(addToCartBtn);

        dismissProtectionIfPresent();

        waits.anyVisible(
                By.cssSelector("#sw-atc-details-single-container, #sw-atc-details-buy-box"),
                By.cssSelector("form#activeCartViewForm, div#sc-active-cart"),
                By.cssSelector("#attachDisplayAddBaseAlert, #NATC_SMART_WAGON_CONF_MSG_SUCCESS")
        );
    }

    private void dismissProtectionIfPresent() {
        if (waits.present(noThanksBtn) || waits.present(protectionModal)) {
            try {
                waits.clickSafe(noThanksBtn);
            } catch (Exception ignored) {
                waits.clickWithJs(noThanksBtn);
            }

        }
    }

}