package com.smartlibrary.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "students", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"college_id", "student_id_number"}),
    @UniqueConstraint(columnNames = {"student_barcode"})
})
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "college_id", nullable = false)
    private College college;

    @Column(name = "student_id_number", nullable = false, length = 60)
    private String studentIdNumber;

    @Column(name = "student_barcode", nullable = false, length = 80)
    private String studentBarcode;

    @Column(length = 100)
    private String department;

    @Column(name = "year_of_study", length = 30)
    private String yearOfStudy;

    @Column(length = 30)
    private String phone;

    @Column(name = "max_books_allowed", nullable = false)
    private int maxBooksAllowed = 3;

    public Student() {
    }

    public Student(User user, College college, String studentIdNumber, String studentBarcode, String department, String yearOfStudy, String phone) {
        this.user = user;
        this.college = college;
        this.studentIdNumber = studentIdNumber;
        this.studentBarcode = studentBarcode;
        this.department = department;
        this.yearOfStudy = yearOfStudy;
        this.phone = phone;
        this.maxBooksAllowed = 3;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public College getCollege() {
        return college;
    }

    public void setCollege(College college) {
        this.college = college;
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

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getYearOfStudy() {
        return yearOfStudy;
    }

    public void setYearOfStudy(String yearOfStudy) {
        this.yearOfStudy = yearOfStudy;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getMaxBooksAllowed() {
        return maxBooksAllowed;
    }

    public void setMaxBooksAllowed(int maxBooksAllowed) {
        this.maxBooksAllowed = maxBooksAllowed;
    }
}
