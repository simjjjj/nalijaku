package com.nallijaku.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 강의 그룹-강의 조인 테이블 엔티티
 */
@Entity
@Table(name = "instructor_class_group_courses")
public class InstructorClassGroupCourse {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_group_id", nullable = false)
    private InstructorClassGroup classGroup;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "material_id", nullable = false)
    private LearningMaterial learningMaterial;
    
    @Column(name = "selected_lessons", columnDefinition = "TEXT")
    private String selectedLessons; // JSON 형식: "[13,15,20]"
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // 기본 생성자
    public InstructorClassGroupCourse() {}
    
    // 생성자
    public InstructorClassGroupCourse(InstructorClassGroup classGroup, LearningMaterial learningMaterial) {
        this.classGroup = classGroup;
        this.learningMaterial = learningMaterial;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public InstructorClassGroup getClassGroup() {
        return classGroup;
    }
    
    public void setClassGroup(InstructorClassGroup classGroup) {
        this.classGroup = classGroup;
    }
    
    public LearningMaterial getLearningMaterial() {
        return learningMaterial;
    }
    
    public void setLearningMaterial(LearningMaterial learningMaterial) {
        this.learningMaterial = learningMaterial;
    }
    
    public String getSelectedLessons() {
        return selectedLessons;
    }
    
    public void setSelectedLessons(String selectedLessons) {
        this.selectedLessons = selectedLessons;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
