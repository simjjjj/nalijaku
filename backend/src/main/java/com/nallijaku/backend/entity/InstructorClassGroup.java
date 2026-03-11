package com.nallijaku.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 강사 강의 그룹 엔티티
 * 학교/기관별로 여러 강의를 그룹화
 */
@Entity
@Table(name = "instructor_class_groups")
public class InstructorClassGroup {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instructor_id", nullable = false)
    private Instructor instructor;
    
    @Column(name = "school_name", nullable = false)
    private String schoolName;
    
    @Column(name = "student_count", nullable = false)
    private Integer studentCount;
    
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    
    @Column(name = "status", length = 50)
    private String status = "active"; // active, completed
    
    @Column(name = "class_link", columnDefinition = "TEXT")
    private String classLink;
    
    @Column(name = "announcement", columnDefinition = "TEXT")
    private String announcement;
    
    @Column(name = "day_of_week", columnDefinition = "JSON")
    private String dayOfWeek; // JSON 배열 형태로 저장: ["월", "수", "금"]
    
    @Column(name = "start_time")
    private java.time.LocalTime startTime;
    
    @Column(name = "end_time")
    private java.time.LocalTime endTime;
    
    @Column(name = "location_name")
    private String locationName;
    
    @Column(name = "latitude")
    private Double latitude;
    
    @Column(name = "longitude")
    private Double longitude;
    
    @Column(name = "address", length = 500)
    private String address;
    
    @OneToMany(mappedBy = "classGroup", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InstructorClassGroupCourse> courses = new ArrayList<>();
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    // 기본 생성자
    public InstructorClassGroup() {}
    
    // 생성자
    public InstructorClassGroup(Instructor instructor, String schoolName, Integer studentCount, 
                               LocalDate startDate, LocalDate endDate) {
        this.instructor = instructor;
        this.schoolName = schoolName;
        this.studentCount = studentCount;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = "active";
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Instructor getInstructor() {
        return instructor;
    }
    
    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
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
    
    public String getDayOfWeek() {
        return dayOfWeek;
    }
    
    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }
    
    public java.time.LocalTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(java.time.LocalTime startTime) {
        this.startTime = startTime;
    }
    
    public java.time.LocalTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(java.time.LocalTime endTime) {
        this.endTime = endTime;
    }
    
    public String getLocationName() {
        return locationName;
    }
    
    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }
    
    public Double getLatitude() {
        return latitude;
    }
    
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }
    
    public Double getLongitude() {
        return longitude;
    }
    
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public List<InstructorClassGroupCourse> getCourses() {
        return courses;
    }
    
    public void setCourses(List<InstructorClassGroupCourse> courses) {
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
    
    // 헬퍼 메서드
    public void addCourse(InstructorClassGroupCourse course) {
        courses.add(course);
        course.setClassGroup(this);
    }
    
    public void removeCourse(InstructorClassGroupCourse course) {
        courses.remove(course);
        course.setClassGroup(null);
    }
}
