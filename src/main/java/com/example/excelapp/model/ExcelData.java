package com.example.excelapp.model;

import java.util.ArrayList;
import java.util.List;

public class ExcelData {

    private String fileName;
    private String status; // "Processed" or "Failed"
    private String message;
    private String configuredTitle;
    private String configuredDescription;
    private String configuredVersion;
    private String configuredDocumentCode;
    private List<ExcelSection> sections = new ArrayList<>();

    // Getters and Setters
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getConfiguredTitle() { return configuredTitle; }
    public void setConfiguredTitle(String configuredTitle) { this.configuredTitle = configuredTitle; }

    public String getConfiguredDescription() { return configuredDescription; }
    public void setConfiguredDescription(String configuredDescription) { this.configuredDescription = configuredDescription; }

    public String getConfiguredVersion() { return configuredVersion; }
    public void setConfiguredVersion(String configuredVersion) { this.configuredVersion = configuredVersion; }

    public String getConfiguredDocumentCode() { return configuredDocumentCode; }
    public void setConfiguredDocumentCode(String configuredDocumentCode) { this.configuredDocumentCode = configuredDocumentCode; }

    public List<ExcelSection> getSections() { return sections; }
    public void setSections(List<ExcelSection> sections) { this.sections = sections; }

    public static class ExcelSection {
        private String sectionName; // e.g. Sheet Name
        private List<String> columns = new ArrayList<>(); // Column Headers
        private List<List<String>> rows = new ArrayList<>(); // Data Rows (each cell is a string)

        public String getSectionName() { return sectionName; }
        public void setSectionName(String sectionName) { this.sectionName = sectionName; }

        public List<String> getColumns() { return columns; }
        public void setColumns(List<String> columns) { this.columns = columns; }

        public List<List<String>> getRows() { return rows; }
        public void setRows(List<List<String>> rows) { this.rows = rows; }
    }
}
