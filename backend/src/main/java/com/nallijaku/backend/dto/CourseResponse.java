package com.nallijaku.backend.dto;

import com.nallijaku.backend.entity.Course;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 코스 응답 DTO
 */
public class CourseResponse {
    private Long id;
    private String title;
    private String description;
    private String category;
    private String thumbnail;
    private String instructor;
    private String difficulty;
    private String duration;
    private Integer displayOrder;
    private List<LearningMaterialResponse> learningMaterials;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public CourseResponse() {}
    
    public CourseResponse(Course course) {
        this.id = course.getId();
        this.title = course.getTitle();
        this.description = course.getDescription();
        this.category = course.getCategory();
        this.thumbnail = course.getThumbnail();
        this.instructor = course.getInstructor();
        this.difficulty = course.getDifficulty();
        this.duration = course.getDuration();
        this.displayOrder = course.getDisplayOrder();
        this.createdAt = course.getCreatedAt();
        this.updatedAt = course.getUpdatedAt();
        
        if (course.getLearningMaterials() != null) {
            this.learningMaterials = course.getLearningMaterials().stream()
                .map(LearningMaterialResponse::new)
                .collect(Collectors.toList());
        }
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getThumbnail() {
        return thumbnail;
    }
    
    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }
    
    public String getInstructor() {
        return instructor;
    }
    
    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }
    
    public String getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
    
    public String getDuration() {
        return duration;
    }
    
    public void setDuration(String duration) {
        this.duration = duration;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    public List<LearningMaterialResponse> getLearningMaterials() {
        return learningMaterials;
    }
    
    public void setLearningMaterials(List<LearningMaterialResponse> learningMaterials) {
        this.learningMaterials = learningMaterials;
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
