package FlightFareFetch;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.v123.network.Network;
import org.openqa.selenium.devtools.v123.network.model.Response;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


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

        // Click Flights safely
        //safeClick(driver, By.xpath("//span[text()='Flights']"));

        // Click FROM safely (handles late overlays)
        safeClick(driver, By.id("fromCity"));

        // Now input is safe
        WebElement fromInput = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//input[@placeholder='From']")
                )
        );
        fromInput.sendKeys(source);
        Thread.sleep(2000);

        // Select suggestion
        safeClick(driver, By.xpath(
                "//ul[contains(@class,'react-autosuggest__suggestions-list')]//li[1]"
        ));

        // Click TO safely (handles late overlays)
        safeClick(driver, By.id("toCity"));

        // Now input is safe
        WebElement toInput = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//input[@placeholder='To']")
                )
        );
        toInput.sendKeys(destination);
        Thread.sleep(2000);

        // Select suggestion
        safeClick(driver, By.xpath(
                "//ul[contains(@class,'react-autosuggest__suggestions-list')]//li[1]"
        ));

        //Click Search button
        safeClick(driver, By.xpath(
                "//a[@class='primaryBtn font24 latoBold widgetSearchBtn ']"
        ));



    }


    public static void stabilizeUI(WebDriver driver) {
        try {
            WebElement body = driver.findElement(By.tagName("body"));
            if (!body.equals(driver.switchTo().activeElement())) {
                body.click();
            }
        } catch (Exception ignored) {}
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



}
