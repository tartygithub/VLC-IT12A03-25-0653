package com.example.excelapp.controller;

import com.example.excelapp.model.ExcelData;
import com.example.excelapp.service.ExcelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/excel")
@Tag(name = "Excel Processing API", description = "Endpoints for uploading, validating and parsing Excel spreadsheets programmatically.")
public class ExcelApiController {

    @Autowired
    private ExcelService excelService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Upload and validate an Excel document",
            description = "Accepts an Excel spreadsheet (.xlsx), validates its metadata (Title, Description, Version, and Document Code) against the current configured parameters, and returns the status along with all parsed sections, columns and row data details."
    )
    @ApiResponse(
            responseCode = "200",
            description = "File parsed successfully",
            content = @Content(schema = @Schema(implementation = ExcelData.class))
    )
    public ResponseEntity<ExcelData> uploadExcel(
            @Parameter(description = "The Excel file to upload", required = true)
            @RequestParam("file") MultipartFile file) {

        ExcelData result = excelService.processExcel(file);
        return ResponseEntity.ok(result);
    }
}
