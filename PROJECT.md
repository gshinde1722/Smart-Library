# SMART LIBRARY — MULTI-COLLEGE ACADEMIC LIBRARY MANAGEMENT PLATFORM

## 1. PROJECT OVERVIEW
- **Project Name:** Smart Library
- **Project Objective:** A comprehensive, full-stack multi-college academic library management platform enabling multiple colleges to manage their campus library operations independently with strict tenant data isolation.
- **Target Users:** 
  1. Students (Digital ID with barcode, catalog search, availability status, active borrowing & history tracking)
  2. Librarians (Dual-mode optical camera & hardware USB barcode scanning, issue/return workflows, physical copy management, overdue monitoring)
  3. College Admins (Institutional Dean/Principal portal for staff, students, physical inventory, and circulation analytics)
  4. Super Admins (Platform-level college approval, onboarding, and multi-college governance)
- **Main Workflow:** 
  Public college affiliation request -> Super Admin approval & onboarding -> College Admin provisions staff & students -> Librarian catalogs books & generates physical copy barcodes -> Librarian scans student barcode & book copy barcode to issue books -> Student views issued book & due date in "My Books" -> Librarian scans copy barcode to return books -> Overdue tracking & analytics update in real time.

---

## 2. TECHNOLOGY STACK
- **Java Version:** OpenJDK 21 (LTS - Microsoft Build)
- **Spring Boot Version:** 3.2.5
- **Build Tool:** Apache Maven 3.9.6
- **Backend Framework:** Spring Boot (Spring MVC / REST APIs)
- **Data Persistence:** Spring Data JPA / Hibernate 6 ORM
- **Security:** Spring Security 6 with BCrypt password hashing & JWT (JSON Web Token) token-based authentication
- **Database:** MySQL / MariaDB (Port 3306)
- **Frontend:** HTML5, CSS3, JavaScript (ES6+ async/await), Bootstrap 5.3, FontAwesome 6, Html5-QRCode scanner integration
- **Visual Design:** Academic UI theme (`#1E3A5F` navy primary, `#2563EB` accent blue, `#F8FAFC` background, `#0F172A` text, Inter typography, responsive sidebar navigation)
- **Architecture:** Client-Server decoupled REST Architecture with embedded Spring static resource hosting

---

## 3. ARCHITECTURE
```
Frontend (HTML5 / CSS3 / JavaScript / Bootstrap 5 / Barcode Scanner)
       │  (REST API calls with JWT Bearer Token)
       ▼
REST Controllers (@RestController)
       │
Service Layer (@Service) - Business Logic & Multi-College Tenant Enforcement
       │
Repository Layer (@Repository) - Spring Data JPA Repositories
       │
JPA / Hibernate ORM Layer
       │
MySQL Database (smart_library_db)
```

### Important Architectural Components:
- **Tenant Context / Multi-College Security:** Every authenticated user (except SUPER_ADMIN) is associated with a specific `College`. Service layer strictly validates that all accessed resources belong to the caller's college, blocking any cross-college access via IDs, paths, or query params (returns HTTP 403 Forbidden).
- **Stateless JWT Security Filter:** Validates token on each request, sets `SecurityContext`, and extracts user details + college association.
- **Separation of Book vs BookCopy:** Abstract book metadata (title, author, ISBN) is separated from physical item copies (each with unique barcode, rack location, and availability status).
- **Dual Barcode Input System:** Librarian issue and return interfaces support optical camera scanning (Html5-QRCode), hardware USB/Bluetooth barcode scanner keyboard wedge listeners, and manual barcode input fallback.

---

