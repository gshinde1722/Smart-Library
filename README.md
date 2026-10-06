# SMART LIBRARY — Multi-College Library Management System

A production-ready **Full-Stack Java Web Application** built for academic college engineering mini-projects and viva demonstrations.

---

## 📌 Project Overview

**SMART LIBRARY** is an institutional-grade, multi-tenant academic library management platform. It allows multiple colleges to share a single platform infrastructure while ensuring **strict data isolation** between colleges.

The platform provides dedicated role-based portals for:
1. **Student** — Digital library ID with unique barcode, book search & availability checking, "My Books" issued tracking with due dates, borrowing history.
2. **Librarian** — Optical camera and hardware USB barcode scanning, book issue & return workflows, catalog management, physical copies inventory, overdue tracking.
3. **College Admin** — Institutional Dean/Principal portal for managing students, librarians, physical inventory, and college analytics.
4. **Super Admin** — Platform-level governance, reviewing and approving college affiliation requests, activating new institutional tenants.

---

## 🚀 Technology Stack

### Backend
- **Language:** Java 21 (LTS)
- **Framework:** Spring Boot 3.2.5 (Spring MVC / REST Controllers)
- **Security:** Spring Security 6 with stateless JWT (JSON Web Tokens) & BCrypt password hashing
- **Persistence:** Spring Data JPA / Hibernate 6 ORM
- **Database:** MySQL / MariaDB (Port 3306)
- **Build Tool:** Apache Maven 3.9.6

### Frontend
- **Languages:** HTML5, CSS3, JavaScript (ES6+ async/await)
- **Styling:** Bootstrap 5.3 + FontAwesome 6 + Custom responsive UI
- **Barcode Engine:** Optical camera scanning (Html5-QRCode) + Physical USB/Bluetooth barcode scanner hardware wedge listener + Manual fallback

### Architecture
```
Frontend (HTML5 / Bootstrap 5 / Barcode Scanner)
       │  (REST API calls with JWT Bearer Token)
       ▼
Spring Boot REST Controllers (@RestController)
       │
Service Layer (@Service) - Business Logic & Multi-College Tenant Enforcement
       │
Repository Layer (@Repository) - Spring Data JPA
       │
Hibernate 6 ORM
       │
MySQL Database (smart_library_db)
```

---

## 🔑 Default Demo Accounts (Instant Viva Demonstration)

The system automatically initializes a pre-configured college (**Apex Institute of Technology**, code `APEX`) and all 4 user roles on first startup:

| Role | Username | Password | Purpose & Access |
|---|---|---|---|
| **Super Admin** | `superadmin` | `admin123` | Platform governance, approving college requests |
| **College Admin** | `admin.apex` | `admin123` | College Dean: staff, students, analytics |
| **Librarian** | `librarian.apex` | `lib123` | Book issue/return, barcode scanner, catalog |
| **Student** | `student.apex` | `stu123` | Digital library card, book search, My Books |

*Tip: The login page includes 1-click demo buttons that pre-fill credentials for quick demonstration.*

---

## 🛠️ Prerequisites & Setup Guide

### 1. Requirements
- **Java:** JDK 21+
- **Maven:** Maven 3.8+
- **MySQL:** MySQL 8.0+ or MariaDB 10.11+ running on `localhost:3306`

### 2. Database Configuration
1. Start your local MySQL service on port 3306.
2. The application automatically creates and updates tables in `smart_library_db`. If needed, create the database manually:
```sql
CREATE DATABASE IF NOT EXISTS smart_library_db;
```
3. Database credentials can be configured in `backend/src/main/resources/application.properties` or via environment variables:
   - `DB_URL`: `jdbc:mysql://localhost:3306/smart_library_db`
   - `DB_USERNAME`: `root`
   - `DB_PASSWORD`: `(your password, or blank)`

### 3. Running the Backend
From the project root:
```bash
# Navigate to backend and run via Maven
cd backend
mvn spring-boot:run
```

