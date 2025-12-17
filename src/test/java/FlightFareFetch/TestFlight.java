package FlightFareFetch;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.v123.network.Network;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

public class TestFlight {
    public static void main(String[] args) {
        ReadData excel = new ReadData();
        WebDriver driver = null;
        try {
            driver = new ChromeDriver();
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
                    }
                    else{
                        System.out.println("Opening: " + url);
                        ((JavascriptExecutor) driver).executeScript("window.open('" + url + "', '_blank');");
                        ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
                        driver.switchTo().window(tabs.get(tabs.size() - 1));
                    }

                    //Thread.sleep(2000); // wait for 2 seconds
                    //closePopupIfPresent(driver, url);
                    String source = row.get("Source");
                    String destination = row.get("Destination");
                    String depDate = row.get("DepartureDate");
                    String retDate = row.get("ReturnDate");
                    if (url.contains("makemytrip")) {
                        MakeMyTripAutomation.performSearch(driver, source, destination, depDate, retDate);
                        MakeMyTripReader.MakeMyTripFare();

//                    } else if (url.contains("goibibo")) {
//                        GoibiboAutomation.performSearch(driver, source, destination, depDate, retDate);
//                    } else if (url.contains("cleartrip")) {
//                      CleartripAutomation.performSearch(driver, source, destination, depDate, retDate);
                    }
//                    else{
//                        break;
//                    }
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
//            if (driver != null) {
//                driver.quit();
//            }
        }
    }
}