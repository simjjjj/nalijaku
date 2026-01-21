package com.nallijaku.backend.dto;

import com.nallijaku.backend.entity.InstructorClassGroup;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 강의 그룹 응답 DTO
 */
public class ClassGroupResponse {
    
    private Long id;
    private Long instructorId;
    private String schoolName;
    private Integer studentCount;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private String classLink;
    private String announcement;
    private Integer courseCount;
    private List<LearningMaterialResponse> courses;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public ClassGroupResponse(InstructorClassGroup classGroup) {
        this.id = classGroup.getId();
        this.instructorId = classGroup.getInstructor().getId();
        this.schoolName = classGroup.getSchoolName();
        this.studentCount = classGroup.getStudentCount();
        this.startDate = classGroup.getStartDate();
        this.endDate = classGroup.getEndDate();
        this.status = classGroup.getStatus();
        this.classLink = classGroup.getClassLink();
        this.announcement = classGroup.getAnnouncement();
        this.courseCount = classGroup.getCourses().size();
        this.courses = classGroup.getCourses().stream()
            .map(c -> new LearningMaterialResponse(c.getLearningMaterial()))
            .collect(Collectors.toList());
        this.createdAt = classGroup.getCreatedAt();
        this.updatedAt = classGroup.getUpdatedAt();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getInstructorId() {
        return instructorId;
    }
    
    public void setInstructorId(Long instructorId) {
        this.instructorId = instructorId;
    }
    
    public String getSchoolName() {
        return schoolName;
    }
    
    public void setSchoolName(String schoolName) {
        this.schoolName = schoolName;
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
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getClassLink() {
        return classLink;
    }
    
    public void setClassLink(String classLink) {
        this.classLink = classLink;
    }
    
    public String getAnnouncement() {
        return announcement;
    }
    
    public void setAnnouncement(String announcement) {
        this.announcement = announcement;
    }
    
    public Integer getCourseCount() {
        return courseCount;
    }
    
    public void setCourseCount(Integer courseCount) {
        this.courseCount = courseCount;
    }
    
    public List<LearningMaterialResponse> getCourses() {
        return courses;
    }
    
    public void setCourses(List<LearningMaterialResponse> courses) {
        this.courses = courses;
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
