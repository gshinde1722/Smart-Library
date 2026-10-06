package com.smartlibrary.repository;

import com.smartlibrary.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByCollegeIdAndArchivedFalse(Long collegeId);
    List<Book> findByCollegeId(Long collegeId);
    Optional<Book> findByIdAndCollegeId(Long id, Long collegeId);
    long countByCollegeIdAndArchivedFalse(Long collegeId);
    long countByCollegeId(Long collegeId);

    @Query("SELECT b FROM Book b WHERE b.college.id = :collegeId AND b.archived = false AND " +
           "(:category IS NULL OR :category = '' OR LOWER(b.category) = LOWER(:category)) AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.isbn) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.publisher) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Book> searchBooks(@Param("collegeId") Long collegeId, 
                           @Param("category") String category, 
                           @Param("keyword") String keyword);
}
