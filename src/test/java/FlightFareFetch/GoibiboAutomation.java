package FlightFareFetch;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.NetworkCaptureUtil;

import java.time.Duration;

public class GoibiboAutomation {
    public static void performSearch(WebDriver driver, String source, String destination, String depDate, String retDate) throws InterruptedException {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // Close sign-in popup if present
        try {
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//span[contains(@class,'icClose')]"))).click();
            System.out.println("Goibibo popup closed");
        } catch (Exception e) {
            System.out.println("No Goibibo popup");
        }

        /* ========= FROM CITY ========= */
        safeClick(driver, By.xpath("//label[@for='fromCity']"));

        // Now input is safe
        WebElement fromInput = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//input[@placeholder='From']")
                )
        );

        fromInput.sendKeys(source);
        Thread.sleep(2000);


        // Select the first suggestion
        selectFirstSuggestion(driver);


        /* ========= TO CITY ========= */
        // 1️⃣ Click FROM container (NOT input)
        safeClick(driver, By.xpath("//label[@for='toCity']"));

        // Now input is safe
        WebElement toInput = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//input[@placeholder='To']")
                )
        );

        toInput.sendKeys(destination);
        Thread.sleep(2000);

        // Select the first suggestion
        selectFirstSuggestion(driver);

        //Start Network connection
        NetworkCaptureUtil.startNetworkCapture(
                (ChromeDriver) driver, "Goibibo"

        );

        //Click Search
        safeClick(driver, By.xpath(
                "//a[@class='primaryBtn font24 latoBold widgetSearchBtn ']"
        ));

        //Wait for the page to load
//        wait.until(ExpectedConditions.presenceOfElementLocated(
//                By.xpath("//div[@data-testid='listing-card']")
//        ));

        Thread.sleep(8000); // ONLY to allow network calls to complete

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
