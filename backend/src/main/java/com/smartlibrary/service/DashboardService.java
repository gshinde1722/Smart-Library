package com.smartlibrary.service;

import com.smartlibrary.dto.DashboardStatsDto;
import com.smartlibrary.entity.Student;
import com.smartlibrary.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class DashboardService {

    private final CollegeRepository collegeRepository;
    private final CollegeRegistrationRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final LibrarianRepository librarianRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final LoanRepository loanRepository;

    public DashboardService(CollegeRepository collegeRepository,
                            CollegeRegistrationRequestRepository requestRepository,
                            UserRepository userRepository,
                            StudentRepository studentRepository,
                            LibrarianRepository librarianRepository,
                            BookRepository bookRepository,
                            BookCopyRepository bookCopyRepository,
                            LoanRepository loanRepository) {
        this.collegeRepository = collegeRepository;
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.librarianRepository = librarianRepository;
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.loanRepository = loanRepository;
    }

    public DashboardStatsDto.StudentDashboardDto getStudentDashboard(Long userId) {
        Student student = studentRepository.findByUserId(userId).orElse(null);
        DashboardStatsDto.StudentDashboardDto dto = new DashboardStatsDto.StudentDashboardDto();
        if (student != null) {
            long totalBorrowed = loanRepository.findByStudentIdOrderByIssueDateDesc(student.getId()).size();
            long currentlyIssued = loanRepository.countByStudentIdAndStatus(student.getId(), "ACTIVE");
            long overdue = loanRepository.findByStudentIdAndStatus(student.getId(), "ACTIVE").stream()
                    .filter(l -> l.getDueDate().isBefore(LocalDate.now()))
                    .count();

            dto.setTotalBorrowed(totalBorrowed);
            dto.setCurrentlyIssued(currentlyIssued);
            dto.setOverdueBooks(overdue);
            dto.setMaxBooksAllowed(student.getMaxBooksAllowed());
            dto.setStudentBarcode(student.getStudentBarcode());
        }
        return dto;
    }

    public DashboardStatsDto.LibrarianDashboardDto getLibrarianDashboard(Long collegeId) {
        DashboardStatsDto.LibrarianDashboardDto dto = new DashboardStatsDto.LibrarianDashboardDto();
        dto.setTotalBooks(bookRepository.countByCollegeIdAndArchivedFalse(collegeId));
        dto.setTotalCopies(bookCopyRepository.countByCollegeId(collegeId));
        dto.setAvailableCopies(bookCopyRepository.countByCollegeIdAndStatus(collegeId, "AVAILABLE"));
        dto.setIssuedCopies(bookCopyRepository.countByCollegeIdAndStatus(collegeId, "ISSUED"));
        dto.setActiveLoans(loanRepository.countByCollegeIdAndStatus(collegeId, "ACTIVE"));
        dto.setOverdueLoans(loanRepository.countOverdueLoans(collegeId, LocalDate.now()));
        dto.setTotalStudents(studentRepository.countByCollegeId(collegeId));
        return dto;
    }

    public DashboardStatsDto.CollegeAdminDashboardDto getCollegeAdminDashboard(Long collegeId) {
        DashboardStatsDto.CollegeAdminDashboardDto dto = new DashboardStatsDto.CollegeAdminDashboardDto();
        dto.setTotalStudents(studentRepository.countByCollegeId(collegeId));
        dto.setTotalLibrarians(librarianRepository.countByCollegeId(collegeId));
        dto.setTotalBooks(bookRepository.countByCollegeIdAndArchivedFalse(collegeId));
        dto.setTotalCopies(bookCopyRepository.countByCollegeId(collegeId));
        dto.setAvailableCopies(bookCopyRepository.countByCollegeIdAndStatus(collegeId, "AVAILABLE"));
        dto.setIssuedCopies(bookCopyRepository.countByCollegeIdAndStatus(collegeId, "ISSUED"));
        dto.setOverdueLoans(loanRepository.countOverdueLoans(collegeId, LocalDate.now()));
        dto.setTotalLoansHistory(loanRepository.countByCollegeId(collegeId));
        return dto;
    }

    public DashboardStatsDto.SuperAdminDashboardDto getSuperAdminDashboard() {
        DashboardStatsDto.SuperAdminDashboardDto dto = new DashboardStatsDto.SuperAdminDashboardDto();
        long totalColleges = collegeRepository.count();
        long activeColleges = collegeRepository.findAll().stream()
                .filter(c -> "ACTIVE".equalsIgnoreCase(c.getStatus())).count();
        long pendingReq = requestRepository.findByStatusOrderByRequestedAtDesc("PENDING").size();
        long approvedReq = requestRepository.findByStatusOrderByRequestedAtDesc("APPROVED").size();
        long rejectedReq = requestRepository.findByStatusOrderByRequestedAtDesc("REJECTED").size();
        long totalUsers = userRepository.count();

        dto.setTotalColleges(totalColleges);
        dto.setActiveColleges(activeColleges);
        dto.setPendingRequests(pendingReq);
        dto.setApprovedRequests(approvedReq);
        dto.setRejectedRequests(rejectedReq);
        dto.setTotalUsers(totalUsers);
        return dto;
    }
}
