package com.nallijaku.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 차시 엔티티
 * 학습자료의 각 차시 정보
 */
@Entity
@Table(name = "lessons")
public class Lesson {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "강좌 ID는 필수입니다")
    @Column(name = "course_id", nullable = false)
    private Long courseId;
    
    @NotNull(message = "차시 번호는 필수입니다")
    @Column(name = "lesson_order", nullable = false)
    private Integer order;
    
    @NotBlank(message = "준비물은 필수입니다")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String materials;
    
    @NotBlank(message = "설명은 필수입니다")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "pdf_url", length = 500)
    private String pdfUrl;
    
    @Column(name = "type", length = 20)
    private String type = "이론"; // 기본값: 이론
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    // 기본 생성자
    public Lesson() {}
    
    // 생성자
    public Lesson(Long courseId, Integer order, String materials, String description, String pdfUrl) {
        this.courseId = courseId;
        this.order = order;
        this.materials = materials;
        this.description = description;
        this.pdfUrl = pdfUrl;
        this.type = "이론"; // 기본값
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getCourseId() {
        return courseId;
    }
    
    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }
    
    public Integer getOrder() {
        return order;
    }
    
    public void setOrder(Integer order) {
        this.order = order;
    }
    
    public String getMaterials() {
        return materials;
    }
    
    public void setMaterials(String materials) {
        this.materials = materials;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getPdfUrl() {
        return pdfUrl;
    }
    
    public void setPdfUrl(String pdfUrl) {
        this.pdfUrl = pdfUrl;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
