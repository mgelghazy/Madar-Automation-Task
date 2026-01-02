package pages;

import java.util.*;

import core.BasePage;
import core.MoneyUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;

public class SearchResultsPage extends BasePage {

    private final By priceOffscreen =
            By.cssSelector("span.a-price span.a-offscreen, span[data-a-color='price'] span.a-offscreen");
    private final By priceWhole =
            By.cssSelector("span.a-price-whole");
    private final By resultsContainer = By.cssSelector("div.s-main-slot.s-result-list");
    private final By productCards = By.cssSelector("div.s-main-slot div[data-component-type='s-search-result'][data-asin]");
    private final By titleAnchor = By.cssSelector("h2 a.a-link-normal.s-underline-text");
    private final By paginationBar = By.cssSelector("div.s-pagination-container");
    private final By nextPage = By.cssSelector("a.s-pagination-next");
    private final By nextDisabled = By.cssSelector("span.s-pagination-next, a.s-pagination-next.s-pagination-disabled");
    private final By freeShippingCheckbox =
            By.cssSelector("label[for='apb-browse-refinements-checkbox_0'] i[class='a-icon a-icon-checkbox']");
    private final By conditionNewCheckbox =
            By.cssSelector("a[aria-label='Apply the filter New to narrow results'] i[class='a-icon a-icon-checkbox']");
    private final By sortDropdown =
            By.id("s-result-sort-select");

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public void ensureLoaded() {
        waits.visible(resultsContainer);
        waits.visible(productCards);
        waits.visible(paginationBar);
    }

    public SearchResultsPage applyFreeShippingAndNew() {
        waits.visible(freeShippingCheckbox).click();
        waits.visible(conditionNewCheckbox).click();
        stabilize();
        return this;
    }

    public void sortPriceHighToLowSafe() {
        if (!waits.present(sortDropdown)) return;

        WebElement dd = waits.visible(sortDropdown);
        Select select = new Select(dd);

        boolean selected = false;
        for (WebElement opt : select.getOptions()) {
            String t = opt.getText().toLowerCase();
            if (t.contains("high to low") || t.contains("من الأعلى إلى الأقل") || t.contains("الأعلى إلى الأقل")) {
                select.selectByVisibleText(opt.getText());
                selected = true;
                break;
            }
        }

        if (!selected) {
            try {
                select.selectByVisibleText("Price: High to Low");
            } catch (Exception ignored) {}
        }

        stabilize();
    }

    public List<String> addAllProductsBelow(long egpThreshold) {
        List<String> addedAsins = new ArrayList<>();

        int pagesVisited = 0;
        int maxPagesToScan = 20;

        while (pagesVisited < maxPagesToScan) {
            pagesVisited++;
            ensureLoaded();

            List<WebElement> cards = driver.findElements(productCards);
            Map<String, String> asinToTitle = new LinkedHashMap<>();

            for (WebElement card : cards) {
                try {

                    if (isSponsored(card)) continue;

                    String asin = card.getAttribute("data-asin");
                    if (asin == null || asin.isBlank() || asin.length() != 10) continue;

                    String priceText = null;
                    List<WebElement> off = card.findElements(priceOffscreen);
                    if (!off.isEmpty()) priceText = off.get(0).getText();

                    if (priceText == null || priceText.isBlank()) {
                        List<WebElement> wh = card.findElements(priceWhole);
                        if (!wh.isEmpty()) priceText = wh.get(0).getText();
                    }
                    if (priceText == null || priceText.isBlank()) continue;

                    long price = MoneyUtils.parseEgpToLong(priceText);
                    if (price <= 0) continue;

                    if (price < egpThreshold) {
                        String title = "";
                        List<WebElement> t = card.findElements(titleAnchor);
                        if (!t.isEmpty()) title = t.get(0).getText().trim();
                        if (title.isBlank()) title = asin;

                        asinToTitle.putIfAbsent(asin, title);

                    }
                } catch (Exception ignored) {}
            }

            if (!asinToTitle.isEmpty()) {
                for (Map.Entry<String, String> e : asinToTitle.entrySet()) {
                    String asin = e.getKey();
                    driver.get("https://www.amazon.eg/dp/" + asin);

                    new ProductPage(driver)
                            .ensureLoaded()
                            .addToCart();

                    addedAsins.add(asin);
                }
                return addedAsins;
            }

            if (!goToNextPage()) return addedAsins;
        }

        return addedAsins;
    }

    private boolean goToNextPage() {
        ensureLoaded();

        if (waits.present(nextDisabled)) return false;

        if (!waits.present(nextPage)) return false;

        String oldUrl = driver.getCurrentUrl();
        WebElement first = driver.findElements(productCards).isEmpty()
                ? null
                : driver.findElements(productCards).get(0);

        waits.clickSafe(nextPage);

        try {
            if (first != null) waits.waitUntilStale(first);
            else waits.waitForUrlChangeFrom(oldUrl);
        } catch (Exception ignored) {}

        ensureLoaded();
        return true;
    }


    private void stabilize() {
        // only stabilize if we're on results page
        if (Objects.requireNonNull(driver.getCurrentUrl()).contains("/s?")) {
            waits.visible(resultsContainer);
        }
    }

    private boolean isSponsored(WebElement card) {
        // Text-based (works for EN + AR)
        String text = card.getText().toLowerCase();
        if (text.contains("sponsored") || text.contains("إعلان")) return true;

        // DOM markers
        if (!card.findElements(By.cssSelector("[data-component-type='sp-sponsored-result']")).isEmpty())
            return true;

        if (!card.findElements(By.cssSelector(".s-sponsored-label-text")).isEmpty())
            return true;

        return !card.findElements(By.cssSelector("[aria-label='Sponsored']")).isEmpty();
    }


}