package com.classvault.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "co_curricular")
public class CoCurricular {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @NotBlank
    private String activityName;

    private String description;

    @Column(name = "certificate_file_id")
    private String certificateFileId;

    @Column(name = "uploaded_by")
    private String uploadedBy;

    private LocalDateTime uploadedAt;

    public CoCurricular() {
        this.uploadedAt = LocalDateTime.now();
    }

    public CoCurricular(Student student, String activityName, String uploadedBy) {
        this();
        this.student = student;
        this.activityName = activityName;
        this.uploadedBy = uploadedBy;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public String getActivityName() { return activityName; }
    public void setActivityName(String activityName) { this.activityName = activityName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCertificateFileId() { return certificateFileId; }
    public void setCertificateFileId(String certificateFileId) { this.certificateFileId = certificateFileId; }

    public String getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(String uploadedBy) { this.uploadedBy = uploadedBy; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
}