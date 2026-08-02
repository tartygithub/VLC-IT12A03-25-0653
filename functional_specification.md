# Functional Specification: Excel Validator Web Application

This document outlines the functional and non-functional specifications for the Excel Validator Web Application. The application is a Spring Boot 3 web application with H2/Oracle database capabilities, dual-mode security, and a beautiful dynamic tabbed parsing interface.

---

## 1. Executive Summary
The Excel Validator Web Application provides a highly configurable, secure system to validate, parse, and visually display tabular data from uploaded Excel spreadsheets (`.xlsx`). It is designed for enterprise environments, supporting both local database user stores and corporate LDAP directories, and is fully ready to deploy on modern cloud environments via Docker and Kubernetes.

---

## 2. Key Features
- **Configurable Excel Rules**: Customize the expected Spreadsheet Title, Description, Version number, and Document Code directly from properties.
- **Strict Excel Metadata Validation**: Ensures that only valid spreadsheets containing matching title, description, version, and document code in the first "Metadata" sheet are accepted and processed.
- **Dynamic Tabbed Column Parsing**: Displays every sheet of the processed spreadsheet as an interactive tab, listing identified column headers and full table details in a modern table grid.
- **Dual-Mode Enterprise Security**: Support for standard local database user authentication (JPA) or corporate Active Directory/LDAP integration.
- **Account Maintenance & Creation**: Full user self-registration and personal account updates (full name, email, password resets).
- **Branded API Documentation (Swagger)**: Exposes a developer-friendly REST API under interactive OpenAPI 3 (Swagger UI).
- **Template Downloader**: Autogenerates a standard, compliant Excel template based on the current configuration for users to test immediately.

---

## 3. Detailed Functional Requirements

### 3.1. Authentication & Dual-Mode Security
- **Requirement F-101 (Basic Validation)**: Users must login using a username and password. Empty inputs or incorrect credentials trigger safe authentication errors.
- **Requirement F-102 (LDAP Mode)**: When `security.ldap.enabled` is set to `true`, the application authenticates credentials against the configured corporate LDAP/Active Directory URL.
- **Requirement F-103 (Database Mode)**: When `security.ldap.enabled` is set to `false`, the application authenticates against the internal database (`app_users` table).
- **Requirement F-104 (Account Creation)**: In JPA mode, users can sign up using a registration form. Passwords must be hashed using a cryptographic bcrypt encoder. Usernames must be unique.
- **Requirement F-105 (Account Maintenance)**: Authenticated users can modify their Profile details (Full Name, Email) and change their account passwords.

### 3.2. Excel Parsing and Metadata Validation
- **Requirement F-201 (Acceptance Boundary)**: The system accepts Excel files (`.xlsx` format) via a web portal file selector or a programmatic API.
- **Requirement F-202 (Metadata Verification)**:
  - The first worksheet of the workbook acts as the **Metadata** block.
  - The system scans this sheet looking for the labels `"Title"`, `"Description"`, `"Version"`, and `"Document Code"`.
  - The adjacent cell value for each key is checked against the configured system property.
  - If all four parameters match, the file is marked as `Processed`. If any mismatch is found, the file is immediately marked as `Failed` with a detailed mismatch message.
- **Requirement F-203 (Dynamic UI Columns & Details)**:
  - For processed files, the application parses every worksheet (both metadata and data sheets).
  - The system dynamically extracts the first non-empty row as the columns header list.
  - Subsequent rows are read as table cell string grids.
  - All parsed sheets are rendered in the dashboard as interactive tabs using HTML Bootstrap components.

### 3.3. Configurable Excel Rules
- **Requirement F-301 (External Rules)**: All verification targets must be configurable at boot without modifying code. The active system-wide parameters are displayed on the sidebar of the main interface:
  - `excel.validation.title`
  - `excel.validation.description`
  - `excel.validation.version`
  - `excel.validation.documentCode`

---

## 4. UI/UX Specifications
The user interface is designed using modern Tailwind-inspired Bootstrap 5 colors (#1e293b Slate Blue, #3b82f6 Primary Blue, and #f1f5f9 light gray body background) for an optimal enterprise feel.

- **Login Screen**: Centered clean panel with clear error warnings. Includes a button to self-register.
- **Registration Screen**: Inputs for username, password, full name, and email. Checks for duplicate usernames.
- **Profile Maintenance Screen**: Allows editing name, email, and changing password.
- **Home/Dashboard Screen**:
  - **Header Hero Block**: Showcases active metadata expectations, document version, and document code.
  - **Sidebar Zone**: Drag-and-drop file selector, action buttons to process, and a button to download the compliant template.
  - **Details Center**: Features dynamic tabbed worksheets. Each tab lists detected columns, row counts, and an interactive scrollable datatable.

---

## 5. Security & Technology Stack
- **Framework**: Spring Boot 3.3.4, Spring Security, Thymeleaf.
- **Libraries**: Apache POI 5.3.0 for robust spreadsheet calculations.
- **Database**: H2 (Development & Testing), Oracle Database (Production Profile).
- **APIs**: Springdoc OpenAPI Starter WebMVC UI for Swagger compliance.
- **DevOps**: Multi-stage lightweight Docker image run as a non-privileged system user (`appuser`), and production-ready Kubernetes replicas with automated rolling updates.
