package FlightFareFetch;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CleartripAutomation {
    public static void performSearch(WebDriver driver, String source, String destination, String depDate, String retDate) throws InterruptedException {


        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12));

        // Close popup if present
        try {
            wait.until(ExpectedConditions.elementToBeClickable(
                            By.xpath("//div[contains(@class,'pb-1') and contains(@class,'px-1')]//*[name()='svg']")))
                    .click();
            System.out.println("Cleartrip popup closed");
        } catch (Exception e) {
            System.out.println("No Cleartrip popup");
        }

        /* ========= FROM CITY ========= */
        WebElement fromInput = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//input[@placeholder='Where from?']")));

        fromInput.click();
        fromInput.clear();
        fromInput.sendKeys(source);

        // Select first suggestion
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul//li[contains(@class,'listItem')]"))).click();

        /* ========= TO CITY ========= */
        WebElement toInput = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//input[@placeholder='Where to?']")));

        toInput.click();
        toInput.clear();
        toInput.sendKeys(destination);

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul//li[contains(@class,'listItem')]"))).click();
    }
}
