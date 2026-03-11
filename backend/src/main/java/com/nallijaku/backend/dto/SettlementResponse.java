package com.nallijaku.backend.dto;

import com.nallijaku.backend.entity.Settlement;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 정산 정보 응답 DTO
 */
public class SettlementResponse {
    private Integer year;
    private Integer month;
    private Integer totalAmount;
    private Settlement.SettlementStatus status;
    private LocalDateTime paidAt;
    private List<SettlementItem> items;
    
    // 기본 생성자
    public SettlementResponse() {}
    
    // 생성자
    public SettlementResponse(Integer year, Integer month, Integer totalAmount, 
                             Settlement.SettlementStatus status, LocalDateTime paidAt, 
                             List<SettlementItem> items) {
        this.year = year;
        this.month = month;
        this.totalAmount = totalAmount;
        this.status = status;
        this.paidAt = paidAt;
        this.items = items;
    }
    
    // 정산 항목 내부 클래스
    public static class SettlementItem {
        private String date;
        private String schoolName;
        private String checkInTime;
        private String checkOutTime;
        private Integer hours;
        private Integer amount;
        
        public SettlementItem() {}
        
        public SettlementItem(String date, String schoolName, String checkInTime, 
                             String checkOutTime, Integer hours, Integer amount) {
            this.date = date;
            this.schoolName = schoolName;
            this.checkInTime = checkInTime;
            this.checkOutTime = checkOutTime;
            this.hours = hours;
            this.amount = amount;
        }
        
        // Getters and Setters
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public String getSchoolName() { return schoolName; }
        public void setSchoolName(String schoolName) { this.schoolName = schoolName; }
        public String getCheckInTime() { return checkInTime; }
        public void setCheckInTime(String checkInTime) { this.checkInTime = checkInTime; }
        public String getCheckOutTime() { return checkOutTime; }
        public void setCheckOutTime(String checkOutTime) { this.checkOutTime = checkOutTime; }
        public Integer getHours() { return hours; }
        public void setHours(Integer hours) { this.hours = hours; }
        public Integer getAmount() { return amount; }
        public void setAmount(Integer amount) { this.amount = amount; }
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
    
    public List<SettlementItem> getItems() {
        return items;
    }
    
    public void setItems(List<SettlementItem> items) {
        this.items = items;
    }
}