package com.smartlibrary.service;

import com.smartlibrary.dto.BookDto;
import com.smartlibrary.entity.Book;
import com.smartlibrary.entity.BookCopy;
import com.smartlibrary.entity.College;
import com.smartlibrary.exception.BadRequestException;
import com.smartlibrary.exception.ResourceNotFoundException;
import com.smartlibrary.exception.UnauthorizedCollegeAccessException;
import com.smartlibrary.repository.BookCopyRepository;
import com.smartlibrary.repository.BookRepository;
import com.smartlibrary.repository.CollegeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final CollegeRepository collegeRepository;

    public BookService(BookRepository bookRepository,
                       BookCopyRepository bookCopyRepository,
                       CollegeRepository collegeRepository) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.collegeRepository = collegeRepository;
    }

    @Transactional
    public BookDto.BookResponse addBook(BookDto.BookCreateRequest request, Long collegeId) {
        College college = collegeRepository.findById(collegeId)
                .orElseThrow(() -> new ResourceNotFoundException("College not found with id: " + collegeId));

        Book book = new Book(
                college,
                request.getTitle(),
                request.getAuthor(),
                request.getIsbn(),
                request.getPublisher(),
                request.getCategory(),
                request.getDescription(),
                request.getEdition()
        );
        Book savedBook = bookRepository.save(book);
        return mapToBookResponse(savedBook);
    }

    @Transactional
    public BookDto.BookResponse updateBook(Long bookId, BookDto.BookCreateRequest request, Long collegeId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));

        if (!book.getCollege().getId().equals(collegeId)) {
            throw new UnauthorizedCollegeAccessException("Cross-college access forbidden. Book belongs to another college.");
        }

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPublisher(request.getPublisher());
        book.setCategory(request.getCategory());
        book.setDescription(request.getDescription());
        book.setEdition(request.getEdition());

        return mapToBookResponse(bookRepository.save(book));
    }

    @Transactional
    public void archiveBook(Long bookId, Long collegeId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));

        if (!book.getCollege().getId().equals(collegeId)) {
            throw new UnauthorizedCollegeAccessException("Cross-college access forbidden. Book belongs to another college.");
        }

        book.setArchived(true);
        bookRepository.save(book);
    }

    public BookDto.BookResponse getBookById(Long bookId, Long collegeId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));

        if (collegeId != null && !book.getCollege().getId().equals(collegeId)) {
            throw new UnauthorizedCollegeAccessException("Cross-college access forbidden. Book belongs to another college.");
        }

        return mapToBookResponse(book);
    }

    public List<BookDto.BookResponse> searchBooks(Long collegeId, String category, String keyword) {
        List<Book> books = bookRepository.searchBooks(collegeId, category, keyword);
        return books.stream().map(this::mapToBookResponse).collect(Collectors.toList());
    }

    public List<BookDto.BookResponse> getBooksByCollege(Long collegeId) {
        return bookRepository.findByCollegeIdAndArchivedFalse(collegeId).stream()
                .map(this::mapToBookResponse)
                .collect(Collectors.toList());
    }

    // Physical Book Copies
    @Transactional
    public BookDto.BookCopyResponse addPhysicalCopy(Long bookId, BookDto.BookCopyCreateRequest request, Long collegeId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));

        if (!book.getCollege().getId().equals(collegeId)) {
            throw new UnauthorizedCollegeAccessException("Cross-college access forbidden. Book belongs to another college.");
        }

        long existingCount = bookCopyRepository.countByBookId(bookId);
        String copyNumber = request.getCopyNumber();
        if (copyNumber == null || copyNumber.trim().isEmpty()) {
            copyNumber = "CPY-" + String.format("%03d", existingCount + 1);
        }

        String barcode = request.getBarcode();
        if (barcode == null || barcode.trim().isEmpty()) {
            barcode = "BC-" + book.getCollege().getCode().toUpperCase() + "-" + bookId + "-" + (existingCount + 1);
            while (bookCopyRepository.existsByBarcode(barcode)) {
                barcode = "BC-" + book.getCollege().getCode().toUpperCase() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            }
        } else {
            if (bookCopyRepository.existsByBarcode(barcode)) {
                throw new BadRequestException("Barcode '" + barcode + "' already exists in the system");
            }
        }

        BookCopy copy = new BookCopy(
                book,
                book.getCollege(),
                copyNumber,
                barcode,
                "AVAILABLE",
                request.getRackLocation()
        );

        BookCopy savedCopy = bookCopyRepository.save(copy);
        return mapToCopyResponse(savedCopy);
    }

    public List<BookDto.BookCopyResponse> getCopiesByBook(Long bookId, Long collegeId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));

        if (!book.getCollege().getId().equals(collegeId)) {
            throw new UnauthorizedCollegeAccessException("Cross-college access forbidden.");
        }

        return bookCopyRepository.findByBookId(bookId).stream()
                .map(this::mapToCopyResponse)
                .collect(Collectors.toList());
    }

    public BookDto.BookCopyResponse getCopyByBarcode(String barcode, Long collegeId) {
        BookCopy copy = bookCopyRepository.findByBarcode(barcode)
                .orElseThrow(() -> new ResourceNotFoundException("No book copy found with barcode: " + barcode));

        if (collegeId != null && !copy.getCollege().getId().equals(collegeId)) {
            throw new UnauthorizedCollegeAccessException("Barcode belongs to another college library.");
        }

        return mapToCopyResponse(copy);
    }

    public List<BookDto.BookCopyResponse> getAllCopiesInCollege(Long collegeId) {
        return bookCopyRepository.findByCollegeId(collegeId).stream()
                .map(this::mapToCopyResponse)
                .collect(Collectors.toList());
    }

    private BookDto.BookResponse mapToBookResponse(Book book) {
        BookDto.BookResponse dto = new BookDto.BookResponse();
        dto.setId(book.getId());
        dto.setCollegeId(book.getCollege().getId());
        dto.setCollegeName(book.getCollege().getName());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setIsbn(book.getIsbn());
        dto.setPublisher(book.getPublisher());
        dto.setCategory(book.getCategory());
        dto.setDescription(book.getDescription());
        dto.setEdition(book.getEdition());
        dto.setArchived(book.isArchived());
        dto.setTotalCopies(bookCopyRepository.countByBookId(book.getId()));
        dto.setAvailableCopies(bookCopyRepository.countByBookIdAndStatus(book.getId(), "AVAILABLE"));
        dto.setCreatedAt(book.getCreatedAt());
        return dto;
    }

    private BookDto.BookCopyResponse mapToCopyResponse(BookCopy copy) {
        BookDto.BookCopyResponse dto = new BookDto.BookCopyResponse();
        dto.setId(copy.getId());
        dto.setBookId(copy.getBook().getId());
        dto.setBookTitle(copy.getBook().getTitle());
        dto.setBookAuthor(copy.getBook().getAuthor());
        dto.setCopyNumber(copy.getCopyNumber());
        dto.setBarcode(copy.getBarcode());
        dto.setStatus(copy.getStatus());
        dto.setRackLocation(copy.getRackLocation());
        dto.setCreatedAt(copy.getCreatedAt());
        return dto;
    }
}
