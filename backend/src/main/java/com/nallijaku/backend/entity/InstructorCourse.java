package com.nallijaku.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 강사-강의 할당 엔티티
 * 강사와 학습자료(강의)의 다대다 관계를 관리
 */
@Entity
@Table(name = "instructor_courses")
public class InstructorCourse {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instructor_id", nullable = false)
    private Instructor instructor;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "learning_material_id", nullable = false)
    private LearningMaterial learningMaterial;
    
    @Column(name = "student_count")
    private Integer studentCount;
    
    @Column(name = "start_date")
    private LocalDate startDate;
    
    @Column(name = "end_date")
    private LocalDate endDate;
    
    @Column(name = "announcement", columnDefinition = "TEXT")
    private String announcement;
    
    @Column(name = "class_link", length = 500)
    private String classLink;
    
    @Column(name = "avg_progress")
    private Double avgProgress = 0.0;
    
    @Column(name = "status", length = 20)
    private String status = "active"; // active, completed
    
    @CreationTimestamp
    @Column(name = "assigned_at", nullable = false, updatable = false)
    private LocalDateTime assignedAt;
    
    // 기본 생성자
    public InstructorCourse() {}
    
    // 생성자
    public InstructorCourse(Instructor instructor, LearningMaterial learningMaterial) {
        this.instructor = instructor;
        this.learningMaterial = learningMaterial;
    }
    
    // 전체 생성자
    public InstructorCourse(Instructor instructor, LearningMaterial learningMaterial, 
                           Integer studentCount, LocalDate startDate, LocalDate endDate) {
        this.instructor = instructor;
        this.learningMaterial = learningMaterial;
        this.studentCount = studentCount;
        this.startDate = startDate;
        this.endDate = endDate;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Instructor getInstructor() {
        return instructor;
    }
    
    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }
    
    public LearningMaterial getLearningMaterial() {
        return learningMaterial;
    }
    
    public void setLearningMaterial(LearningMaterial learningMaterial) {
        this.learningMaterial = learningMaterial;
    }
    
    public Integer getStudentCount() {
        return studentCount;
    }
    
    public void setStudentCount(Integer studentCount) {
        this.studentCount = studentCount;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }
    
    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }
    
    public String getAnnouncement() {
        return announcement;
    }
    
    public void setAnnouncement(String announcement) {
        this.announcement = announcement;
    }
    
    public String getClassLink() {
        return classLink;
    }
    
    public void setClassLink(String classLink) {
        this.classLink = classLink;
    }
    
    public Double getAvgProgress() {
        return avgProgress;
    }
    
    public void setAvgProgress(Double avgProgress) {
        this.avgProgress = avgProgress;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
}
