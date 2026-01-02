package pages;

import core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private final By expandList = By.cssSelector("button[aria-label='Expand Account and Lists']");
    private final By signInBtn = By.cssSelector(".nav-action-inner");
    private final By hamburgerAll = By.id("nav-hamburger-menu");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open(String baseUrl) {
        driver.get(baseUrl);
        return this;
    }

    public LoginPage goToLogin() {
        waits.clickable(expandList).click();
        waits.clickable(signInBtn).click();
        return new LoginPage(driver);
    }

    public HamburgerAllMenu openAllMenu() {
        waits.clickable(hamburgerAll).click();
        return new HamburgerAllMenu(driver);
    }
}