package tests;

import core.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;
import pages.*;

import java.util.List;

public class AmazonE2ECheckoutNoOrderTest {

    private WebDriver driver;

    @BeforeMethod
    void setup() {
        driver = DriverFactory.createChrome();
    }

    @AfterMethod
    void teardown() {
        if (driver != null) driver.quit();
    }

    @Test
    void e2e_checkout_cash_verify_totals_no_order_soft_assert() {
        SoftAssert softAssert = new SoftAssert();

        String email = "1000180028";
        String password = "Gh@zy!23";

        // 1) Login
        HomePage home = new HomePage(driver).open("https://www.amazon.eg/-/en");
        home.goToLogin().login(email, password);

        // 2) Navigate to All Video Games listing
        SearchResultsPage results = home.openAllMenu().expandIfNeeded().openAllVideoGames().ensureLoaded();

        // 3) Apply filters + sort
        results.applyFreeShippingAndNew().sortPriceHighToLowSafe();

        // 4) Add products below 15k
        List<String> addedAsins = results.addAllProductsBelow(15000);
        softAssert.assertFalse(addedAsins.isEmpty(), "No products below 15000 EGP were added.");

        // 5) Cart
        CartPage cart = new CartPage(driver).open().ensureLoaded();
        cart.assertAllAsinsPresent(addedAsins);

        long cartSubtotal = cart.getCartSubtotalEgp();
        softAssert.assertTrue(cartSubtotal > 0, "Cart subtotal is 0 - subtotal locators may need adjustment.");

        // 6) Checkout: address + cash
        CheckoutPage checkout = cart.proceedToCheckout();
        checkout.addAddressIfNeeded(
                "Mahmoud ElGhazy",
                "1000180028",
                "Test street",
                "12",
                "6th of October",
                "10th");
        checkout.chooseCashPaymentIfPresent();

        // 7) Verify totals
        long items = checkout.readItemsTotal();
        long shipping = checkout.readShippingTotalOrZero();
        long orderTotal = checkout.readOrderTotal();

        softAssert.assertTrue(items > 0, "Items total is 0 on checkout page (locator needs update).");

        softAssert.assertEquals(orderTotal, items + shipping, "Order total mismatch. items=" + items + ", shipping=" + shipping + ", orderTotal=" + orderTotal);
        softAssert.assertAll();
    }
}