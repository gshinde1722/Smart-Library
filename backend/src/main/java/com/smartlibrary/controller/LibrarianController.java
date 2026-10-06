package com.smartlibrary.controller;

import com.smartlibrary.dto.*;
import com.smartlibrary.security.UserPrincipal;
import com.smartlibrary.service.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/librarian")
@PreAuthorize("hasAnyRole('LIBRARIAN', 'COLLEGE_ADMIN')")
public class LibrarianController {

    private final AuthService authService;
    private final DashboardService dashboardService;
    private final BookService bookService;
    private final LoanService loanService;
    private final StudentService studentService;

    public LibrarianController(AuthService authService,
                               DashboardService dashboardService,
                               BookService bookService,
                               LoanService loanService,
                               StudentService studentService) {
        this.authService = authService;
        this.dashboardService = dashboardService;
        this.bookService = bookService;
        this.loanService = loanService;
        this.studentService = studentService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStatsDto.LibrarianDashboardDto>> getDashboard() {
        UserPrincipal user = authService.getCurrentUser();
        DashboardStatsDto.LibrarianDashboardDto stats = dashboardService.getLibrarianDashboard(user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Librarian dashboard stats retrieved", stats));
    }

    // Books & Physical Copies
    @GetMapping("/books")
    public ResponseEntity<ApiResponse<List<BookDto.BookResponse>>> getBooks() {
        UserPrincipal user = authService.getCurrentUser();
        List<BookDto.BookResponse> books = bookService.getBooksByCollege(user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Books retrieved", books));
    }

    @PostMapping("/books")
    public ResponseEntity<ApiResponse<BookDto.BookResponse>> addBook(
            @Valid @RequestBody BookDto.BookCreateRequest request) {
        UserPrincipal user = authService.getCurrentUser();
        BookDto.BookResponse book = bookService.addBook(request, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Book added to catalog successfully", book));
    }

    @PutMapping("/books/{id}")
    public ResponseEntity<ApiResponse<BookDto.BookResponse>> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookDto.BookCreateRequest request) {
        UserPrincipal user = authService.getCurrentUser();
        BookDto.BookResponse book = bookService.updateBook(id, request, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Book updated successfully", book));
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<ApiResponse<Void>> archiveBook(@PathVariable Long id) {
        UserPrincipal user = authService.getCurrentUser();
        bookService.archiveBook(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Book archived successfully"));
    }

    @PostMapping("/books/{id}/copies")
    public ResponseEntity<ApiResponse<BookDto.BookCopyResponse>> addCopy(
            @PathVariable Long id,
            @RequestBody BookDto.BookCopyCreateRequest request) {
        UserPrincipal user = authService.getCurrentUser();
        BookDto.BookCopyResponse copy = bookService.addPhysicalCopy(id, request, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Physical book copy added successfully", copy));
    }

    @GetMapping("/books/{id}/copies")
    public ResponseEntity<ApiResponse<List<BookDto.BookCopyResponse>>> getCopies(@PathVariable Long id) {
        UserPrincipal user = authService.getCurrentUser();
        List<BookDto.BookCopyResponse> copies = bookService.getCopiesByBook(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Book copies retrieved", copies));
    }

    // Barcode Lookup APIs
    @GetMapping("/copies/barcode/{barcode}")
    public ResponseEntity<ApiResponse<BookDto.BookCopyResponse>> getCopyByBarcode(@PathVariable String barcode) {
        UserPrincipal user = authService.getCurrentUser();
        BookDto.BookCopyResponse copy = bookService.getCopyByBarcode(barcode, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Book copy found", copy));
    }

    @GetMapping("/students/barcode/{barcode}")
    public ResponseEntity<ApiResponse<StudentDto.StudentResponse>> getStudentByBarcode(@PathVariable String barcode) {
        UserPrincipal user = authService.getCurrentUser();
        StudentDto.StudentResponse student = studentService.getStudentByBarcode(barcode, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Student found", student));
    }

    @GetMapping("/students")
    public ResponseEntity<ApiResponse<List<StudentDto.StudentResponse>>> searchStudents(
            @RequestParam(required = false) String search) {
        UserPrincipal user = authService.getCurrentUser();
        List<StudentDto.StudentResponse> students = studentService.searchStudentsInCollege(user.getCollegeId(), search);
        return ResponseEntity.ok(ApiResponse.ok("Students retrieved", students));
    }

    // Issue & Return Operations
    @PostMapping("/loans/issue")
    public ResponseEntity<ApiResponse<LoanDto.LoanResponse>> issueBook(
            @Valid @RequestBody LoanDto.IssueBookRequest request) {
        UserPrincipal user = authService.getCurrentUser();
        LoanDto.LoanResponse loan = loanService.issueBook(request, user);
        return ResponseEntity.ok(ApiResponse.ok("Book issued successfully to student " + loan.getStudentName(), loan));
    }

    @PostMapping("/loans/return")
    public ResponseEntity<ApiResponse<LoanDto.LoanResponse>> returnBook(
            @Valid @RequestBody LoanDto.ReturnBookRequest request) {
        UserPrincipal user = authService.getCurrentUser();
        LoanDto.LoanResponse loan = loanService.returnBook(request, user);
        return ResponseEntity.ok(ApiResponse.ok("Book returned successfully. Copy status is now AVAILABLE.", loan));
    }

    @GetMapping("/loans/active")
    public ResponseEntity<ApiResponse<List<LoanDto.LoanResponse>>> getActiveLoans() {
        UserPrincipal user = authService.getCurrentUser();
        List<LoanDto.LoanResponse> loans = loanService.getActiveLoansByCollege(user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Active loans retrieved", loans));
    }

    @GetMapping("/loans/overdue")
    public ResponseEntity<ApiResponse<List<LoanDto.LoanResponse>>> getOverdueLoans() {
        UserPrincipal user = authService.getCurrentUser();
        List<LoanDto.LoanResponse> loans = loanService.getOverdueLoansByCollege(user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Overdue loans retrieved", loans));
    }

    @GetMapping("/loans/history")
    public ResponseEntity<ApiResponse<List<LoanDto.LoanResponse>>> getLoanHistory() {
        UserPrincipal user = authService.getCurrentUser();
        List<LoanDto.LoanResponse> loans = loanService.getAllLoansByCollege(user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Loan history retrieved", loans));
    }
}
