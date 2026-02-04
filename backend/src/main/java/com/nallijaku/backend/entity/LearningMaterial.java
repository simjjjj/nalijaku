package com.nallijaku.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 학습자료 엔티티
 * 드론 교육 관련 학습 자료 정보
 */
@Entity
@Table(name = "learning_materials")
public class LearningMaterial {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // 카테고리
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;
    
    // 코스 (선택적)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private Course course;
    
    @Column(name = "order_in_course")
    private Integer orderInCourse; // 코스 내 순서
    
    @NotBlank(message = "이미지 경로는 필수입니다")
    @Size(max = 255, message = "이미지 경로는 255자 이하여야 합니다")
    @Column(nullable = false, length = 255)
    private String image;
    
    @NotBlank(message = "이미지 alt는 필수입니다")
    @Size(max = 100, message = "이미지 alt는 100자 이하여야 합니다")
    @Column(nullable = false, length = 100)
    private String alt;
    
    @NotBlank(message = "강사명은 필수입니다")
    @Size(max = 50, message = "강사명은 50자 이하여야 합니다")
    @Column(nullable = false, length = 50)
    private String instructor;
    
    @NotBlank(message = "제목은 필수입니다")
    @Size(max = 200, message = "제목은 200자 이하여야 합니다")
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String subtitle;
    
    @NotBlank(message = "설명은 필수입니다")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    
    @NotNull(message = "가격은 필수입니다")
    @Column(nullable = false)
    private Integer price = 0;
    
    @NotBlank(message = "소요 시간은 필수입니다")
    @Size(max = 20, message = "소요 시간은 20자 이하여야 합니다")
    @Column(nullable = false, length = 20)
    private String duration;
    
    @NotBlank(message = "난이도는 필수입니다")
    @Size(max = 20, message = "난이도는 20자 이하여야 합니다")
    @Column(nullable = false, length = 20)
    private String level; // 초급, 중급, 고급
    
    @Column(name = "display_order")
    private Integer displayOrder; // 표시 순서 (드래그 앤 드롭용)
    
    @Size(max = 500, message = "강의계획서 PDF 경로는 500자 이하여야 합니다")
    @Column(name = "syllabus_pdf", length = 500)
    private String syllabusPdf; // 강의계획서 PDF 파일 경로
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    // 차시 목록 (DB에 저장되지 않음, 조회 시에만 사용)
    @Transient
    private java.util.List<com.nallijaku.backend.dto.LessonResponse> lessons;
    
    // 같은 코스에 속한 학습자료 목록 (DB에 저장되지 않음, 조회 시에만 사용)
    @Transient
    private java.util.List<com.nallijaku.backend.dto.LearningMaterialResponse> courseMaterials;
    
    // 기본 생성자
    public LearningMaterial() {}
    
    // 생성자
    public LearningMaterial(Category category, String image, String alt, String instructor,
                           String title, String subtitle, String description, Integer price,
                           String duration, String level) {
        this.category = category;
        this.image = image;
        this.alt = alt;
        this.instructor = instructor;
        this.title = title;
        this.subtitle = subtitle;
        this.description = description;
        this.price = price;
        this.duration = duration;
        this.level = level;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Category getCategory() {
        return category;
    }
    
    public void setCategory(Category category) {
        this.category = category;
    }
    
    public Course getCourse() {
        return course;
    }
    
    public void setCourse(Course course) {
        this.course = course;
    }
    
    public Integer getOrderInCourse() {
        return orderInCourse;
    }
    
    public void setOrderInCourse(Integer orderInCourse) {
        this.orderInCourse = orderInCourse;
    }
    
    public String getImage() {
        return image;
    }
    
    public void setImage(String image) {
        this.image = image;
    }
    
    public String getAlt() {
        return alt;
    }
    
    public void setAlt(String alt) {
        this.alt = alt;
    }
    
    public String getInstructor() {
        return instructor;
    }
    
    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getSubtitle() {
        return subtitle;
    }
    
    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Integer getPrice() {
        return price;
    }
    
    public void setPrice(Integer price) {
        this.price = price;
    }
    
    public String getDuration() {
        return duration;
    }
    
    public void setDuration(String duration) {
        this.duration = duration;
    }
    
    public String getLevel() {
        return level;
    }
    
    public void setLevel(String level) {
        this.level = level;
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
    
    public java.util.List<com.nallijaku.backend.dto.LessonResponse> getLessons() {
        return lessons;
    }
    
    public void setLessons(java.util.List<com.nallijaku.backend.dto.LessonResponse> lessons) {
        this.lessons = lessons;
    }
    
    public java.util.List<com.nallijaku.backend.dto.LearningMaterialResponse> getCourseMaterials() {
        return courseMaterials;
    }
    
    public void setCourseMaterials(java.util.List<com.nallijaku.backend.dto.LearningMaterialResponse> courseMaterials) {
        this.courseMaterials = courseMaterials;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    public String getSyllabusPdf() {
        return syllabusPdf;
    }
    
    public void setSyllabusPdf(String syllabusPdf) {
        this.syllabusPdf = syllabusPdf;
    }
}
