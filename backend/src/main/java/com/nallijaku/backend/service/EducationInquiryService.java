package com.nallijaku.backend.service;

import com.nallijaku.backend.entity.EducationInquiry;
import com.nallijaku.backend.entity.InquiryStatus;
import com.nallijaku.backend.repository.EducationInquiryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class EducationInquiryService {

    @Autowired
    private EducationInquiryRepository educationInquiryRepository;

    /**
     * 교육 도입문의 저장
     */
    public EducationInquiry saveInquiry(EducationInquiry inquiry) {
        // 기본값 설정
        if (inquiry.getContactAgreed() == null) {
            inquiry.setContactAgreed(true); // 문의를 하는 것 자체가 연락 동의
        }
        if (inquiry.getMarketingAgreed() == null) {
            inquiry.setMarketingAgreed(false);
        }
        
        // 체크박스 필드들 기본값 설정
        if (inquiry.getPurchaseInquiry() == null) inquiry.setPurchaseInquiry(false);
        if (inquiry.getSchoolVisit() == null) inquiry.setSchoolVisit(false);
        if (inquiry.getCareerExperience() == null) inquiry.setCareerExperience(false);
        if (inquiry.getBoothEntrustment() == null) inquiry.setBoothEntrustment(false);
        if (inquiry.getOtherInquiry() == null) inquiry.setOtherInquiry(false);

        return educationInquiryRepository.save(inquiry);
    }

    /**
     * 모든 문의 조회
     */
    @Transactional(readOnly = true)
    public List<EducationInquiry> getAllInquiries() {
        return educationInquiryRepository.findAll();
    }

    /**
     * ID로 문의 조회
     */
    @Transactional(readOnly = true)
    public Optional<EducationInquiry> getInquiryById(Long id) {
        return educationInquiryRepository.findById(id);
    }

    /**
     * 상태별 문의 조회
     */
    @Transactional(readOnly = true)
    public List<EducationInquiry> getInquiriesByStatus(InquiryStatus status) {
        return educationInquiryRepository.findByStatus(status);
    }

    /**
     * 기관명으로 검색
     */
    @Transactional(readOnly = true)
    public List<EducationInquiry> searchByOrganizationName(String organizationName) {
        return educationInquiryRepository.findByOrganizationNameContaining(organizationName);
    }

    /**
     * 담당자명으로 검색
     */
    @Transactional(readOnly = true)
    public List<EducationInquiry> searchByContactPerson(String contactPerson) {
        return educationInquiryRepository.findByContactPersonContaining(contactPerson);
    }

    /**
     * 연락처로 검색
     */
    @Transactional(readOnly = true)
    public EducationInquiry getInquiryByPhoneNumber(String phoneNumber) {
        return educationInquiryRepository.findByPhoneNumber(phoneNumber);
    }

    /**
     * 문의 상태 업데이트
     */
    public EducationInquiry updateInquiryStatus(Long id, InquiryStatus status, String adminUsername) {
        Optional<EducationInquiry> inquiryOpt = educationInquiryRepository.findById(id);
        if (inquiryOpt.isPresent()) {
            EducationInquiry inquiry = inquiryOpt.get();
            inquiry.setStatus(status);
            inquiry.setAssignedAdmin(adminUsername);
            
            if (status == InquiryStatus.COMPLETED) {
                inquiry.setProcessedAt(LocalDateTime.now());
            }
            
            return educationInquiryRepository.save(inquiry);
        }
        throw new RuntimeException("문의를 찾을 수 없습니다. ID: " + id);
    }

    /**
     * 관리자 메모 추가
     */
    public EducationInquiry addAdminNotes(Long id, String notes, String adminUsername) {
        Optional<EducationInquiry> inquiryOpt = educationInquiryRepository.findById(id);
        if (inquiryOpt.isPresent()) {
            EducationInquiry inquiry = inquiryOpt.get();
            inquiry.setAdminNotes(notes);
            inquiry.setAssignedAdmin(adminUsername);
            
            return educationInquiryRepository.save(inquiry);
        }
        throw new RuntimeException("문의를 찾을 수 없습니다. ID: " + id);
    }

    /**
     * 최근 문의 조회
     */
    @Transactional(readOnly = true)
    public List<EducationInquiry> getRecentInquiries() {
        return educationInquiryRepository.findTop10ByOrderByCreatedAtDesc();
    }

    /**
     * 처리 대기중인 문의 수 조회
     */
    @Transactional(readOnly = true)
    public long getPendingInquiryCount() {
        return educationInquiryRepository.countPendingInquiries();
    }

    /**
     * 문의 삭제
     */
    public void deleteInquiry(Long id) {
        if (educationInquiryRepository.existsById(id)) {
            educationInquiryRepository.deleteById(id);
        } else {
            throw new RuntimeException("문의를 찾을 수 없습니다. ID: " + id);
        }
    }

    /**
     * 기간별 문의 조회
     */
    @Transactional(readOnly = true)
    public List<EducationInquiry> getInquiriesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return educationInquiryRepository.findByCreatedAtBetween(startDate, endDate);
    }

    /**
     * 상담 내용별 문의 조회
     */
    @Transactional(readOnly = true)
    public List<EducationInquiry> getInquiriesByConsultationType(String consultationType) {
        return switch (consultationType.toLowerCase()) {
            case "purchase" -> educationInquiryRepository.findByPurchaseInquiry(true);
            case "visit" -> educationInquiryRepository.findBySchoolVisit(true);
            case "career" -> educationInquiryRepository.findByCareerExperience(true);
            case "booth" -> educationInquiryRepository.findByBoothEntrustment(true);
            default -> throw new IllegalArgumentException("잘못된 상담 내용 타입: " + consultationType);
        };
    }

    /**
     * 프론트엔드 Map 데이터를 엔티티로 변환하여 저장
     */
    public EducationInquiry saveInquiryFromMap(Map<String, Object> requestData) {
        EducationInquiry inquiry = new EducationInquiry();
        
        // 기본 정보 매핑 (프론트엔드 필드명 -> 엔티티 필드명)
        inquiry.setOrganizationName(getStringValue(requestData, "schoolName")); // schoolName -> organizationName
        inquiry.setContactPerson(getStringValue(requestData, "contactPerson"));
        
        // 전화번호 처리 (하이픈 제거)
        String phone = getStringValue(requestData, "phone");
        if (phone != null) {
            phone = phone.replaceAll("[^0-9]", ""); // 숫자만 추출
        }
        inquiry.setPhoneNumber(phone);
        
        inquiry.setEmail(getStringValue(requestData, "email"));
        inquiry.setStudentCount(getStringValue(requestData, "studentCount")); // Integer -> String 변환
        inquiry.setBudget(getStringValue(requestData, "budget"));
        inquiry.setEducationRegion(getStringValue(requestData, "educationRegion"));
        inquiry.setGrade(getStringValue(requestData, "grade"));
        inquiry.setPreferredDate(getStringValue(requestData, "preferredDate"));
        inquiry.setAdditionalInfo(getStringValue(requestData, "additionalInfo"));
        inquiry.setMessage(getStringValue(requestData, "message"));
        
        // selectedCourses JSON 처리
        Object selectedCourses = requestData.get("selectedCourses");
        if (selectedCourses != null) {
            if (selectedCourses instanceof String) {
                inquiry.setSelectedCourses((String) selectedCourses);
            } else {
                // List나 다른 객체인 경우 JSON 문자열로 변환
                try {
                    inquiry.setSelectedCourses(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(selectedCourses));
                } catch (Exception e) {
                    System.err.println("selectedCourses JSON 변환 실패: " + e.getMessage());
                }
            }
        }
        
        // 상담 내용 체크박스들 (services 배열 처리)
        Object services = requestData.get("services");
        if (services instanceof List) {
            List<?> serviceList = (List<?>) services;
            inquiry.setPurchaseInquiry(serviceList.contains("purchaseInquiry"));
            inquiry.setSchoolVisit(serviceList.contains("schoolVisit"));
            inquiry.setCareerExperience(serviceList.contains("careerExperience"));
            inquiry.setBoothEntrustment(serviceList.contains("boothEntrustment"));
            inquiry.setOtherInquiry(serviceList.contains("other"));
        } else {
            // 개별 필드로 전송된 경우
            inquiry.setPurchaseInquiry(getBooleanValue(requestData, "purchaseInquiry"));
            inquiry.setSchoolVisit(getBooleanValue(requestData, "schoolVisit"));
            inquiry.setCareerExperience(getBooleanValue(requestData, "careerExperience"));
            inquiry.setBoothEntrustment(getBooleanValue(requestData, "boothEntrustment"));
            inquiry.setOtherInquiry(getBooleanValue(requestData, "other"));
        }
        inquiry.setOtherText(getStringValue(requestData, "otherText"));
        
        // 동의 사항 (여러 가능한 필드명 체크)
        Boolean privacyAgreed = getBooleanValue(requestData, "privacyAgreed");
        if (!privacyAgreed) {
            privacyAgreed = getBooleanValue(requestData, "privacyAgreement");
        }
        if (!privacyAgreed) {
            privacyAgreed = true; // 제출 시 동의한 것으로 간주
        }
        inquiry.setPrivacyAgreed(privacyAgreed);
        inquiry.setContactAgreed(true); // 문의 자체가 연락 동의
        inquiry.setMarketingAgreed(getBooleanValue(requestData, "marketingAgreed"));
        
        return saveInquiry(inquiry);
    }
    
    /**
     * Map에서 String 값을 안전하게 추출하는 헬퍼 메서드
     */
    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;
        if (value instanceof String) return (String) value;
        // Integer, Long 등 다른 타입을 String으로 변환
        return value.toString();
    }
    
    /**
     * Map에서 Boolean 값을 안전하게 추출하는 헬퍼 메서드
     */
    private Boolean getBooleanValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return false;
        if (value instanceof Boolean) return (Boolean) value;
        if (value instanceof String) return Boolean.parseBoolean((String) value);
        return false;
    }
}