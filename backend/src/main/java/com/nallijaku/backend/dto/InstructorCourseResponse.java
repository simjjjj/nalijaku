package com.nallijaku.backend.dto;

import com.nallijaku.backend.entity.InstructorCourse;
import com.nallijaku.backend.entity.LearningMaterial;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 강사에게 할당된 강의 정보 응답 DTO
 */
public class InstructorCourseResponse {
    
    private Long id;
    private Long materialId;
    private String title;
    private String subtitle;
    private String thumbnail;
    private String description;
    private String categoryName;
    private String instructorName;
    private Integer studentCount;
    private LocalDate startDate;
    private LocalDate endDate;
    private String announcement;
    private String classLink;
    private Double avgProgress;
    private String status;
    private LocalDateTime assignedAt;
    private List<LessonResponse> contents; // 강의 콘텐츠 목록
    
    public InstructorCourseResponse(InstructorCourse instructorCourse) {
        LearningMaterial material = instructorCourse.getLearningMaterial();
        
        this.id = instructorCourse.getId();
        this.materialId = material.getId();
        this.title = material.getTitle();
        this.subtitle = material.getSubtitle();
        this.thumbnail = material.getImage(); // LearningMaterial의 image 필드 사용
        this.description = material.getDescription();
        this.categoryName = material.getCategory() != null ? material.getCategory().getName() : null;
        this.instructorName = material.getInstructor(); // getInstructorName() -> getInstructor()
        this.studentCount = instructorCourse.getStudentCount();
        this.startDate = instructorCourse.getStartDate();
        this.endDate = instructorCourse.getEndDate();
        this.announcement = instructorCourse.getAnnouncement();
        this.classLink = instructorCourse.getClassLink();
        this.avgProgress = instructorCourse.getAvgProgress();
        this.status = instructorCourse.getStatus();
        this.assignedAt = instructorCourse.getAssignedAt();
        
        // 학습자료의 차시 목록을 콘텐츠로 설정
        this.contents = material.getLessons();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getMaterialId() {
        return materialId;
    }
    
    public void setMaterialId(Long materialId) {
        this.materialId = materialId;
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
    
    public String getThumbnail() {
        return thumbnail;
    }
    
    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    public String getInstructorName() {
        return instructorName;
    }
    
    public void setInstructorName(String instructorName) {
        this.instructorName = instructorName;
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
    
    public List<LessonResponse> getContents() {
        return contents;
    }
    
    public void setContents(List<LessonResponse> contents) {
        this.contents = contents;
    }
}
