package com.nallijaku.backend.dto;

import com.nallijaku.backend.entity.Settlement;

import java.time.LocalDateTime;

/**
 * 정산 이력 응답 DTO
 */
public class SettlementHistoryResponse {
    private Integer year;
    private Integer month;
    private Integer totalAmount;
    private Settlement.SettlementStatus status;
    private LocalDateTime paidAt;
    
    // 기본 생성자
    public SettlementHistoryResponse() {}
    
    // 생성자
    public SettlementHistoryResponse(Integer year, Integer month, Integer totalAmount, 
                                   Settlement.SettlementStatus status, LocalDateTime paidAt) {
        this.year = year;
        this.month = month;
        this.totalAmount = totalAmount;
        this.status = status;
        this.paidAt = paidAt;
    }
    
    // Getters and Setters
    public Integer getYear() {
        return year;
    }
    
    public void setYear(Integer year) {
        this.year = year;
    }
    
    public Integer getMonth() {
        return month;
    }
    
    public void setMonth(Integer month) {
        this.month = month;
    }
    
    public Integer getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(Integer totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public Settlement.SettlementStatus getStatus() {
        return status;
    }
    
    public void setStatus(Settlement.SettlementStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getPaidAt() {
        return paidAt;
    }
    
    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }
}