## 4. PACKAGE STRUCTURE
```
com.smartlibrary
├── SmartLibraryApplication.java
├── config/
│   ├── SecurityConfig.java
│   ├── WebMvcConfig.java
│   └── DataInitializer.java
├── security/
│   ├── JwtTokenProvider.java
│   ├── JwtAuthenticationFilter.java
│   ├── CustomUserDetailsService.java
│   └── UserPrincipal.java
├── entity/
│   ├── College.java
│   ├── CollegeRegistrationRequest.java
│   ├── User.java
│   ├── Student.java
│   ├── Librarian.java
│   ├── CollegeAdmin.java
│   ├── Book.java
│   ├── BookCopy.java
│   └── Loan.java
├── repository/
│   ├── CollegeRepository.java
│   ├── CollegeRegistrationRequestRepository.java
│   ├── UserRepository.java
│   ├── StudentRepository.java
│   ├── LibrarianRepository.java
│   ├── CollegeAdminRepository.java
│   ├── BookRepository.java
│   ├── BookCopyRepository.java
│   └── LoanRepository.java
├── service/
│   ├── AuthService.java
│   ├── CollegeService.java
│   ├── BookService.java
│   ├── LoanService.java
│   ├── StudentService.java
│   ├── LibrarianService.java
│   └── DashboardService.java
├── controller/
│   ├── AuthController.java
│   ├── CollegeRegistrationController.java
│   ├── SuperAdminController.java
│   ├── CollegeAdminController.java
│   ├── LibrarianController.java
│   └── StudentController.java
├── dto/
│   ├── ApiResponse.java
│   ├── AuthDto.java
│   ├── CollegeDto.java
│   ├── BookDto.java
│   ├── LoanDto.java
│   ├── StudentDto.java
│   ├── LibrarianDto.java
│   └── DashboardStatsDto.java
└── exception/
    ├── ResourceNotFoundException.java
    ├── UnauthorizedCollegeAccessException.java
    ├── BadRequestException.java
    └── GlobalExceptionHandler.java
```

---

## 5. USER ROLES & PERMISSIONS

### 1. Student (`ROLE_STUDENT`)
- **Permissions:** Search books, view book details & available copies, view personal borrowing profile, active loans, due dates, return history, digital library card & personal barcode.
- **Restrictions:** Can only view books and records of their own college; cannot issue/return books or manage records.
- **Accessible Pages:** `/pages/student-dashboard.html`
- **Accessible APIs:** `/api/student/**`

### 2. Librarian (`ROLE_LIBRARIAN`)
- **Permissions:** Manage catalog (add/edit/archive books), manage physical copies & barcodes, barcode lookup for students & book copies, issue books, return books, view active loans, monitor overdue books, college transaction history.
- **Restrictions:** Strict isolation to their assigned college; cannot access college admin settings or other colleges.
- **Accessible Pages:** `/pages/librarian-dashboard.html`
- **Accessible APIs:** `/api/librarian/**`

### 3. College Admin (`ROLE_COLLEGE_ADMIN`)
- **Permissions:** View college dashboard, manage students (activate/suspend), manage librarians (add/remove), view full book inventory and copies, view active & overdue loans, view college reports & circulation audit.
- **Restrictions:** Strict isolation to their assigned college; cannot alter platform-level colleges or access other colleges.
- **Accessible Pages:** `/pages/college-admin-dashboard.html`
- **Accessible APIs:** `/api/college-admin/**`

### 4. Super Admin (`ROLE_SUPER_ADMIN`)
- **Permissions:** Platform administrator. View all colleges, review and approve/reject college registration requests, toggle college active status, platform overview statistics.
- **Restrictions:** Platform governance only.
- **Accessible Pages:** `/pages/super-admin-dashboard.html`
- **Accessible APIs:** `/api/super-admin/**`

---

## 6. DATABASE DESIGN
- **Colleges:** `colleges` (id, name, code, official_email, website, contact_number, status, created_at, updated_at)
- **Registration Requests:** `college_registration_requests` (id, college_name, official_email, college_website, requester_name, requester_role, contact_number, status, rejection_reason, requested_at, reviewed_at)
- **Users:** `users` (id, username, password, full_name, role, college_id, active, created_at)
- **Students:** `students` (id, user_id, college_id, student_id_number, student_barcode, department, year_of_study, phone, max_books_allowed)
- **Librarians:** `librarians` (id, user_id, college_id, employee_id, phone)
- **College Admins:** `college_admins` (id, user_id, college_id, designation, phone)
- **Books:** `books` (id, college_id, title, author, isbn, publisher, category, description, edition, archived, created_at)
- **Book Copies:** `book_copies` (id, book_id, college_id, copy_number, barcode, status, rack_location, created_at)
- **Loans / Transactions:** `loans` (id, college_id, student_id, book_copy_id, book_id, issued_by_librarian_id, issue_date, due_date, return_date, status, remarks, created_at)

