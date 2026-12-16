package utils;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class for Excel operations
 */
public class ExcelUtils {
    
    private Workbook workbook;
    private Sheet sheet;
    private String filePath;
    
    /**
     * Constructor to open Excel file
     */
    public ExcelUtils(String filePath, String sheetName) {
        this.filePath = filePath;
        try {
            FileInputStream fis = new FileInputStream(filePath);
            workbook = new XSSFWorkbook(fis);
            sheet = workbook.getSheet(sheetName);
            fis.close();
            if (sheet == null) {
                workbook.close();
                throw new RuntimeException("Sheet '" + sheetName + "' not found in Excel file: " + filePath);
            }
            LoggerUtils.info("Excel file loaded: " + filePath + ", Sheet: " + sheetName);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to open Excel file: " + filePath, e);
        }
    }
    
    /**
     * Get row count
     */
    public int getRowCount() {
        return sheet.getLastRowNum() + 1;
    }
    
    /**
     * Get column count
     */
    public int getColumnCount() {
        return sheet.getRow(0).getLastCellNum();
    }
    
    /**
     * Get cell data as string
     */
    public String getCellData(int rowNum, int colNum) {
        Row row = sheet.getRow(rowNum);
        if (row == null) {
            return "";
        }
        
        Cell cell = row.getCell(colNum);
        if (cell == null) {
            return "";
        }
        
        return getCellValueAsString(cell);
    }
    
    /**
     * Get cell data by column name
     */
    public String getCellData(int rowNum, String columnName) {
        Row headerRow = sheet.getRow(0);
        int colNum = -1;
        
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            if (getCellValueAsString(headerRow.getCell(i)).equals(columnName)) {
                colNum = i;
                break;
            }
        }
        
        if (colNum == -1) {
            throw new RuntimeException("Column not found: " + columnName);
        }
        
        return getCellData(rowNum, colNum);
    }
    
    /**
     * Get all test data as list of maps
     */
    public List<Map<String, String>> getAllData() {
        List<Map<String, String>> data = new ArrayList<>();
        Row headerRow = sheet.getRow(0);
        
        for (int i = 1; i < getRowCount(); i++) {
            if (isRowEmpty(sheet.getRow(i))) {
                continue;
            }
            Map<String, String> rowData = new LinkedHashMap<>();
            for (int j = 0; j < getColumnCount(); j++) {
                String columnName = getCellValueAsString(headerRow.getCell(j));
                String cellValue = getCellData(i, j);
                rowData.put(columnName, cellValue);
            }
            data.add(rowData);
        }
        
        return data;
    }
    
    /**
     * Read a sheet as a TestNG data provider array (one Map per row).
     * Rows whose "Run" column is not "Y" are skipped (rows without a Run column are kept).
     * The workbook is closed without writing anything back to the file.
     */
    public static Object[][] getTestData(String filePath, String sheetName) {
        ExcelUtils excel = new ExcelUtils(filePath, sheetName);
        try {
            List<Map<String, String>> rows = new ArrayList<>();
            for (Map<String, String> row : excel.getAllData()) {
                String run = row.get("Run");
                if (run == null || run.trim().isEmpty() || run.trim().equalsIgnoreCase("Y")) {
                    rows.add(row);
                }
            }
            Object[][] result = new Object[rows.size()][1];
            for (int i = 0; i < rows.size(); i++) {
                result[i][0] = rows.get(i);
            }
            LoggerUtils.info("Loaded " + rows.size() + " test data row(s) from sheet: " + sheetName);
            return result;
        } finally {
            excel.closeWithoutSaving();
        }
    }

    /**
     * Check whether a row has no non-blank cells
     */
    private boolean isRowEmpty(Row row) {
        if (row == null) {
            return true;
        }
        for (int j = 0; j < row.getLastCellNum(); j++) {
            if (!getCellValueAsString(row.getCell(j)).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static final DataFormatter FORMATTER = new DataFormatter();

    /**
     * Convert cell value to string exactly as Excel displays it
     * (keeps decimals and evaluates formulas instead of returning the formula text)
     */
    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
        return FORMATTER.formatCellValue(cell, evaluator);
    }
    
    /**
     * Set cell data
     */
    public void setCellData(int rowNum, int colNum, String value) {
        Row row = sheet.getRow(rowNum);
        if (row == null) {
            row = sheet.createRow(rowNum);
        }
        
        Cell cell = row.getCell(colNum);
        if (cell == null) {
            cell = row.createCell(colNum);
        }
        
        cell.setCellValue(value);
    }
    
    /**
     * Save and close workbook
     */
    public void close() {
        try {
            FileOutputStream fos = new FileOutputStream(filePath);
            workbook.write(fos);
            workbook.close();
            fos.close();
            LoggerUtils.info("Excel file saved and closed");
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to save Excel file: " + filePath, e);
        }
    }

    /**
     * Close workbook without writing changes back to the file
     */
    public void closeWithoutSaving() {
        try {
            workbook.close();
        } catch (IOException e) {
            // read-only use: nothing was written, so only log it
            LoggerUtils.warn("Could not close Excel file " + filePath + ": " + e.getMessage());
        }
    }
}
