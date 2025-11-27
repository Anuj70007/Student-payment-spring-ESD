package com.student.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentId;

    private String rollNumber;
    private String firstName;
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    // Allow NULL because Google login users will not have passwords
    @Column(name = "password", nullable = true)
    private String password;

    private String photographPath;

    private Double cgpa;
    private Integer totalCredits;
    private Integer graduationYear;

    private Long domainId;

    // =====================
    // GETTERS & SETTERS
    // =====================

    public Long getStudentId() {
        return studentId;
    }
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getRollNumber() {
        return rollNumber;
    }
    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getFirstName() {
        return firstName;
    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhotographPath() {
        return photographPath;
    }
    public void setPhotographPath(String photographPath) {
        this.photographPath = photographPath;
    }

    public Double getCgpa() {
        return cgpa;
    }
    public void setCgpa(Double cgpa) {
        this.cgpa = cgpa;
    }

    public Integer getTotalCredits() {
        return totalCredits;
    }
    public void setTotalCredits(Integer totalCredits) {
        this.totalCredits = totalCredits;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }
    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }

    public Long getDomainId() {
        return domainId;
    }
    public void setDomainId(Long domainId) {
        this.domainId = domainId;
    }
}
