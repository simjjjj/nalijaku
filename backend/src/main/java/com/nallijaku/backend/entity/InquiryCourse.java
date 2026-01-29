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
    
    @Column(name = "selected_modules", columnDefinition = "TEXT")
    private String selectedModules; // JSON 형식으로 저장: "[10, 11, 12]"
    
    @Column(name = "drone_option", length = 20)
    private String droneOption = "none"; // none, purchase, rental
    
    @Column(name = "drone_quantity")
    private Integer droneQuantity = 0; // 드론 교구 개수
    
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
    
    public String getSelectedModules() {
        return selectedModules;
    }
    
    public void setSelectedModules(String selectedModules) {
        this.selectedModules = selectedModules;
    }
    
    public String getDroneOption() {
        return droneOption;
    }
    
    public void setDroneOption(String droneOption) {
        this.droneOption = droneOption;
    }
    
    public Integer getDroneQuantity() {
        return droneQuantity;
    }
    
    public void setDroneQuantity(Integer droneQuantity) {
        this.droneQuantity = droneQuantity;
    }
}
