package com.example.excelapp.service;

import com.example.excelapp.model.ExcelData;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
public class ExcelService {

    @Value("${excel.validation.title}")
    private String expectedTitle;

    @Value("${excel.validation.description}")
    private String expectedDescription;

    @Value("${excel.validation.version}")
    private String expectedVersion;

    @Value("${excel.validation.documentCode}")
    private String expectedDocumentCode;

    /**
     * Parses and validates an Excel file.
     * The first sheet is treated as the metadata sheet, containing title, description, version, and document code.
     * Additional sheets are treated as data sections.
     */
    public ExcelData processExcel(MultipartFile file) {
        ExcelData excelData = new ExcelData();
        excelData.setFileName(file.getOriginalFilename());
        excelData.setConfiguredTitle(expectedTitle);
        excelData.setConfiguredDescription(expectedDescription);
        excelData.setConfiguredVersion(expectedVersion);
        excelData.setConfiguredDocumentCode(expectedDocumentCode);

        if (file.isEmpty()) {
            excelData.setStatus("Failed");
            excelData.setMessage("File is empty.");
            return excelData;
        }

        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            int sheetCount = workbook.getNumberOfSheets();
            if (sheetCount == 0) {
                excelData.setStatus("Failed");
                excelData.setMessage("Excel file has no sheets.");
                return excelData;
            }

            // Step 1: Validate Metadata Sheet (First Sheet)
            Sheet metadataSheet = workbook.getSheetAt(0);
            boolean metadataValid = validateMetadata(metadataSheet, excelData);
            if (!metadataValid) {
                excelData.setStatus("Failed");
                // Message has been set in validateMetadata
                return excelData;
            }

            // Step 2: Read Data Sheets (Subsequent Sheets or remaining sheets)
            // If only 1 sheet exists and metadata is valid, we can parse it, but usually the additional sheets have columns.
            // Let's support reading any sheet with columns and data.
            for (int i = 0; i < sheetCount; i++) {
                Sheet sheet = workbook.getSheetAt(i);
                // Skip metadata sheet from sections, or keep it if desired?
                // Let's include all sheets as sections so that user can display all columns in a webpage,
                // including details under each section.
                ExcelData.ExcelSection section = parseSheet(sheet);
                excelData.getSections().add(section);
            }

            excelData.setStatus("Processed");
            excelData.setMessage("Excel document validated and processed successfully.");

        } catch (Exception e) {
            excelData.setStatus("Failed");
            excelData.setMessage("Error parsing Excel file: " + e.getMessage());
        }

        return excelData;
    }

    private boolean validateMetadata(Sheet sheet, ExcelData excelData) {
        // We will scan the first sheet for Title, Description, Version, and Document Code.
        // For flexibility, let's search for keywords in cells:
        // "Title", "Description", "Version", "Document Code" (case-insensitive)
        // and check if their adjacent cells or values match our expectations.
        String parsedTitle = null;
        String parsedDescription = null;
        String parsedVersion = null;
        String parsedDocumentCode = null;

        for (Row row : sheet) {
            for (int colIdx = 0; colIdx < row.getLastCellNum(); colIdx++) {
                Cell cell = row.getCell(colIdx);
                if (cell == null || cell.getCellType() != CellType.STRING) {
                    continue;
                }
                String cellVal = cell.getStringCellValue().trim().toLowerCase();
                Cell valueCell = row.getCell(colIdx + 1);
                String valueStr = getCellValueAsString(valueCell);

                if (cellVal.contains("title")) {
                    parsedTitle = valueStr;
                } else if (cellVal.contains("description")) {
                    parsedDescription = valueStr;
                } else if (cellVal.contains("version")) {
                    parsedVersion = valueStr;
                } else if (cellVal.contains("document code") || cellVal.contains("documentcode") || cellVal.contains("code")) {
                    parsedDocumentCode = valueStr;
                }
            }
        }

        if (parsedTitle == null || !parsedTitle.equalsIgnoreCase(expectedTitle.trim())) {
            excelData.setMessage(String.format("Metadata mismatch: Title expect '%s' but got '%s'.", expectedTitle, parsedTitle));
            return false;
        }
        if (parsedDescription == null || !parsedDescription.equalsIgnoreCase(expectedDescription.trim())) {
            excelData.setMessage(String.format("Metadata mismatch: Description expect '%s' but got '%s'.", expectedDescription, parsedDescription));
            return false;
        }
        if (parsedVersion == null || !parsedVersion.equalsIgnoreCase(expectedVersion.trim())) {
            excelData.setMessage(String.format("Metadata mismatch: Version expect '%s' but got '%s'.", expectedVersion, parsedVersion));
            return false;
        }
        if (parsedDocumentCode == null || !parsedDocumentCode.equalsIgnoreCase(expectedDocumentCode.trim())) {
            excelData.setMessage(String.format("Metadata mismatch: Document Code expect '%s' but got '%s'.", expectedDocumentCode, parsedDocumentCode));
            return false;
        }

        return true;
    }

    private ExcelData.ExcelSection parseSheet(Sheet sheet) {
        ExcelData.ExcelSection section = new ExcelData.ExcelSection();
        section.setSectionName(sheet.getSheetName());

        Iterator<Row> rowIterator = sheet.rowIterator();
        if (!rowIterator.hasNext()) {
            return section;
        }

        // Read headers from the first non-empty row
        Row headerRow = null;
        while (rowIterator.hasNext()) {
            Row r = rowIterator.next();
            if (!isRowEmpty(r)) {
                headerRow = r;
                break;
            }
        }

        if (headerRow == null) {
            return section;
        }

        int maxColNum = headerRow.getLastCellNum();
        List<String> headers = new ArrayList<>();
        for (int i = 0; i < maxColNum; i++) {
            Cell cell = headerRow.getCell(i);
            headers.add(getCellValueAsString(cell));
        }
        section.setColumns(headers);

        // Read remaining rows
        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            if (isRowEmpty(row)) {
                continue;
            }
            List<String> rowData = new ArrayList<>();
            for (int i = 0; i < maxColNum; i++) {
                Cell cell = row.getCell(i);
                rowData.add(getCellValueAsString(cell));
            }
            section.getRows().add(rowData);
        }

        return section;
    }

    private boolean isRowEmpty(Row row) {
        if (row == null) return true;
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK && !getCellValueAsString(cell).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                double num = cell.getNumericCellValue();
                if (num == (long) num) {
                    return String.format("%d", (long) num);
                } else {
                    return String.valueOf(num);
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (IllegalStateException e) {
                    try {
                        return String.valueOf(cell.getNumericCellValue());
                    } catch (Exception ex) {
                        return cell.getCellFormula();
                    }
                }
            case BLANK:
                return "";
            default:
                return "";
        }
    }
}