---

## 7. UI/UX REDESIGN & HOMEPAGE ENHANCEMENTS
- **Pristine Public Landing Page:**
  - Removed all academic project / mini-project wording from public screens.
  - Eliminated automatic logged-in demo user display on the homepage.
  - Replaced with a clean SaaS/platform hero ("A smarter way to manage your college library.") and custom SVG academic library illustration.
  - 6 Platform Feature Cards: Easy Book Search, Barcode-Based Circulation, Student Book Tracking, Librarian Management, Multi-College Support, Library Statistics.
  - 3-step "How It Works" workflow (Find a Book -> Borrow with Barcode -> Track & Return).
  - Directory of affiliated institutions fetching live from `/api/colleges/public`.
  - Clean modals for unified Sign In (with unobtrusive test credential selector for evaluation), Student Registration, and Institution Affiliation Requests.
- **UI Redesign Phase 1 (Global Design System):**
  - Theme: Forest Green (`#145A4A`, `#0F3D34`) + Warm Ivory (`#F7F5EF`, `#FFFFFF`, `#EEF5F1`, `#D6DDD9`) + Gold accent (`#B08A4A`).
  - Typography: Inter with high contrast hierarchy and Newsreader for editorial brand titles.
  - Component standardizations: `.app-card`, `.stat-card-modern`, `.table-modern`, `.btn-primary-forest`, `.btn-outline-neutral`, status badges (`.badge-status-*`).
  - Verified across all 4 roles (Student, Librarian, College Admin, Super Admin) with 0 errors.

- **UI Redesign Phase 2 (Student Experience Polish):**
  - Polished `pages/student-dashboard.html` without breaking any existing JavaScript or backend hooks.
  - **Header & Navigation**: Institutional student portal header with status badge, live campus display, quick Sign Out, and mobile hamburger drawer.
  - **Digital Library Pass**: Clean ID card design with student roll, department, high-contrast monospace barcode display, and one-click copy button (`copyBarcode()`).
  - **Standardized Metric Cards**: 4 metric cards (Currently Issued, Total Borrowed, Overdue Books, Max Limit Quota) with hover elevation and theme iconography.
  - **My Books Tab**: Clear table listing of current loans with status badges and illustrated empty state directing to catalog.
  - **Catalog Search Tab**: Prominent search bar with real-time category filtering, Search and Reset actions, clean results table, and detailed Book Modal showing physical shelf copies.
  - **Borrowing History Tab**: Structured audit table tracking returned loans and due dates.
  - **Student Profile Tab**: Two-column layout cleanly separating Institutional Credentials (read-only) and Personal/Academic details with live form save.
  - **Automated Verification**: End-to-end headless browser test suite executed: 100% PASS, 0 console errors, 0 API errors.

