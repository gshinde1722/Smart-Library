package com.smartlibrary.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "book_copies", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"barcode"})
})
public class BookCopy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "college_id", nullable = false)
    private College college;

    @Column(name = "copy_number", nullable = false, length = 50)
    private String copyNumber;

    @Column(nullable = false, unique = true, length = 80)
    private String barcode;

    @Column(nullable = false, length = 30)
    private String status = "AVAILABLE"; // AVAILABLE, ISSUED, LOST, ARCHIVED

    @Column(name = "rack_location", length = 60)
    private String rackLocation;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public BookCopy() {
    }

    public BookCopy(Book book, College college, String copyNumber, String barcode, String status, String rackLocation) {
        this.book = book;
        this.college = college;
        this.copyNumber = copyNumber;
        this.barcode = barcode;
        this.status = (status != null) ? status : "AVAILABLE";
        this.rackLocation = rackLocation;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public College getCollege() {
        return college;
    }

    public void setCollege(College college) {
        this.college = college;
    }

    public String getCopyNumber() {
        return copyNumber;
    }

    public void setCopyNumber(String copyNumber) {
        this.copyNumber = copyNumber;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRackLocation() {
        return rackLocation;
    }

    public void setRackLocation(String rackLocation) {
        this.rackLocation = rackLocation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
