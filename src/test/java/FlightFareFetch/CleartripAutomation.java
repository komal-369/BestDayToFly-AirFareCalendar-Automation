package FlightFareFetch;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.NetworkCaptureUtil;

import java.time.Duration;
import java.util.List;

public class CleartripAutomation {
    public static void performSearch(WebDriver driver, String source, String destination, String depDate, String retDate) throws InterruptedException {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // Close sign-in popup if present
        try {
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[@class='pb-1 px-1 flex flex-middle nmx-1']//*[name()='svg']//*[name()='path' and contains(@d,'M18 6L12 1')]"))).click();
            System.out.println("ClearTrip popup closed");
        } catch (Exception e) {
            System.out.println("No ClearTrip popup");
        }

        //Start Network connection
        NetworkCaptureUtil.startNetworkCapture(
                (ChromeDriver) driver,"Cleartrip"
        );

        /* ========= FROM CITY ========= */

        // Now input is safe
        WebElement fromInput = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//input[@placeholder='Where from?']")
                )
        );

        fromInput.sendKeys(source);
        Thread.sleep(3000);

        // Select the first suggestion
        selectFirstSuggestion(driver,source);


        /* ========= TO CITY ========= */

        // Now input is safe
        WebElement toInput = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//input[@placeholder='Where to?']")
                )
        );

        toInput.sendKeys(destination);
        Thread.sleep(3000);

        // Select the first suggestion
        selectFirstSuggestion(driver,destination);

        // Open Cleartrip departure calendar
        By fromDateBox = By.xpath("//div[@data-testid='dateSelectOnward']");
        safeClick(driver, fromDateBox);

        Thread.sleep(8000); // ONLY to allow network calls to complete

        // Select next available day
        By nextDay = By.xpath("//div[@aria-selected='false' and not(contains(@class,'disabled'))][1]");
        safeClick(driver, nextDay);
        Thread.sleep(8000); // ONLY to allow network calls to complete

        //Click Search
        safeClick(driver, By.xpath(
                "//h4[@class='sc-gEvEer AHmHT']"
        ));

    }
    public static void safeClick(WebDriver driver, By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        for (int i = 0; i < 3; i++) {
            try {
                wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
                return; // success
            } catch (ElementClickInterceptedException | TimeoutException e) {
                // Overlay appeared → dismiss and retry
                try {
                    driver.findElement(By.tagName("body")).click();
                } catch (Exception ignored) {}
            }
        }

        // Last fallback → JS click
        WebElement el = driver.findElement(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }
    public static void selectFirstSuggestion(WebDriver driver, String typedText) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // Combined locator for all suggestions (Cleartrip, Goibibo, MakeMyTrip)
        By suggestionsLocator = By.xpath(
                "//ul[contains(@class,'airportList')]/li | " +
                        "//li[contains(@class,'react-autosuggest')]"
        );

        // Wait until at least one suggestion is visible
        wait.until(ExpectedConditions.visibilityOfElementLocated(suggestionsLocator));

        // Find all visible suggestions
        List<WebElement> suggestions = driver.findElements(suggestionsLocator);

        // Click the first suggestion that contains the typed text (case-insensitive)
        for (int i = 0; i < suggestions.size(); i++) {
            String text = suggestions.get(i).getText().toLowerCase();
            if (text.contains(typedText.toLowerCase())) {

                // Build By locator for the matched index (1-based in XPath)
                By matchedSuggestion = By.xpath(
                        "(" +
                                "//ul[contains(@class,'airportList')]/li | " +
                                "//li[contains(@class,'react-autosuggest')]" +
                                ")[" + (i + 1) + "]"
                );

                safeClick(driver, matchedSuggestion); // ✅ still using By
                return;
            }
        }

        // Fallback: if no suggestion matches, click the first one
        safeClick(driver, By.xpath(
                "(" +
                        "//ul[contains(@class,'airportList')]/li | " +
                        "//li[contains(@class,'react-autosuggest')]" +
                        ")[1]"
        ));
    }


}
