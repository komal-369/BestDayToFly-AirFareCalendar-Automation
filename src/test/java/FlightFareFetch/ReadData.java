package FlightFareFetch;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class ReadData {
    private static final String FILE_PATH = "src/main/resources/Flight_Data.xlsx";
    private Workbook workbook;

    /* Reading Data from Apache POI (a Java library used to read, write, and manipulate Excel)
     */
    public void ReadExcel() throws IOException {
        FileInputStream fis = new FileInputStream(FILE_PATH);
        workbook = WorkbookFactory.create(fis);
    }

    public List<Map<String, String>> getSheetData(String sheetName) throws IOException {
        List<Map<String, String>> sheetData = new ArrayList<>();
        Sheet sheet = workbook.getSheet(sheetName);

        if (sheet == null) {
            System.out.println("Sheet not found: " + sheetName);
            return sheetData;
        }

        Row headerRow = sheet.getRow(0); // first row as header
        int lastColumn = headerRow.getLastCellNum();

// Loop through all rows starting from 1 (skip header)
        for (int i = 1; i <= sheet.getLastRowNum(); i++) { // start at 1 to skip header
            Row row = sheet.getRow(i);
            if (row == null) continue;
            Map<String, String> rowData = new HashMap<>();
            for (int j = 0; j < headerRow.getLastCellNum(); j++) {
                // Get header cell safely
                Cell headerCell = headerRow.getCell(j);
                String headerName = (headerCell != null) ? headerCell.toString() : "Column" + j;

                // Get data cell safely
                Cell cell = row.getCell(j);
                String cellValue = (cell != null) ? cell.toString() : "";

                rowData.put(headerName, cellValue);
            }

            sheetData.add(rowData);

        }
        return sheetData;
    }

    public void closeWorkbook() throws IOException {
        if (workbook != null) {
            workbook.close();
        }
    }
}
