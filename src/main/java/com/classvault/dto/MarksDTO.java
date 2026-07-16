package com.classvault.dto;

public class MarksDTO {
    private Long studentId;
    private String subject;
    private String semester;
    private Integer marks;

    // Constructors
    public MarksDTO() {}

    public MarksDTO(Long studentId, String subject, String semester, Integer marks) {
        this.studentId = studentId;
        this.subject = subject;
        this.semester = semester;
        this.marks = marks;
    }

    // Getters and Setters
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public Integer getMarks() { return marks; }
    public void setMarks(Integer marks) { this.marks = marks; }
}