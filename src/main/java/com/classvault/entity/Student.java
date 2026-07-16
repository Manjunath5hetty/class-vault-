package com.classvault.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank
    private String name;

    @Past
    private LocalDate dob;

    @Email
    private String email;

    private String contact;

    @NotBlank
    private String className;

    @NotBlank
    private String department;

    @Column(name = "student_year")
    private String year;

    private String course;

    @Column(name = "resume_file_id")
    private String resumeFileId;

    @Column(name = "photo_file_id")
    private String photoFileId;

    public Student() {}

    public Student(User user, String name, String className, String department) {
        this.user = user;
        this.name = name;
        this.className = className;
        this.department = department;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getResumeFileId() { return resumeFileId; }
    public void setResumeFileId(String resumeFileId) { this.resumeFileId = resumeFileId; }

    public String getPhotoFileId() { return photoFileId; }
    public void setPhotoFileId(String photoFileId) { this.photoFileId = photoFileId; }
}