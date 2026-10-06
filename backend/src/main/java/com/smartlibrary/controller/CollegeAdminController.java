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
@RequestMapping("/api/college-admin")
@PreAuthorize("hasRole('COLLEGE_ADMIN')")
public class CollegeAdminController {

    private final AuthService authService;
    private final DashboardService dashboardService;
    private final StudentService studentService;
    private final LibrarianService librarianService;
    private final BookService bookService;
    private final LoanService loanService;

    public CollegeAdminController(AuthService authService,
                                  DashboardService dashboardService,
                                  StudentService studentService,
                                  LibrarianService librarianService,
                                  BookService bookService,
                                  LoanService loanService) {
        this.authService = authService;
        this.dashboardService = dashboardService;
        this.studentService = studentService;
        this.librarianService = librarianService;
        this.bookService = bookService;
        this.loanService = loanService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStatsDto.CollegeAdminDashboardDto>> getDashboard() {
        UserPrincipal user = authService.getCurrentUser();
        DashboardStatsDto.CollegeAdminDashboardDto stats = dashboardService.getCollegeAdminDashboard(user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("College dashboard stats retrieved", stats));
    }

    @GetMapping("/students")
    public ResponseEntity<ApiResponse<List<StudentDto.StudentResponse>>> getStudents(
            @RequestParam(required = false) String search) {
        UserPrincipal user = authService.getCurrentUser();
        List<StudentDto.StudentResponse> students = studentService.searchStudentsInCollege(user.getCollegeId(), search);
        return ResponseEntity.ok(ApiResponse.ok("Students retrieved", students));
    }

    @PatchMapping("/students/{id}/toggle-status")
    public ResponseEntity<ApiResponse<Void>> toggleStudentStatus(@PathVariable Long id) {
        UserPrincipal user = authService.getCurrentUser();
        studentService.toggleStudentStatus(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Student status updated successfully"));
    }

    @GetMapping("/librarians")
    public ResponseEntity<ApiResponse<List<LibrarianDto.LibrarianResponse>>> getLibrarians() {
        UserPrincipal user = authService.getCurrentUser();
        List<LibrarianDto.LibrarianResponse> librarians = librarianService.getLibrariansByCollege(user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Librarians retrieved", librarians));
    }

    @PostMapping("/librarians")
    public ResponseEntity<ApiResponse<LibrarianDto.LibrarianResponse>> createLibrarian(
            @Valid @RequestBody LibrarianDto.LibrarianCreateRequest request) {
        UserPrincipal user = authService.getCurrentUser();
        LibrarianDto.LibrarianResponse created = librarianService.createLibrarian(request, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Librarian account created successfully", created));
    }

    @DeleteMapping("/librarians/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLibrarian(@PathVariable Long id) {
        UserPrincipal user = authService.getCurrentUser();
        librarianService.deleteLibrarian(id, user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("Librarian deleted successfully"));
    }

    @GetMapping("/books")
    public ResponseEntity<ApiResponse<List<BookDto.BookResponse>>> getBooks() {
        UserPrincipal user = authService.getCurrentUser();
        List<BookDto.BookResponse> books = bookService.getBooksByCollege(user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("College books retrieved", books));
    }

    @GetMapping("/copies")
    public ResponseEntity<ApiResponse<List<BookDto.BookCopyResponse>>> getAllCopies() {
        UserPrincipal user = authService.getCurrentUser();
        List<BookDto.BookCopyResponse> copies = bookService.getAllCopiesInCollege(user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("College physical copies retrieved", copies));
    }

    @GetMapping("/loans")
    public ResponseEntity<ApiResponse<List<LoanDto.LoanResponse>>> getAllLoans() {
        UserPrincipal user = authService.getCurrentUser();
        List<LoanDto.LoanResponse> loans = loanService.getAllLoansByCollege(user.getCollegeId());
        return ResponseEntity.ok(ApiResponse.ok("College loan transactions retrieved", loans));
    }
}