- **UI Redesign Phase 3 (Librarian Experience Polish):**
  - Polished `pages/librarian-dashboard.html` without modifying backend or business logic.
  - **Header & Navigation**: Professional operations hub header with responsive hamburger drawer (`#sidebarToggle`), mobile close button (`#sidebarClose`), backdrop overlay (`#sidebarBackdrop`), and distinct Sign Out button.
  - **Operational Metrics**: 6 standardized metric cards (Book Titles, Total Physical Copies, On Shelf Available, Active Circulating Loans, Overdue Alerts, Registered Patrons) with Forest Green + Warm Ivory color harmony.
  - **Issue Book Workflow (3-Step Circulation Station)**:
    - Step 1: Student Barcode or Roll Number input with monospace formatting, one-click sample link, verify student button, and Borrower Details card.
    - Step 2: Physical Book-Copy Barcode input with monospace formatting, one-click sample link, verify copy button, and Book Copy Details card.
    - Step 3: Loan Due Date selector (14-day calculation) and prominent Forest Green submit button (`#issueSubmitBtn`).
    - Optical camera scanner viewport and hardware USB wedge auto-detection badge.
  - **Return Book Workflow (Barcode Check-In Station)**:
    - Physical Book-Copy Barcode input with monospace formatting, inspect loan button, one-click sample link, and Active Loan Verification card.
    - Return remarks / condition input and prominent danger return button (`#returnSubmitBtn`) with darker red border.
  - **Book Management & Physical Copies**:
    - Polished catalog table with availability badges, copies count, and archive actions.
    - Add Book Modal with clean typography and automatic transition to physical copy registration.
    - Manage Copies Modal with inline barcode creation, shelf rack assignment, and "Select for Issue" quick action.
  - **Student Directory**: Student search input, clean patron table, and instant "Issue Book" circulation action (`sendStudentToIssue`).
  - **Active Loans & Overdue**: Table with overdue warning tags, filter toggles ("Overdue Only", "Show All Active"), and quick return trigger.
  - **Transaction Audit Log**: Clean audit trail table tracking borrow/due/return dates and circulation remarks.
  - **Automated Verification**: End-to-end headless browser test suite executed: 100% PASS on full Issue -> Return circulation loop, 0 console errors, 0 API errors.

---

## 8. FEATURE STATUS
- **COMPLETED:**
  - Java 21 & Maven 3.9.6 environment
  - MySQL / MariaDB (Port 3306) database setup & connectivity
  - All 9 JPA Entities with constraints and relationships
  - Spring Security 6 with BCrypt hashing and Stateless JWT Tokens
  - Multi-college backend tenant data isolation (blocking cross-college access with 403 Forbidden)
  - Student module (self-registration, digital barcode card, catalog search, "My Books" active loans, borrowing history)
  - Librarian module (issue book via barcode, return book via barcode, book catalog, physical copy management, student lookup)
  - Barcode system (Optical camera scanner via Html5-QRCode, hardware USB/Bluetooth barcode scanner wedge listener, manual fallback)
  - Issue Book & Return Book workflows with inventory status transitions (AVAILABLE <-> ISSUED)
  - Due dates (14-day calculation) and real-time overdue detection
  - College Admin module (student management, librarian management, full inventory, circulation audit, statistics)
  - Super Admin module (dashboard, college approval/rejection workflow, tenant provisioning)
  - College Registration request submission and review
  - End-to-end automated integration tests verifying all 16 key test steps (100% PASS)
  - Complete modern UI/UX redesign across homepage and all 4 role dashboards
  - Complete documentation (PROJECT.md and README.md)
- **IN PROGRESS:** None (All features completed and verified)
- **PLANNED:** None within current scope.
- **NOT IMPLEMENTED:** Payment gateway, automated SMS/Email gateway (Intentionally excluded as per requirements).

---

## 9. IMPORTANT DECISIONS
- **Backend & Database:** Spring Boot 3.2.5 + Java 21 + Hibernate 6 + MySQL on port 3306.
- **Authentication:** Stateless JWT Token authentication so REST API endpoints can be cleanly tested and consumed by the JavaScript frontend.
- **Dual Deployment Support:** Frontend is organized in clean `/frontend` structure and served seamlessly through Spring Boot static resources at `http://localhost:8080/`.
- **Strict Multi-Tenancy:** College ID is embedded in JWT claims and validated on every secured query and mutation in service layer. Super Admin has global platform-level access.
- **Barcode Reliability:** In addition to optical HTML5 camera scanning, a global keystroke wedge listener captures physical USB/Bluetooth handheld barcode scanners, plus instant manual entry and 1-click test buttons.

---

## 10. KNOWN BUGS
- None. Fixed student dashboard tab switching issue caused by missing Bootstrap 5 `.nav` container class in sidebar navigation; all interactive buttons, modals, and tab flows verified working across all dashboards with automated CDP browser tests.

---

## 11. FUTURE SCOPE
- Online fine calculation with digital payment gateway integration.
- SMS / Email alerts for overdue reminders.
- RFID gate scanner hardware integration.
- Book recommendation engine based on borrowing trends.
