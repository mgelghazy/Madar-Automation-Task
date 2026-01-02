package pages;

import core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private final By emailInput = By.id("ap_email_login");
    private final By continueBtn = By.cssSelector("input[type='submit']");
    private final By passwordInput = By.id("ap_password");
    private final By signInSubmit = By.id("signInSubmit");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void login(String email, String password) {
        waits.visible(emailInput).sendKeys(email);
        waits.clickable(continueBtn).click();
        waits.visible(passwordInput).sendKeys(password);
        waits.clickable(signInSubmit).click();
        new HomePage(driver);
    }
}