Once started, the application will display:
```
Tomcat started on port 8080 (http) with context path ''
Started SmartLibraryApplication in X.XXX seconds
```

### 4. Accessing the Application
Open your web browser and navigate to:
```
http://localhost:8080
```

---

## 📋 Complete Viva Demonstration Flow

Follow this step-by-step walkthrough to demonstrate the complete functionality during a project evaluation or viva:

1. **Open Portal:** Navigate to `http://localhost:8080`.
2. **Review Public College Directory:** Notice "Apex Institute of Technology" listed with active status.
3. **Submit College Registration:**
   - Click **"Register College"**.
   - Submit request for *"Silicon Valley Engineering College"*.
   - Status is recorded as `PENDING`.
4. **Super Admin Approval:**
   - Click **"Sign In"** ➔ Click demo button **"Super Admin"** (`superadmin` / `admin123`).
   - In **Registration Requests**, inspect the submitted request.
   - Click **"Approve"** ➔ Assign Code `SVEC` ➔ Confirm.
   - The college is now provisioned with an isolated library tenant and default Dean account!
5. **Student Self-Registration:**
   - Sign out ➔ Click **"Student Registration"**.
   - Select *"Apex Institute of Technology"*.
   - Enter details and submit.
   - Notice the unique **Student Barcode** automatically generated (`STU-APEX-XXXX`).
6. **Student Catalog Search:**
   - Sign in as Student (`student.apex` / `stu123`).
   - View digital library card with barcode.
   - Search catalog for *"Algorithms"* or *"Operating Systems"*.
   - Open **"My Books"** to view current loans.
7. **Librarian Catalog Management:**
   - Sign out ➔ Sign in as Librarian (`librarian.apex` / `lib123`).
   - Open **"Book Catalog"** ➔ Click **"Add New Book"** (e.g., *"Computer Networks"*).
   - Click **"Copies"** ➔ Click **"Add Physical Copy"** (generates unique copy barcode `BC-APEX-XXX`).
8. **Issue Book via Barcode:**
   - Open **"Issue Book"** tab.
   - Scan or enter Student Barcode: `STU-APEX-1001` ➔ Click **Verify Student** (validates college, limit, overdue status).
   - Scan or enter Book Copy Barcode: `BC-APEX-101-2` ➔ Click **Verify Copy** (validates AVAILABLE).
   - Click **"Issue Book"**.
   - Copy status immediately updates to `ISSUED`.
9. **Verify Student Dashboard Update:**
   - Sign in as Student (`student.apex`).
   - Open **"My Books"**: The newly issued book appears with due date!
10. **Return Book via Barcode:**
    - Sign in as Librarian (`librarian.apex`).
    - Open **"Return Book"** tab.
    - Scan copy barcode `BC-APEX-101-2` ➔ Click **"Inspect Loan"**.
    - Click **"Confirm Return"**.
    - Copy status reverts to `AVAILABLE`.
11. **College Admin Reports:**
    - Sign in as College Admin (`admin.apex` / `admin123`).
    - View live real-time statistics: Enrolled Students, Staff, Total Inventory, Available vs. Issued copies, Overdue loans, Circulation audit log.

---

## 🔒 Security & Multi-Tenancy Architecture

- **Stateless JWT Security:** Authentication utilizes HMAC-SHA256 signed JWT tokens containing User ID, Role, and College ID.
- **Server-Side Tenant Enforcement:** The service layer verifies `entity.getCollege().getId().equals(currentUser.getCollegeId())` on all queries and mutations. Cross-college access via IDs, paths, or query params is strictly blocked (403 Forbidden).
- **Password Security:** All passwords are encrypted with BCrypt (strength 10). Plain text passwords are never stored.

---

## 📁 Project Structure

