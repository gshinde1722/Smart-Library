package com.smartlibrary.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class LoanDto {

    public static class IssueBookRequest {
        @NotBlank(message = "Student barcode or ID is required")
        private String studentBarcode;

        @NotBlank(message = "Book copy barcode is required")
        private String copyBarcode;

        private LocalDate dueDate; // Optional, default is +14 days

        public String getStudentBarcode() {
            return studentBarcode;
        }

        public void setStudentBarcode(String studentBarcode) {
            this.studentBarcode = studentBarcode;
        }

        public String getCopyBarcode() {
            return copyBarcode;
        }

        public void setCopyBarcode(String copyBarcode) {
            this.copyBarcode = copyBarcode;
        }

        public LocalDate getDueDate() {
            return dueDate;
        }

        public void setDueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
        }
    }

    public static class ReturnBookRequest {
        @NotBlank(message = "Book copy barcode is required")
        private String copyBarcode;

        private String remarks;

        public String getCopyBarcode() {
            return copyBarcode;
        }

        public void setCopyBarcode(String copyBarcode) {
            this.copyBarcode = copyBarcode;
        }

        public String getRemarks() {
            return remarks;
        }

        public void setRemarks(String remarks) {
            this.remarks = remarks;
        }
    }

    public static class LoanResponse {
        private Long id;
        private Long collegeId;
        private Long studentId;
        private String studentName;
        private String studentIdNumber;
        private String studentBarcode;
        private Long bookId;
        private String bookTitle;
        private String bookAuthor;
        private Long copyId;
        private String copyBarcode;
        private String copyNumber;
        private String issuedByLibrarian;
        private LocalDate issueDate;
        private LocalDate dueDate;
        private LocalDate returnDate;
        private String status; // ACTIVE, RETURNED, OVERDUE
        private String remarks;
        private boolean overdue;
        private LocalDateTime createdAt;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getCollegeId() {
            return collegeId;
        }

        public void setCollegeId(Long collegeId) {
            this.collegeId = collegeId;
        }

        public Long getStudentId() {
            return studentId;
        }

        public void setStudentId(Long studentId) {
            this.studentId = studentId;
        }

        public String getStudentName() {
            return studentName;
        }

        public void setStudentName(String studentName) {
            this.studentName = studentName;
        }

        public String getStudentIdNumber() {
            return studentIdNumber;
        }

        public void setStudentIdNumber(String studentIdNumber) {
            this.studentIdNumber = studentIdNumber;
        }

        public String getStudentBarcode() {
            return studentBarcode;
        }

        public void setStudentBarcode(String studentBarcode) {
            this.studentBarcode = studentBarcode;
        }

        public Long getBookId() {
            return bookId;
        }

        public void setBookId(Long bookId) {
            this.bookId = bookId;
        }

        public String getBookTitle() {
            return bookTitle;
        }

        public void setBookTitle(String bookTitle) {
            this.bookTitle = bookTitle;
        }

        public String getBookAuthor() {
            return bookAuthor;
        }

        public void setBookAuthor(String bookAuthor) {
            this.bookAuthor = bookAuthor;
        }

        public Long getCopyId() {
            return copyId;
        }

        public void setCopyId(Long copyId) {
            this.copyId = copyId;
        }

        public String getCopyBarcode() {
            return copyBarcode;
        }

        public void setCopyBarcode(String copyBarcode) {
            this.copyBarcode = copyBarcode;
        }

        public String getCopyNumber() {
            return copyNumber;
        }

        public void setCopyNumber(String copyNumber) {
            this.copyNumber = copyNumber;
        }

        public String getIssuedByLibrarian() {
            return issuedByLibrarian;
        }

        public void setIssuedByLibrarian(String issuedByLibrarian) {
            this.issuedByLibrarian = issuedByLibrarian;
        }

        public LocalDate getIssueDate() {
            return issueDate;
        }

        public void setIssueDate(LocalDate issueDate) {
            this.issueDate = issueDate;
        }

        public LocalDate getDueDate() {
            return dueDate;
        }

        public void setDueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
        }

        public LocalDate getReturnDate() {
            return returnDate;
        }

        public void setReturnDate(LocalDate returnDate) {
            this.returnDate = returnDate;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getRemarks() {
            return remarks;
        }

        public void setRemarks(String remarks) {
            this.remarks = remarks;
        }

        public boolean isOverdue() {
            return overdue;
        }

        public void setOverdue(boolean overdue) {
            this.overdue = overdue;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }
    }
}
