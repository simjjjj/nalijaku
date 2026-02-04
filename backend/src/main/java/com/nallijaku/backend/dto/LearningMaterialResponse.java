package com.nallijaku.backend.dto;

import com.nallijaku.backend.entity.LearningMaterial;
import com.nallijaku.backend.entity.Category;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 학습자료 응답 DTO
 * 프론트엔드 호환성을 위해 category를 문자열로 변환
 */
public class LearningMaterialResponse {
    
    private Long id;
    private String category;  // 카테고리 이름
    private Long courseId;    // 코스 ID (선택적)
    private Integer orderInCourse;  // 코스 내 순서 (선택적)
    private String image;
    private String alt;
    private String instructor;
    private String title;
    private String subtitle;
    private String description;
    private Integer price;
    private String duration;
    private String level;
    private String syllabusPdf; // 강의계획서 PDF
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<LessonResponse> lessons;
    private List<LearningMaterialResponse> learningMaterials; // 같은 코스에 속한 학습자료 목록
    
    // 기본 생성자
    public LearningMaterialResponse() {}
    
    // Entity에서 DTO로 변환하는 생성자
    public LearningMaterialResponse(LearningMaterial material) {
        this.id = material.getId();
        
        // 카테고리 처리
        if (material.getCategory() != null) {
            this.category = material.getCategory().getName();
        }
        
        // 코스 정보 추가
        if (material.getCourse() != null) {
            this.courseId = material.getCourse().getId();
        }
        this.orderInCourse = material.getOrderInCourse();
        
        this.image = material.getImage();
        this.alt = material.getAlt();
        this.instructor = material.getInstructor();
        this.title = material.getTitle();
        this.subtitle = material.getSubtitle();
        this.description = material.getDescription();
        this.price = material.getPrice();
        this.duration = material.getDuration();
        this.level = material.getLevel();
        this.syllabusPdf = material.getSyllabusPdf();
        this.createdAt = material.getCreatedAt();
        this.updatedAt = material.getUpdatedAt();
        this.lessons = material.getLessons();
        this.learningMaterials = material.getCourseMaterials(); // 같은 코스에 속한 학습자료
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public Long getCourseId() {
        return courseId;
    }
    
    public void setCourseId(Long courseId) {
        this.courseId = courseId;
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
    
    public List<LessonResponse> getLessons() {
        return lessons;
    }
    
    public void setLessons(List<LessonResponse> lessons) {
        this.lessons = lessons;
    }
    
    public String getSyllabusPdf() {
        return syllabusPdf;
    }
    
    public void setSyllabusPdf(String syllabusPdf) {
        this.syllabusPdf = syllabusPdf;
    }
    
    public List<LearningMaterialResponse> getLearningMaterials() {
        return learningMaterials;
    }
    
    public void setLearningMaterials(List<LearningMaterialResponse> learningMaterials) {
        this.learningMaterials = learningMaterials;
    }
}
