package com.example.excelapp.service;

import com.example.excelapp.model.ExcelData;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("local")
public class ExcelServiceTest {

    @Autowired
    private ExcelService excelService;

    @Value("${excel.validation.title}")
    private String expectedTitle;

    @Value("${excel.validation.description}")
    private String expectedDescription;

    @Value("${excel.validation.version}")
    private String expectedVersion;

    @Value("${excel.validation.documentCode}")
    private String expectedDocumentCode;

    private byte[] createMockExcelBytes(String title, String description, String version, String docCode, boolean includeDataSheet) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            // Sheet 1: Metadata
            Sheet metaSheet = workbook.createSheet("Metadata");
            Row row0 = metaSheet.createRow(0);
            row0.createCell(0).setCellValue("Title");
            row0.createCell(1).setCellValue(title);

            Row row1 = metaSheet.createRow(1);
            row1.createCell(0).setCellValue("Description");
            row1.createCell(1).setCellValue(description);

            Row row2 = metaSheet.createRow(2);
            row2.createCell(0).setCellValue("Version");
            row2.createCell(1).setCellValue(version);

            Row row3 = metaSheet.createRow(3);
            row3.createCell(0).setCellValue("Document Code");
            row3.createCell(1).setCellValue(docCode);

            if (includeDataSheet) {
                // Sheet 2: Data
                Sheet dataSheet = workbook.createSheet("DataSheet");
                Row header = dataSheet.createRow(0);
                header.createCell(0).setCellValue("ID");
                header.createCell(1).setCellValue("Name");
                header.createCell(2).setCellValue("Value");

                Row dataRow = dataSheet.createRow(1);
                dataRow.createCell(0).setCellValue(1);
                dataRow.createCell(1).setCellValue("Test Record");
                dataRow.createCell(2).setCellValue(99.5);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);
            return baos.toByteArray();
        }
    }

    @Test
    public void testProcessExcel_Success() throws IOException {
        // Use the dynamically injected values from application.yml
        byte[] bytes = createMockExcelBytes(
                expectedTitle,
                expectedDescription,
                expectedVersion,
                expectedDocumentCode,
                true
        );

        MockMultipartFile file = new MockMultipartFile("file", "valid.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", bytes);

        ExcelData result = excelService.processExcel(file);

        assertNotNull(result);
        assertEquals("Processed", result.getStatus());
        assertTrue(result.getMessage().contains("validated and processed successfully"));
        assertEquals(2, result.getSections().size()); // Metadata and DataSheet

        // Check columns and rows on the second sheet
        ExcelData.ExcelSection dataSection = result.getSections().get(1);
        assertEquals("DataSheet", dataSection.getSectionName());
        assertEquals(3, dataSection.getColumns().size());
        assertEquals("ID", dataSection.getColumns().get(0));
        assertEquals("Name", dataSection.getColumns().get(1));
        assertEquals("Value", dataSection.getColumns().get(2));

        assertEquals(1, dataSection.getRows().size());
        assertEquals("1", dataSection.getRows().get(0).get(0));
        assertEquals("Test Record", dataSection.getRows().get(0).get(1));
        assertEquals("99.5", dataSection.getRows().get(0).get(2));
    }

    @Test
    public void testProcessExcel_MetadataMismatch_Title() throws IOException {
        byte[] bytes = createMockExcelBytes(
                "Wrong Title Override", // Incorrect title
                expectedDescription,
                expectedVersion,
                expectedDocumentCode,
                true
        );

        MockMultipartFile file = new MockMultipartFile("file", "invalid_title.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", bytes);

        ExcelData result = excelService.processExcel(file);

        assertNotNull(result);
        assertEquals("Failed", result.getStatus());
        assertTrue(result.getMessage().contains("Metadata mismatch: Title"));
    }

    @Test
    public void testProcessExcel_EmptyFile() {
        MockMultipartFile file = new MockMultipartFile("file", "empty.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", new byte[0]);

        ExcelData result = excelService.processExcel(file);

        assertNotNull(result);
        assertEquals("Failed", result.getStatus());
        assertEquals("File is empty.", result.getMessage());
    }
}
