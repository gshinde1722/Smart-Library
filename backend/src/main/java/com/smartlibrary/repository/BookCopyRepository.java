package com.smartlibrary.repository;

import com.smartlibrary.entity.BookCopy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {
    Optional<BookCopy> findByBarcode(String barcode);
    Optional<BookCopy> findByCollegeIdAndBarcode(Long collegeId, String barcode);
    List<BookCopy> findByBookId(Long bookId);
    List<BookCopy> findByCollegeId(Long collegeId);
    List<BookCopy> findByCollegeIdAndStatus(Long collegeId, String status);
    long countByCollegeId(Long collegeId);
    long countByCollegeIdAndStatus(Long collegeId, String status);
    long countByBookIdAndStatus(Long bookId, String status);
    long countByBookId(Long bookId);
    boolean existsByBarcode(String barcode);
}
