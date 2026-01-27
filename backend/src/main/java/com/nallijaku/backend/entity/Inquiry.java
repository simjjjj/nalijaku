package com.nallijaku.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 교육 도입 문의 엔티티
 */
@Entity
@Table(name = "inquiries")
public class Inquiry {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @NotBlank(message = "기관명은 필수입니다")
    @Column(name = "organization_name", nullable = false, length = 100)
    private String organizationName;
    
    @NotBlank(message = "담당자명은 필수입니다")
    @Column(name = "contact_person", nullable = false, length = 50)
    private String contactPerson;
    
    @NotBlank(message = "연락처는 필수입니다")
    @Column(nullable = false, length = 15)
    private String phone;
    
    @Email(message = "올바른 이메일 형식이 아닙니다")
    @Column(length = 100)
    private String email;
    
    @Column(name = "student_count", length = 50)
    private String studentCount;
    
    @Column(name = "preferred_date", length = 100)
    private String preferredDate;
    
    @Column(columnDefinition = "TEXT")
    private String message;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InquiryStatus status = InquiryStatus.PENDING;
    
    @OneToMany(mappedBy = "inquiry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InquiryCourse> inquiryCourses = new ArrayList<>();
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    public enum InquiryStatus {
        PENDING,    // 대기중
        REVIEWING,  // 검토중
        COMPLETED   // 완료
    }
    
    // Constructors
    public Inquiry() {}
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public String getOrganizationName() {
        return organizationName;
    }
    
    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }
    
    public String getContactPerson() {
        return contactPerson;
    }
    
    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getStudentCount() {
        return studentCount;
    }
    
    public void setStudentCount(String studentCount) {
        this.studentCount = studentCount;
    }
    
    public String getPreferredDate() {
        return preferredDate;
    }
    
    public void setPreferredDate(String preferredDate) {
        this.preferredDate = preferredDate;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public InquiryStatus getStatus() {
        return status;
    }
    
    public void setStatus(InquiryStatus status) {
        this.status = status;
    }
    
    public List<InquiryCourse> getInquiryCourses() {
        return inquiryCourses;
    }
    
    public void setInquiryCourses(List<InquiryCourse> inquiryCourses) {
        this.inquiryCourses = inquiryCourses;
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
    
    // Helper methods
    public void addCourse(Course course) {
        InquiryCourse inquiryCourse = new InquiryCourse();
        inquiryCourse.setInquiry(this);
        inquiryCourse.setCourse(course);
        inquiryCourses.add(inquiryCourse);
    }
}
