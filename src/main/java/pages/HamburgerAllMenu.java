package pages;

import core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HamburgerAllMenu extends BasePage {

    private final By seeAll =
            By.id("nav-hamburger-menu");

    private final By seeAllCategories =
            By.cssSelector("a[aria-label='See All Categories']");

    private final By videoGames =
            By.cssSelector("body > div:nth-child(3) > div:nth-child(2) > div:nth-child(4) > div:nth-child(1) > section:nth-child(5) > ul:nth-child(2) > ul:nth-child(5) > li:nth-child(11) > a:nth-child(1) > div:nth-child(1)");

    private final By allVideoGames =
            By.cssSelector("div[class='hmenu hmenu-visible hmenu-translateX'] li:nth-child(1) a:nth-child(1)");

    public HamburgerAllMenu(WebDriver driver) {
        super(driver);
    }

    public HamburgerAllMenu expandIfNeeded() {
        if (waits.present(seeAll)) {
            waits.clickSafe(seeAll);
        }
        return this;
    }

    public VideoGamesPage openAllVideoGames() {
        waits.clickSafe(seeAllCategories);
        waits.clickSafe(videoGames);
        waits.visible(allVideoGames);
        waits.clickSafe(allVideoGames);
        return new VideoGamesPage(driver);
    }

}