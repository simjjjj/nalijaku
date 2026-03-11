package com.nallijaku.backend.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * 퇴근 체크 요청 DTO
 */
public class AttendanceCheckOutRequest {
    
    @NotNull(message = "퇴근 시간은 필수입니다")
    private LocalDateTime checkOutTime;
    
    // 기본 생성자
    public AttendanceCheckOutRequest() {}
    
    // 생성자
    public AttendanceCheckOutRequest(LocalDateTime checkOutTime) {
        this.checkOutTime = checkOutTime;
    }
    
    // Getters and Setters
    public LocalDateTime getCheckOutTime() {
        return checkOutTime;
    }
    
    public void setCheckOutTime(LocalDateTime checkOutTime) {
        this.checkOutTime = checkOutTime;
    }
}