package com.nallijaku.backend.dto;

import com.nallijaku.backend.entity.Attendance;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 출근 정보 응답 DTO
 */
public class AttendanceResponse {
    private Long id;
    private Long instructorId;
    private Long courseGroupId;
    private LocalDate date;
    private String schoolName;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private Attendance.AttendanceStatus status;
    private Integer payment;
    
    // 기본 생성자
    public AttendanceResponse() {}
    
    // 생성자 (출근 체크용)
    public AttendanceResponse(Long id, Long instructorId, Long courseGroupId, 
                             LocalDateTime checkInTime, Attendance.AttendanceStatus status) {
        this.id = id;
        this.instructorId = instructorId;
        this.courseGroupId = courseGroupId;
        this.checkInTime = checkInTime != null ? checkInTime.toLocalTime() : null;
        this.status = status;
    }
    
    // 생성자 (출근 이력용)
    public AttendanceResponse(Long id, LocalDate date, String schoolName, 
                             LocalTime checkInTime, LocalTime checkOutTime, 
                             Attendance.AttendanceStatus status, Integer payment) {
        this.id = id;
        this.date = date;
        this.schoolName = schoolName;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.status = status;
        this.payment = payment;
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
    
    public Long getCourseGroupId() {
        return courseGroupId;
    }
    
    public void setCourseGroupId(Long courseGroupId) {
        this.courseGroupId = courseGroupId;
    }
    
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public String getSchoolName() {
        return schoolName;
    }
    
    public void setSchoolName(String schoolName) {
        this.schoolName = schoolName;
    }
    
    public LocalTime getCheckInTime() {
        return checkInTime;
    }
    
    public void setCheckInTime(LocalTime checkInTime) {
        this.checkInTime = checkInTime;
    }
    
    public LocalTime getCheckOutTime() {
        return checkOutTime;
    }
    
    public void setCheckOutTime(LocalTime checkOutTime) {
        this.checkOutTime = checkOutTime;
    }
    
    public Attendance.AttendanceStatus getStatus() {
        return status;
    }
    
    public void setStatus(Attendance.AttendanceStatus status) {
        this.status = status;
    }
    
    public Integer getPayment() {
        return payment;
    }
    
    public void setPayment(Integer payment) {
        this.payment = payment;
    }
}