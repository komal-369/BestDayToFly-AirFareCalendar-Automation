package FlightFareFetch;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.NetworkCaptureUtil;

import java.time.Duration;
public class MakeMyTripAutomation {
    public static void performSearch(WebDriver driver, String source, String destination, String depDate, String retDate) throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        // Close login popup
        try {
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//span[@class='commonModal__close']"))).click();
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//img[@alt='minimize']"))).click();
            System.out.println("Popup closed");
        } catch (Exception e) {
            System.out.println("No popup");
        }

        //Start Network connection
        NetworkCaptureUtil.startNetworkCapture(
                (ChromeDriver) driver,
                "MakeMyTrip"// 👈 allow all
        );


        // Click FROM safely (handles late overlays)
        safeClick(driver, By.id("fromCity"));

        // Now input is safe
        WebElement fromInput = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//input[@placeholder='From']")
                )
        );
        fromInput.sendKeys(source);
        Thread.sleep(3000);

        // Select the first suggestion
        selectFirstSuggestion(driver);

        // Click TO safely (handles late overlays)
        safeClick(driver, By.id("toCity"));

        // Now input is safe
        WebElement toInput = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//input[@placeholder='To']")
                )
        );
        toInput.sendKeys(destination);
        Thread.sleep(3000);

        // Select the first suggestion
        selectFirstSuggestion(driver);

        Thread.sleep(8000); // ONLY to allow network calls to complete

        //Click Search button
        safeClick(driver, By.xpath(
                "//a[@class='primaryBtn font24 latoBold widgetSearchBtn ']"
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

    public static void selectFirstSuggestion(WebDriver driver) {
        By firstSuggestion = By.xpath(
                "((//ul[contains(@class,'airportList')]/li)[1] | " +
                        "(//li[contains(@class,'react-autosuggest')]))[1]"
        );

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstSuggestion));

        // Click the first suggestion safely
        safeClick(driver, firstSuggestion);
    }
}
