package com.nallijaku.backend.dto;

import java.util.List;

/**
 * 강사 상세 정보 응답 DTO
 */
public class InstructorDetailResponse {
    private Long id;
    private Long userId;
    private String name;
    private String region;
    private String category;
    private String subtitle;
    private String imageUrl;
    private Integer hourlyRate;
    private String bankName;
    private String accountNumber;
    private String phone;
    private String profileDescription;
    private String curriculum;
    private List<Education> education;
    private List<Certificate> certificates;
    private List<Experience> experience;
    private List<Award> awards;
    private Boolean isFeatured;
    
    // 학력 정보
    public static class Education {
        private String school;
        private String major;
        private String degree;
        private Integer graduationYear;
        
        public Education() {}
        
        public Education(String school, String major, String degree, Integer graduationYear) {
            this.school = school;
            this.major = major;
            this.degree = degree;
            this.graduationYear = graduationYear;
        }
        
        public String getSchool() { return school; }
        public void setSchool(String school) { this.school = school; }
        public String getMajor() { return major; }
        public void setMajor(String major) { this.major = major; }
        public String getDegree() { return degree; }
        public void setDegree(String degree) { this.degree = degree; }
        public Integer getGraduationYear() { return graduationYear; }
        public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }
    }
    
    // 자격증 정보
    public static class Certificate {
        private String name;
        private String issuer;
        private String issueDate;
        
        public Certificate() {}
        
        public Certificate(String name, String issuer, String issueDate) {
            this.name = name;
            this.issuer = issuer;
            this.issueDate = issueDate;
        }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getIssuer() { return issuer; }
        public void setIssuer(String issuer) { this.issuer = issuer; }
        public String getIssueDate() { return issueDate; }
        public void setIssueDate(String issueDate) { this.issueDate = issueDate; }
    }
    
    // 경력 정보
    public static class Experience {
        private String company;
        private String position;
        private String startDate;
        private String endDate;
        private String description;
        
        public Experience() {}
        
        public Experience(String company, String position, String startDate, String endDate, String description) {
            this.company = company;
            this.position = position;
            this.startDate = startDate;
            this.endDate = endDate;
            this.description = description;
        }
        
        public String getCompany() { return company; }
        public void setCompany(String company) { this.company = company; }
        public String getPosition() { return position; }
        public void setPosition(String position) { this.position = position; }
        public String getStartDate() { return startDate; }
        public void setStartDate(String startDate) { this.startDate = startDate; }
        public String getEndDate() { return endDate; }
        public void setEndDate(String endDate) { this.endDate = endDate; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }
    
    // 수상 정보
    public static class Award {
        private String name;
        private String issuer;
        private String awardDate;
        private String description;
        
        public Award() {}
        
        public Award(String name, String issuer, String awardDate, String description) {
            this.name = name;
            this.issuer = issuer;
            this.awardDate = awardDate;
            this.description = description;
        }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getIssuer() { return issuer; }
        public void setIssuer(String issuer) { this.issuer = issuer; }
        public String getAwardDate() { return awardDate; }
        public void setAwardDate(String awardDate) { this.awardDate = awardDate; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }
    
    // 기본 생성자
    public InstructorDetailResponse() {}
    
    // 생성자
    public InstructorDetailResponse(Long id, Long userId, String name, String region, String category, String subtitle, 
                                   String imageUrl, Integer hourlyRate, String bankName, String accountNumber,
                                   String phone, String profileDescription, String curriculum,
                                   List<Education> education, List<Certificate> certificates,
                                   List<Experience> experience, List<Award> awards, Boolean isFeatured) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.region = region;
        this.category = category;
        this.subtitle = subtitle;
        this.imageUrl = imageUrl;
        this.hourlyRate = hourlyRate;
        this.bankName = bankName;
        this.accountNumber = accountNumber;
        this.phone = phone;
        this.profileDescription = profileDescription;
        this.curriculum = curriculum;
        this.education = education;
        this.certificates = certificates;
        this.experience = experience;
        this.awards = awards;
        this.isFeatured = isFeatured;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getRegion() {
        return region;
    }
    
    public void setRegion(String region) {
        this.region = region;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getSubtitle() {
        return subtitle;
    }
    
    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public Integer getHourlyRate() {
        return hourlyRate;
    }
    
    public void setHourlyRate(Integer hourlyRate) {
        this.hourlyRate = hourlyRate;
    }
    
    public String getProfileDescription() {
        return profileDescription;
    }
    
    public void setProfileDescription(String profileDescription) {
        this.profileDescription = profileDescription;
    }
    
    public String getCurriculum() {
        return curriculum;
    }
    
    public void setCurriculum(String curriculum) {
        this.curriculum = curriculum;
    }
    
    public List<Education> getEducation() {
        return education;
    }
    
    public void setEducation(List<Education> education) {
        this.education = education;
    }
    
    public List<Certificate> getCertificates() {
        return certificates;
    }
    
    public void setCertificates(List<Certificate> certificates) {
        this.certificates = certificates;
    }
    
    public List<Experience> getExperience() {
        return experience;
    }
    
    public void setExperience(List<Experience> experience) {
        this.experience = experience;
    }
    
    public List<Award> getAwards() {
        return awards;
    }
    
    public void setAwards(List<Award> awards) {
        this.awards = awards;
    }
    
    public Boolean getIsFeatured() {
        return isFeatured;
    }
    
    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }
    
    public String getBankName() {
        return bankName;
    }
    
    public void setBankName(String bankName) {
        this.bankName = bankName;
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
}
