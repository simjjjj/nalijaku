package com.nallijaku.backend.entity;

import jakarta.persistence.*;

/**
 * 문의-강좌 연결 엔티티
 */
@Entity
@Table(name = "inquiry_courses")
public class InquiryCourse {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inquiry_id", nullable = false)
    private Inquiry inquiry;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
    
    // Constructors
    public InquiryCourse() {}
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Inquiry getInquiry() {
        return inquiry;
    }
    
    public void setInquiry(Inquiry inquiry) {
        this.inquiry = inquiry;
    }
    
    public Course getCourse() {
        return course;
    }
    
    public void setCourse(Course course) {
        this.course = course;
    }
}
