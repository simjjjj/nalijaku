package com.nallijaku.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 학습자료 수정 요청 DTO
 */
public class LearningMaterialUpdateRequest {
    
    private String category;  // 카테고리 이름
    private Long courseId;    // 코스 ID (선택적)
    private Integer orderInCourse;  // 코스 내 순서 (선택적)
    
    @NotBlank(message = "이미지 경로는 필수입니다")
    private String image;
    
    @NotBlank(message = "이미지 alt는 필수입니다")
    private String alt;
    
    @NotBlank(message = "강사명은 필수입니다")
    private String instructor;
    
    @NotBlank(message = "제목은 필수입니다")
    private String title;
    
    private String subtitle;
    
    @NotBlank(message = "설명은 필수입니다")
    private String description;
    
    @NotNull(message = "가격은 필수입니다")
    private Integer price;
    
    @NotBlank(message = "소요 시간은 필수입니다")
    private String duration;
    
    @NotBlank(message = "난이도는 필수입니다")
    private String level;
    
    @Size(max = 500, message = "강의계획서 PDF 경로는 500자 이하여야 합니다")
    private String syllabusPdf; // 강의계획서 PDF (선택사항)
    
    // 기본 생성자
    public LearningMaterialUpdateRequest() {}
    
    // Getters and Setters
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
    
    public String getSyllabusPdf() {
        return syllabusPdf;
    }
    
    public void setSyllabusPdf(String syllabusPdf) {
        this.syllabusPdf = syllabusPdf;
    }
}