```
smart-library/
│
├── backend/
│   ├── pom.xml                                 # Maven build configuration
│   └── src/
│       ├── main/
│       │   ├── java/com/smartlibrary/
│       │   │   ├── SmartLibraryApplication.java # Spring Boot entrypoint
│       │   │   ├── config/                     # SecurityConfig, WebMvcConfig, DataInitializer
│       │   │   ├── security/                   # JwtTokenProvider, UserPrincipal, Filters
│       │   │   ├── entity/                     # 9 JPA Entities (College, User, Book, BookCopy, Loan...)
│       │   │   ├── repository/                 # Spring Data JPA Repositories
│       │   │   ├── service/                    # Business Logic & Multi-College Isolation
│       │   │   ├── controller/                 # REST API Controllers
│       │   │   ├── dto/                        # Request & Response DTOs
│       │   │   └── exception/                  # Global Exception Handling
│       │   └── resources/
│       │       ├── application.properties      # Database & JWT configurations
│       │       └── static/                     # Embedded static frontend assets
│       └── test/
│
├── frontend/
│   ├── index.html                              # Public Home & Login / Registration Modals
│   ├── css/
│   │   └── style.css                           # Custom responsive styles & barcode visuals
│   ├── js/
│   │   ├── api.js                              # Centralized JWT API client & auth helpers
│   │   └── barcode-scanner.js                  # Camera & USB hardware scanner controller
│   └── pages/
│       ├── student-dashboard.html              # Student Portal
│       ├── librarian-dashboard.html            # Librarian Operations Hub
│       ├── college-admin-dashboard.html        # College Admin Management
│       └── super-admin-dashboard.html          # Super Admin Governance
│
├── PROJECT.md                                  # Complete Project Architecture & Status Documentation
├── README.md                                   # Comprehensive Project Guide & Viva Instructions
└── .gitignore                                  # Git exclusion rules
```

---

## 📡 Core REST API Endpoints

### Authentication & Public
- `POST /api/auth/login` — Authenticate and receive JWT token
- `POST /api/auth/student-register` — Self-register as a student
- `GET /api/colleges/public` — List active colleges
- `POST /api/college-registration` — Submit affiliation request

### Student Portal (`ROLE_STUDENT`)
- `GET /api/student/dashboard` — Student borrowing metrics
- `GET /api/student/profile` — Profile and barcode identifier
- `GET /api/student/books` — Search books in student's college
- `GET /api/student/loans/active` — Currently issued books & due dates
- `GET /api/student/loans/history` — Student borrowing history

### Librarian Operations (`ROLE_LIBRARIAN`)
- `GET /api/librarian/dashboard` — Library circulation metrics
- `GET /api/librarian/students/barcode/{barcode}` — Lookup student by barcode
- `GET /api/librarian/copies/barcode/{barcode}` — Lookup book copy by barcode
- `POST /api/librarian/loans/issue` — Issue book with barcode validation
- `POST /api/librarian/loans/return` — Return book with barcode
- `POST /api/librarian/books` — Add book to catalog
- `POST /api/librarian/books/{id}/copies` — Add physical copy & barcode

### College Admin (`ROLE_COLLEGE_ADMIN`)
- `GET /api/college-admin/dashboard` — Institutional analytics
- `GET /api/college-admin/students` — Manage college students
- `GET /api/college-admin/librarians` — Manage library staff
- `POST /api/college-admin/librarians` — Create librarian account

### Super Admin (`ROLE_SUPER_ADMIN`)
- `GET /api/super-admin/dashboard` — Platform overview
- `GET /api/super-admin/requests` — View pending affiliation requests
- `POST /api/super-admin/requests/{id}/review` — Approve/Reject college
- `PATCH /api/super-admin/colleges/{id}/toggle-status` — Toggle college active status

---

## ❓ Troubleshooting

1. **Port 8080 already in use:**
   - In `backend/src/main/resources/application.properties`, change `server.port=8081` (or specify via `-Dserver.port=8081`).
2. **Cannot connect to MySQL database:**
   - Verify MySQL/MariaDB is running on port 3306.
   - Verify database username and password in `application.properties`.
3. **Camera scanner not opening:**
   - Ensure your browser allows camera access (or use the built-in manual barcode entry / demo buttons).
