package com.smartlibrary.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AuthDto {

    public static class LoginRequest {
        @NotBlank(message = "Username/Email is required")
        private String username;

        @NotBlank(message = "Password is required")
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    public static class AuthResponse {
        private String token;
        private String type = "Bearer";
        private Long userId;
        private String username;
        private String fullName;
        private String role;
        private Long collegeId;
        private String collegeName;
        private String collegeCode;
        private String studentBarcode;

        public AuthResponse() {
        }

        public AuthResponse(String token, Long userId, String username, String fullName, String role, Long collegeId, String collegeName, String collegeCode, String studentBarcode) {
            this.token = token;
            this.userId = userId;
            this.username = username;
            this.fullName = fullName;
            this.role = role;
            this.collegeId = collegeId;
            this.collegeName = collegeName;
            this.collegeCode = collegeCode;
            this.studentBarcode = studentBarcode;
        }

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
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

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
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

        public String getStudentBarcode() {
            return studentBarcode;
        }

        public void setStudentBarcode(String studentBarcode) {
            this.studentBarcode = studentBarcode;
        }
    }

    public static class StudentRegisterRequest {
        @NotBlank(message = "Username is required")
        private String username;

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;

        @NotBlank(message = "Full Name is required")
        private String fullName;

        @NotNull(message = "College is required")
        private Long collegeId;

        @NotBlank(message = "Student ID Number is required")
        private String studentIdNumber;

        private String department;
        private String yearOfStudy;
        private String phone;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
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

        public String getStudentIdNumber() {
            return studentIdNumber;
        }

        public void setStudentIdNumber(String studentIdNumber) {
            this.studentIdNumber = studentIdNumber;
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
