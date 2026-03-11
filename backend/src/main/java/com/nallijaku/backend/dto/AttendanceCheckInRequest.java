package com.nallijaku.backend.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 출근 체크 요청 DTO
 */
public class AttendanceCheckInRequest {
    
    @NotNull(message = "강사 ID는 필수입니다")
    private Long instructorId;
    
    @NotNull(message = "강의 그룹 ID는 필수입니다")
    private Long courseGroupId;
    
    @NotNull(message = "출근 시간은 필수입니다")
    private LocalDateTime checkInTime;
    
    private BigDecimal latitude;
    private BigDecimal longitude;
    
    // 기본 생성자
    public AttendanceCheckInRequest() {}
    
    // 생성자
    public AttendanceCheckInRequest(Long instructorId, Long courseGroupId, LocalDateTime checkInTime, 
                                   BigDecimal latitude, BigDecimal longitude) {
        this.instructorId = instructorId;
        this.courseGroupId = courseGroupId;
        this.checkInTime = checkInTime;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    
    // Getters and Setters
    public Long getInstructorId() {
        return instructorId;
    }
    
    public void setInstructorId(Long instructorId) {
        this.instructorId = instructorId;
    }
    
    public Long getCourseGroupId() {
        return courseGroupId;
    }
    
    public void setCourseGroupId(Long courseGroupId) {
        this.courseGroupId = courseGroupId;
    }
    
    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }
    
    public void setCheckInTime(LocalDateTime checkInTime) {
        this.checkInTime = checkInTime;
    }
    
    public BigDecimal getLatitude() {
        return latitude;
    }
    
    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }
    
    public BigDecimal getLongitude() {
        return longitude;
    }
    
    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }
}