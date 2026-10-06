package com.smartlibrary.repository;

import com.smartlibrary.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    Optional<Loan> findFirstByBookCopyIdAndStatus(Long bookCopyId, String status);
    Optional<Loan> findFirstByBookCopyBarcodeAndStatus(String barcode, String status);

    List<Loan> findByStudentIdOrderByIssueDateDesc(Long studentId);
    List<Loan> findByStudentIdAndStatus(Long studentId, String status);

    List<Loan> findByCollegeIdOrderByIssueDateDesc(Long collegeId);
    List<Loan> findByCollegeIdAndStatusOrderByIssueDateDesc(Long collegeId, String status);

    long countByStudentIdAndStatus(Long studentId, String status);
    long countByCollegeIdAndStatus(Long collegeId, String status);
    long countByCollegeId(Long collegeId);

    @Query("SELECT l FROM Loan l WHERE l.college.id = :collegeId AND l.status = 'ACTIVE' AND l.dueDate < :today")
    List<Loan> findOverdueLoans(@Param("collegeId") Long collegeId, @Param("today") LocalDate today);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.college.id = :collegeId AND l.status = 'ACTIVE' AND l.dueDate < :today")
    long countOverdueLoans(@Param("collegeId") Long collegeId, @Param("today") LocalDate today);
}
