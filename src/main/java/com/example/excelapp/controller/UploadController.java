package com.example.excelapp.controller;

import com.example.excelapp.model.ExcelData;
import com.example.excelapp.service.ExcelService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Controller
public class UploadController {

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

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("expectedTitle", expectedTitle);
        model.addAttribute("expectedDescription", expectedDescription);
        model.addAttribute("expectedVersion", expectedVersion);
        model.addAttribute("expectedDocumentCode", expectedDocumentCode);
        return "index";
    }

    @PostMapping("/upload")
    public String uploadExcel(@RequestParam("file") MultipartFile file, Model model) {
        ExcelData excelData = excelService.processExcel(file);

        model.addAttribute("expectedTitle", expectedTitle);
        model.addAttribute("expectedDescription", expectedDescription);
        model.addAttribute("expectedVersion", expectedVersion);
        model.addAttribute("expectedDocumentCode", expectedDocumentCode);

        model.addAttribute("excelData", excelData);
        model.addAttribute("processed", true);
        return "index";
    }

    @GetMapping("/download-sample")
    public ResponseEntity<byte[]> downloadSample() throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            // Sheet 1: Metadata
            Sheet metaSheet = workbook.createSheet("Metadata");

            // Apply some styling
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row titleRow = metaSheet.createRow(0);
            Cell titleLabel = titleRow.createCell(0);
            titleLabel.setCellValue("Title");
            titleLabel.setCellStyle(headerStyle);
            metaSheet.createRow(1).createCell(0).setCellValue("Description");
            metaSheet.createRow(2).createCell(0).setCellValue("Version");
            metaSheet.createRow(3).createCell(0).setCellValue("Document Code");

            metaSheet.getRow(0).createCell(1).setCellValue(expectedTitle);
            metaSheet.getRow(1).createCell(1).setCellValue(expectedDescription);
            metaSheet.getRow(2).createCell(1).setCellValue(expectedVersion);
            metaSheet.getRow(3).createCell(1).setCellValue(expectedDocumentCode);

            // Auto-size columns
            metaSheet.autoSizeColumn(0);
            metaSheet.autoSizeColumn(1);

            // Sheet 2: Sample Data
            Sheet dataSheet = workbook.createSheet("Employees");
            Row dataHeader = dataSheet.createRow(0);
            String[] headers = {"Employee ID", "Full Name", "Department", "Hire Date", "Salary"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = dataHeader.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Dummy records
            Object[][] records = {
                    {101, "Alice Smith", "Engineering", "2022-03-15", 85000},
                    {102, "Bob Jones", "Marketing", "2021-08-01", 62000},
                    {103, "Charlie Brown", "Product", "2023-01-10", 78000}
            };

            for (int i = 0; i < records.length; i++) {
                Row row = dataSheet.createRow(i + 1);
                for (int j = 0; j < records[i].length; j++) {
                    Object val = records[i][j];
                    if (val instanceof Integer) {
                        row.createCell(j).setCellValue((Integer) val);
                    } else if (val instanceof Double) {
                        row.createCell(j).setCellValue((Double) val);
                    } else {
                        row.createCell(j).setCellValue(val.toString());
                    }
                }
            }

            for (int i = 0; i < headers.length; i++) {
                dataSheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);
            byte[] content = baos.toByteArray();

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            responseHeaders.setContentDispositionFormData("attachment", "sample_compliant_excel.xlsx");

            return ResponseEntity.ok()
                    .headers(responseHeaders)
                    .body(content);
        }
    }
}
