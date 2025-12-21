package FlightFareFetch;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.*;

public class TestFlight {
    public static void main(String[] args) {
        ReadData excel = new ReadData();
        WebDriver driver = null;
        try {
            ChromeOptions options = new ChromeOptions();
            options.setBinary("D:\\My_Work\\Proj_jdk\\Browsers\\chrome-win64\\chrome.exe"); // your path
            driver = new ChromeDriver(options);
            driver.manage().window().maximize();

            excel.ReadExcel();
            List<Map<String, String>> data = excel.getSheetData("Sheet1");

            System.out.println("Total rows read: " + data.size());
            System.out.println("First row: " + (data.isEmpty() ? "No data" : data.get(0)));

            boolean isFirstUrl = true;
            for (Map<String, String> row : data) {
                String url = row.get("SiteURL"); // column name from Excel

                if (url != null && !url.isEmpty()) {
                    if (isFirstUrl) {
                        driver.get(url);
                        System.out.println("Opening: " + url);
                        isFirstUrl = false;
                    } else {
                        System.out.println("Opening: " + url);
                        ((JavascriptExecutor) driver).executeScript("window.open('" + url + "', '_blank');");
                        ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
                        driver.switchTo().window(tabs.get(tabs.size() - 1));
                    }
                    String source = row.get("Source");
                    String destination = row.get("Destination");
                    String depDate = row.get("DepartureDate");
                    String retDate = row.get("ReturnDate");

                    Map<String, Object> lowest = null;
                    if (url.contains("makemytrip")) {
                        MakeMyTripAutomation.performSearch(driver, source, destination, depDate, retDate);
                        LowestFare.getLowest("D:\\My_Work\\Proj_jdk\\output\\json\\MakeMyTrip_response.json");
                    } else if (url.contains("goibibo")) {
                        GoibiboAutomation.performSearch(driver, source, destination, depDate, retDate);
                        LowestFare.getLowest("D:\\My_Work\\Proj_jdk\\output\\json\\Goibibo_response.json");
                    } else if (url.contains("cleartrip")) {
                        CleartripAutomation.performSearch(driver, source, destination, depDate, retDate);
                        LowestFare.getLowest("D:\\My_Work\\Proj_jdk\\output\\json\\Cleartrip_response.json");
                    } else {
                        break;
                    }
                    // Process the returned lowest fare
                    if (lowest != null) {
                        double minPrice = (double) lowest.get("minPrice");
                        Iterable<String> dates = (Iterable<String>) lowest.get("dates");

                        StringBuilder message = new StringBuilder();
                        message.append("Lowest price: ₹").append(minPrice).append("\nDates with lowest price:\n");
                        for (String date : dates) {
                            message.append(date).append("\n");
                        }

                        // Now you can use this message for email, Telegram, or logging
                        System.out.println(message);
                    }
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                excel.closeWorkbook();
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (driver != null) {
                driver.quit();
            }
        }
    }
}