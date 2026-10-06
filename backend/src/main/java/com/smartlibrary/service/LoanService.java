package com.smartlibrary.service;

import com.smartlibrary.dto.LoanDto;
import com.smartlibrary.entity.*;
import com.smartlibrary.exception.BadRequestException;
import com.smartlibrary.exception.ResourceNotFoundException;
import com.smartlibrary.exception.UnauthorizedCollegeAccessException;
import com.smartlibrary.repository.*;
import com.smartlibrary.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookCopyRepository bookCopyRepository;
    private final StudentRepository studentRepository;
    private final LibrarianRepository librarianRepository;

    public LoanService(LoanRepository loanRepository,
                       BookCopyRepository bookCopyRepository,
                       StudentRepository studentRepository,
                       LibrarianRepository librarianRepository) {
        this.loanRepository = loanRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.studentRepository = studentRepository;
        this.librarianRepository = librarianRepository;
    }

    @Transactional
    public LoanDto.LoanResponse issueBook(LoanDto.IssueBookRequest request, UserPrincipal librarianPrincipal) {
        Long collegeId = librarianPrincipal.getCollegeId();

        // 1. Find Student by barcode (or student ID number as fallback)
        Student student = studentRepository.findByCollegeIdAndStudentBarcode(collegeId, request.getStudentBarcode())
                .orElseGet(() -> studentRepository.findByCollegeIdAndStudentIdNumber(collegeId, request.getStudentBarcode())
                        .orElseThrow(() -> new ResourceNotFoundException("Student not found in your college with barcode or ID: " + request.getStudentBarcode())));

        // 2. Validate Student eligibility
        if (!student.getUser().isActive()) {
            throw new BadRequestException("Student account is inactive/suspended");
        }

        long activeLoans = loanRepository.countByStudentIdAndStatus(student.getId(), "ACTIVE");
        if (activeLoans >= student.getMaxBooksAllowed()) {
            throw new BadRequestException("Borrowing limit exceeded: Student already has " + activeLoans + " active book(s) (Maximum allowed: " + student.getMaxBooksAllowed() + ")");
        }

        // Check if student has overdue books
        List<Loan> studentOverdue = loanRepository.findByStudentIdAndStatus(student.getId(), "ACTIVE").stream()
                .filter(l -> l.getDueDate().isBefore(LocalDate.now()))
                .collect(Collectors.toList());
        if (!studentOverdue.isEmpty()) {
            throw new BadRequestException("Issue blocked: Student has " + studentOverdue.size() + " overdue book(s) that must be returned first");
        }

        // 3. Find Book Copy by Barcode
        BookCopy copy = bookCopyRepository.findByBarcode(request.getCopyBarcode())
                .orElseThrow(() -> new ResourceNotFoundException("Book copy not found with barcode: " + request.getCopyBarcode()));

        // 4. Validate Book Copy ownership and status
        if (!copy.getCollege().getId().equals(collegeId)) {
            throw new UnauthorizedCollegeAccessException("Cross-college error: This book copy belongs to another college library");
        }

        if (copy.getBook().isArchived()) {
            throw new BadRequestException("Cannot issue copy: The book is archived");
        }

        if (!"AVAILABLE".equalsIgnoreCase(copy.getStatus())) {
            throw new BadRequestException("Book copy is not available for issue. Current status: " + copy.getStatus());
        }

        // 5. Find issuing Librarian
        Librarian librarian = librarianRepository.findByUserId(librarianPrincipal.getId()).orElse(null);

        // 6. Set issue and due dates
        LocalDate issueDate = LocalDate.now();
        LocalDate dueDate = request.getDueDate() != null ? request.getDueDate() : issueDate.plusDays(14);
        if (dueDate.isBefore(issueDate)) {
            throw new BadRequestException("Due date cannot be before issue date");
        }

        // 7. Create Loan
        Loan loan = new Loan(
                student.getCollege(),
                student,
                copy.getBook(),
                copy,
                librarian,
                issueDate,
                dueDate
        );

        // 8. Update Copy Status
        copy.setStatus("ISSUED");
        bookCopyRepository.save(copy);

        Loan savedLoan = loanRepository.save(loan);
        return mapToLoanResponse(savedLoan);
    }

    @Transactional
    public LoanDto.LoanResponse returnBook(LoanDto.ReturnBookRequest request, UserPrincipal librarianPrincipal) {
        Long collegeId = librarianPrincipal.getCollegeId();

        // 1. Find Book Copy by barcode
        BookCopy copy = bookCopyRepository.findByBarcode(request.getCopyBarcode())
                .orElseThrow(() -> new ResourceNotFoundException("Book copy not found with barcode: " + request.getCopyBarcode()));

        if (!copy.getCollege().getId().equals(collegeId)) {
            throw new UnauthorizedCollegeAccessException("Cross-college error: This book copy belongs to another college library");
        }

        // 2. Find active loan for this copy
        Loan loan = loanRepository.findFirstByBookCopyIdAndStatus(copy.getId(), "ACTIVE")
                .orElseThrow(() -> new BadRequestException("No active borrowing record found for book copy barcode: " + request.getCopyBarcode() + " (Status is " + copy.getStatus() + ")"));

        // 3. Update Loan
        loan.setReturnDate(LocalDate.now());
        loan.setStatus("RETURNED");
        if (request.getRemarks() != null && !request.getRemarks().trim().isEmpty()) {
            loan.setRemarks(request.getRemarks());
        }

        // 4. Update Book Copy Status
        copy.setStatus("AVAILABLE");
        bookCopyRepository.save(copy);

        Loan updatedLoan = loanRepository.save(loan);
        return mapToLoanResponse(updatedLoan);
    }

    public List<LoanDto.LoanResponse> getActiveLoansByCollege(Long collegeId) {
        return loanRepository.findByCollegeIdAndStatusOrderByIssueDateDesc(collegeId, "ACTIVE").stream()
                .map(this::mapToLoanResponse)
                .collect(Collectors.toList());
    }

    public List<LoanDto.LoanResponse> getOverdueLoansByCollege(Long collegeId) {
        return loanRepository.findOverdueLoans(collegeId, LocalDate.now()).stream()
                .map(this::mapToLoanResponse)
                .collect(Collectors.toList());
    }

    public List<LoanDto.LoanResponse> getAllLoansByCollege(Long collegeId) {
        return loanRepository.findByCollegeIdOrderByIssueDateDesc(collegeId).stream()
                .map(this::mapToLoanResponse)
                .collect(Collectors.toList());
    }

    public List<LoanDto.LoanResponse> getStudentLoans(Long studentId) {
        return loanRepository.findByStudentIdOrderByIssueDateDesc(studentId).stream()
                .map(this::mapToLoanResponse)
                .collect(Collectors.toList());
    }

    public List<LoanDto.LoanResponse> getStudentActiveLoans(Long studentId) {
        return loanRepository.findByStudentIdAndStatus(studentId, "ACTIVE").stream()
                .map(this::mapToLoanResponse)
                .collect(Collectors.toList());
    }

    private LoanDto.LoanResponse mapToLoanResponse(Loan loan) {
        LoanDto.LoanResponse dto = new LoanDto.LoanResponse();
        dto.setId(loan.getId());
        dto.setCollegeId(loan.getCollege().getId());
        dto.setStudentId(loan.getStudent().getId());
        dto.setStudentName(loan.getStudent().getUser().getFullName());
        dto.setStudentIdNumber(loan.getStudent().getStudentIdNumber());
        dto.setStudentBarcode(loan.getStudent().getStudentBarcode());
        dto.setBookId(loan.getBook().getId());
        dto.setBookTitle(loan.getBook().getTitle());
        dto.setBookAuthor(loan.getBook().getAuthor());
        dto.setCopyId(loan.getBookCopy().getId());
        dto.setCopyBarcode(loan.getBookCopy().getBarcode());
        dto.setCopyNumber(loan.getBookCopy().getCopyNumber());
        dto.setIssuedByLibrarian(loan.getIssuedBy() != null ? loan.getIssuedBy().getUser().getFullName() : "Staff");
        dto.setIssueDate(loan.getIssueDate());
        dto.setDueDate(loan.getDueDate());
        dto.setReturnDate(loan.getReturnDate());
        dto.setStatus(loan.getStatus());
        dto.setRemarks(loan.getRemarks());
        dto.setCreatedAt(loan.getCreatedAt());

        boolean isOverdue = "ACTIVE".equalsIgnoreCase(loan.getStatus()) && loan.getDueDate().isBefore(LocalDate.now());
        dto.setOverdue(isOverdue);
        if (isOverdue) {
            dto.setStatus("OVERDUE");
        }

        return dto;
    }
}
