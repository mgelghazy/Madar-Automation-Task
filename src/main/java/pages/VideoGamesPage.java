package pages;

import core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class VideoGamesPage extends BasePage {

    private final By resultsContainer = By.cssSelector(".a-column.a-span12.apb-browse-left-nav.apb-browse-col-pad-right");

    public VideoGamesPage(WebDriver driver) {
        super(driver);
    }

   public SearchResultsPage ensureLoaded() {
        waits.visible(resultsContainer);
        return new SearchResultsPage(driver);
    }
}