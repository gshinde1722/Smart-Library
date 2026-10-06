package com.smartlibrary.config;

import com.smartlibrary.entity.*;
import com.smartlibrary.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CollegeRepository collegeRepository;
    private final CollegeRegistrationRequestRepository requestRepository;
    private final CollegeAdminRepository collegeAdminRepository;
    private final LibrarianRepository librarianRepository;
    private final StudentRepository studentRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final LoanRepository loanRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           CollegeRepository collegeRepository,
                           CollegeRegistrationRequestRepository requestRepository,
                           CollegeAdminRepository collegeAdminRepository,
                           LibrarianRepository librarianRepository,
                           StudentRepository studentRepository,
                           BookRepository bookRepository,
                           BookCopyRepository bookCopyRepository,
                           LoanRepository loanRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.collegeRepository = collegeRepository;
        this.requestRepository = requestRepository;
        this.collegeAdminRepository = collegeAdminRepository;
        this.librarianRepository = librarianRepository;
        this.studentRepository = studentRepository;
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.loanRepository = loanRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // 1. Initialize Super Admin if not present
        if (!userRepository.existsByUsername("superadmin")) {
            User superAdmin = new User(
                    "superadmin",
                    passwordEncoder.encode("admin123"),
                    "System Super Administrator",
                    "ROLE_SUPER_ADMIN",
                    null
            );
            userRepository.save(superAdmin);
        }

        // 2. Initialize Demo College (Apex Institute of Technology) if not present
        College apexCollege = collegeRepository.findByCode("APEX").orElse(null);
        if (apexCollege == null) {
            apexCollege = new College(
                    "Apex Institute of Technology",
                    "APEX",
                    "contact@apex.edu",
                    "https://www.apex.edu",
                    "+91 9876543210"
            );
            apexCollege = collegeRepository.save(apexCollege);
        }

        // 3. College Admin for Apex
        if (!userRepository.existsByUsername("admin.apex")) {
            User adminUser = new User(
                    "admin.apex",
                    passwordEncoder.encode("admin123"),
                    "Dr. Rajesh Sharma (Dean)",
                    "ROLE_COLLEGE_ADMIN",
                    apexCollege
            );
            adminUser = userRepository.save(adminUser);

            CollegeAdmin admin = new CollegeAdmin(adminUser, apexCollege, "Dean of Academics", "+91 9876500001");
            collegeAdminRepository.save(admin);
        }

        // 4. Librarian for Apex
        Librarian librarian = null;
        if (!userRepository.existsByUsername("librarian.apex")) {
            User libUser = new User(
                    "librarian.apex",
                    passwordEncoder.encode("lib123"),
                    "Sunita Patil (Chief Librarian)",
                    "ROLE_LIBRARIAN",
                    apexCollege
            );
            libUser = userRepository.save(libUser);

            librarian = new Librarian(libUser, apexCollege, "LIB-APEX-01", "+91 9876500002");
            librarian = librarianRepository.save(librarian);
        } else {
            librarian = librarianRepository.findByUserId(userRepository.findByUsername("librarian.apex").get().getId()).orElse(null);
        }

        // 5. Student for Apex
        Student student = null;
        if (!userRepository.existsByUsername("student.apex")) {
            User stuUser = new User(
                    "student.apex",
                    passwordEncoder.encode("stu123"),
                    "Aarav Verma",
                    "ROLE_STUDENT",
                    apexCollege
            );
            stuUser = userRepository.save(stuUser);

            student = new Student(
                    stuUser,
                    apexCollege,
                    "STU-APEX-001",
                    "STU-APEX-1001",
                    "Computer Science & Engineering",
                    "3rd Year",
                    "+91 9876500003"
            );
            student = studentRepository.save(student);
        } else {
            student = studentRepository.findByUserId(userRepository.findByUsername("student.apex").get().getId()).orElse(null);
        }

        // 6. Demo Books and Copies
        if (bookRepository.findByCollegeId(apexCollege.getId()).isEmpty()) {
            Book book1 = new Book(
                    apexCollege,
                    "Introduction to Algorithms (CLRS)",
                    "Thomas H. Cormen, Charles E. Leiserson",
                    "978-0262033848",
                    "MIT Press",
                    "Computer Science",
                    "Comprehensive introduction to the modern study of computer algorithms.",
                    "3rd Edition"
            );
            book1 = bookRepository.save(book1);

            BookCopy copy1_1 = new BookCopy(book1, apexCollege, "CPY-001", "BC-APEX-101-1", "AVAILABLE", "Rack CS-01");
            BookCopy copy1_2 = new BookCopy(book1, apexCollege, "CPY-002", "BC-APEX-101-2", "AVAILABLE", "Rack CS-01");
            BookCopy copy1_3 = new BookCopy(book1, apexCollege, "CPY-003", "BC-APEX-101-3", "AVAILABLE", "Rack CS-01");
            bookCopyRepository.save(copy1_1);
            bookCopyRepository.save(copy1_2);
            bookCopyRepository.save(copy1_3);

            Book book2 = new Book(
                    apexCollege,
                    "Database System Concepts",
                    "Abraham Silberschatz, Henry F. Korth",
                    "978-0078022159",
                    "McGraw-Hill",
                    "Database Systems",
                    "The premier textbook on database design, relational engines, and query transactions.",
                    "7th Edition"
            );
            book2 = bookRepository.save(book2);

            BookCopy copy2_1 = new BookCopy(book2, apexCollege, "CPY-001", "BC-APEX-102-1", "AVAILABLE", "Rack DB-02");
            BookCopy copy2_2 = new BookCopy(book2, apexCollege, "CPY-002", "BC-APEX-102-2", "AVAILABLE", "Rack DB-02");
            bookCopyRepository.save(copy2_1);
            bookCopyRepository.save(copy2_2);

            Book book3 = new Book(
                    apexCollege,
                    "Operating System Concepts",
                    "Abraham Silberschatz, Peter B. Galvin",
                    "978-1118063330",
                    "Wiley",
                    "Operating Systems",
                    "Classic dinosaur book covering fundamental concepts of contemporary operating systems.",
                    "10th Edition"
            );
            book3 = bookRepository.save(book3);

            BookCopy copy3_1 = new BookCopy(book3, apexCollege, "CPY-001", "BC-APEX-103-1", "AVAILABLE", "Rack OS-03");
            bookCopyRepository.save(copy3_1);

            // Create 1 initial active loan to demonstrate loan tracking
            if (student != null && librarian != null) {
                copy1_1.setStatus("ISSUED");
                bookCopyRepository.save(copy1_1);

                Loan sampleLoan = new Loan(
                        apexCollege,
                        student,
                        book1,
                        copy1_1,
                        librarian,
                        LocalDate.now().minusDays(3),
                        LocalDate.now().plusDays(11)
                );
                loanRepository.save(sampleLoan);
            }
        }

        // 7. Seed sample pending college registration request
        if (requestRepository.findAll().isEmpty()) {
            CollegeRegistrationRequest req = new CollegeRegistrationRequest();
            req.setCollegeName("Metropolitan Institute of Technology");
            req.setOfficialEmail("registrar@metroengg.edu");
            req.setCollegeWebsite("https://www.metroengg.edu");
            req.setRequesterName("Prof. Ananya Sen");
            req.setRequesterRole("Principal / Academic Director");
            req.setContactNumber("+91 9822334455");
            req.setStatus("PENDING");
            requestRepository.save(req);
        }
    }
}
