package com.nallijaku.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.List;

/**
 * 강의 그룹 생성/수정 요청 DTO
 */
public class ClassGroupRequest {
    
    @NotBlank(message = "학교/기관명은 필수입니다")
    private String schoolName;
    
    @NotNull(message = "수강 인원은 필수입니다")
    @Positive(message = "수강 인원은 1명 이상이어야 합니다")
    private Integer studentCount;
    
    @NotNull(message = "시작일은 필수입니다")
    private LocalDate startDate;
    
    @NotNull(message = "종료일은 필수입니다")
    private LocalDate endDate;
    
    @NotEmpty(message = "강의 요일을 선택해주세요")
    private List<String> dayOfWeek; // ["월", "수", "금"]
    
    @NotNull(message = "강의 시작 시간은 필수입니다")
    private String startTime; // "14:00"
    
    @NotNull(message = "강의 종료 시간은 필수입니다")
    private String endTime; // "16:00"
    
    private String locationName; // 위치명
    private Double latitude; // 위도
    private Double longitude; // 경도
    private String address; // 주소
    
    @NotEmpty(message = "최소 1개 이상의 강의를 선택해야 합니다")
    private List<Long> materialIds;
    
    // 강의별 선택된 차시 정보 (신규)
    private List<CourseDetail> courseDetails;
    
    /**
     * 강의별 차시 선택 정보
     */
    public static class CourseDetail {
        private Long materialId;
        private List<Long> contentIds; // 선택된 차시 ID 목록
        
        public CourseDetail() {}
        
        public Long getMaterialId() {
            return materialId;
        }
        
        public void setMaterialId(Long materialId) {
            this.materialId = materialId;
        }
        
        public List<Long> getContentIds() {
            return contentIds;
        }
        
        public void setContentIds(List<Long> contentIds) {
            this.contentIds = contentIds;
        }
    }
    
    // 기본 생성자
    public ClassGroupRequest() {}
    
    // Getters and Setters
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
    
    public List<String> getDayOfWeek() {
        return dayOfWeek;
    }
    
    public void setDayOfWeek(List<String> dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }
    
    public String getStartTime() {
        return startTime;
    }
    
    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }
    
    public String getEndTime() {
        return endTime;
    }
    
    public void setEndTime(String endTime) {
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
    
    public List<Long> getMaterialIds() {
        return materialIds;
    }
    
    public void setMaterialIds(List<Long> materialIds) {
        this.materialIds = materialIds;
    }
    
    public List<CourseDetail> getCourseDetails() {
        return courseDetails;
    }
    
    public void setCourseDetails(List<CourseDetail> courseDetails) {
        this.courseDetails = courseDetails;
    }
}
