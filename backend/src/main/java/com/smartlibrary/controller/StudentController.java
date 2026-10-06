package com.smartlibrary.controller;

import com.smartlibrary.dto.*;
import com.smartlibrary.entity.Student;
import com.smartlibrary.security.UserPrincipal;
import com.smartlibrary.service.AuthService;
import com.smartlibrary.service.BookService;
import com.smartlibrary.service.DashboardService;
import com.smartlibrary.service.LoanService;
import com.smartlibrary.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {

    private final AuthService authService;
    private final DashboardService dashboardService;
    private final StudentService studentService;
    private final BookService bookService;
    private final LoanService loanService;

    public StudentController(AuthService authService,
                             DashboardService dashboardService,
                             StudentService studentService,
                             BookService bookService,
                             LoanService loanService) {
        this.authService = authService;
        this.dashboardService = dashboardService;
        this.studentService = studentService;
        this.bookService = bookService;
        this.loanService = loanService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStatsDto.StudentDashboardDto>> getDashboard() {
        UserPrincipal user = authService.getCurrentUser();
        DashboardStatsDto.StudentDashboardDto stats = dashboardService.getStudentDashboard(user.getId());
        return ResponseEntity.ok(ApiResponse.ok("Student dashboard stats retrieved", stats));
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<StudentDto.StudentResponse>> getProfile() {
        UserPrincipal user = authService.getCurrentUser();
        StudentDto.StudentResponse profile = studentService.getStudentProfile(user.getId());
        return ResponseEntity.ok(ApiResponse.ok("Profile retrieved", profile));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<StudentDto.StudentResponse>> updateProfile(
            @Valid @RequestBody StudentDto.StudentUpdateRequest request) {
        UserPrincipal user = authService.getCurrentUser();
        StudentDto.StudentResponse updated = studentService.updateStudentProfile(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.ok("Profile updated successfully", updated));
    }

    @GetMapping("/books")
    public ResponseEntity<ApiResponse<List<BookDto.BookResponse>>> searchBooks(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        UserPrincipal user = authService.getCurrentUser();
        List<BookDto.BookResponse> books = bookService.searchBooks(user.getCollegeId(), category, keyword);
        return ResponseEntity.ok(ApiResponse.ok("Books catalog retrieved", books));
    }

    @GetMapping("/books/{id}")
    public ResponseEntity<ApiResponse<BookDto.BookResponse>> getBookDetails(@PathVariable Long id) {
        UserPrincipal user = authService.getCurrentUser();
        BookDto.BookResponse book = bookService.getBookById(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Book details retrieved", book));
    }

    @GetMapping("/books/{id}/copies")
    public ResponseEntity<ApiResponse<List<BookDto.BookCopyResponse>>> getBookCopies(@PathVariable Long id) {
        UserPrincipal user = authService.getCurrentUser();
        List<BookDto.BookCopyResponse> copies = bookService.getCopiesByBook(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Book copies retrieved", copies));
    }

    @GetMapping("/loans/active")
    public ResponseEntity<ApiResponse<List<LoanDto.LoanResponse>>> getCurrentlyIssuedBooks() {
        UserPrincipal user = authService.getCurrentUser();
        Student student = studentService.getStudentEntityByUserId(user.getId());
        List<LoanDto.LoanResponse> activeLoans = loanService.getStudentActiveLoans(student.getId());
        return ResponseEntity.ok(ApiResponse.ok("Currently issued books retrieved", activeLoans));
    }

    @GetMapping("/loans/history")
    public ResponseEntity<ApiResponse<List<LoanDto.LoanResponse>>> getBorrowingHistory() {
        UserPrincipal user = authService.getCurrentUser();
        Student student = studentService.getStudentEntityByUserId(user.getId());
        List<LoanDto.LoanResponse> loans = loanService.getStudentLoans(student.getId());
        return ResponseEntity.ok(ApiResponse.ok("Borrowing history retrieved", loans));
    }
}
