package FlightFareFetch;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class GoibiboAutomation {
    public static void performSearch(WebDriver driver, String source, String destination, String depDate, String retDate) throws InterruptedException {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12));

        // Close sign-in popup if present
        try {
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//span[contains(@class,'icClose')]"))).click();
            System.out.println("Goibibo popup closed");
        } catch (Exception e) {
            System.out.println("No Goibibo popup");
        }

        /* ========= FROM CITY ========= */
        WebElement fromInput = wait.until(ExpectedConditions.elementToBeClickable(
                By.id("gosuggest_inputSrc")));

        fromInput.click();
        fromInput.clear();
        fromInput.sendKeys(source);

        // Wait & select suggestion
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[contains(@id,'react-autosuggest')]//li"))).click();

        /* ========= TO CITY ========= */
        WebElement toInput = wait.until(ExpectedConditions.elementToBeClickable(
                By.id("gosuggest_inputDest")));

        toInput.click();
        toInput.clear();
        toInput.sendKeys(destination);

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[contains(@id,'react-autosuggest')]//li"))).click();
    }
}
