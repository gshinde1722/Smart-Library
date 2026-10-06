package com.smartlibrary.dto;

import jakarta.validation.constraints.NotBlank;

public class StudentDto {

    public static class StudentResponse {
        private Long id;
        private Long userId;
        private String username;
        private String fullName;
        private Long collegeId;
        private String collegeName;
        private String collegeCode;
        private String studentIdNumber;
        private String studentBarcode;
        private String department;
        private String yearOfStudy;
        private String phone;
        private int maxBooksAllowed;
        private long activeLoansCount;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public Long getCollegeId() {
            return collegeId;
        }

        public void setCollegeId(Long collegeId) {
            this.collegeId = collegeId;
        }

        public String getCollegeName() {
            return collegeName;
        }

        public void setCollegeName(String collegeName) {
            this.collegeName = collegeName;
        }

        public String getCollegeCode() {
            return collegeCode;
        }

        public void setCollegeCode(String collegeCode) {
            this.collegeCode = collegeCode;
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

        public long getActiveLoansCount() {
            return activeLoansCount;
        }

        public void setActiveLoansCount(long activeLoansCount) {
            this.activeLoansCount = activeLoansCount;
        }
    }

    public static class StudentUpdateRequest {
        @NotBlank(message = "Full Name is required")
        private String fullName;

        private String department;
        private String yearOfStudy;
        private String phone;

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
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
    }
}
