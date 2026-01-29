package com.nallijaku.backend.service;

import com.nallijaku.backend.dto.InquiryCreateRequest;
import com.nallijaku.backend.dto.InquiryResponse;
import com.nallijaku.backend.entity.Course;
import com.nallijaku.backend.entity.Inquiry;
import com.nallijaku.backend.entity.InquiryCourse;
import com.nallijaku.backend.entity.User;
import com.nallijaku.backend.repository.CourseRepository;
import com.nallijaku.backend.repository.InquiryRepository;
import com.nallijaku.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class InquiryService {
    
    private static final Logger log = LoggerFactory.getLogger(InquiryService.class);
    
    @Autowired
    private InquiryRepository inquiryRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CourseRepository courseRepository;
    
    /**
     * 문의 생성
     */
    public InquiryResponse createInquiry(Long userId, InquiryCreateRequest request) {
        log.info("문의 생성 시작 - userId: {}", userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        Inquiry inquiry = new Inquiry();
        inquiry.setUser(user);
        inquiry.setOrganizationName(request.getOrganizationName());
        inquiry.setContactPerson(request.getContactPerson());
        inquiry.setPhone(request.getPhone());
        inquiry.setEmail(request.getEmail());
        inquiry.setStudentCount(request.getStudentCount());
        inquiry.setPreferredDate(request.getPreferredDate());
        inquiry.setMessage(request.getMessage());
        inquiry.setStatus(Inquiry.InquiryStatus.PENDING);
        
        // 코스 연결 및 세부 정보 저장
        for (Long courseId : request.getCourseIds()) {
            Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("코스를 찾을 수 없습니다: " + courseId));
            
            InquiryCourse inquiryCourse = new InquiryCourse();
            inquiryCourse.setInquiry(inquiry);
            inquiryCourse.setCourse(course);
            
            // courseDetails에서 해당 코스의 세부 정보 찾기
            if (request.getCourseDetails() != null) {
                request.getCourseDetails().stream()
                    .filter(detail -> detail.getCourseId().equals(courseId))
                    .findFirst()
                    .ifPresent(detail -> {
                        // selectedModules를 JSON 문자열로 변환
                        if (detail.getSelectedModules() != null && !detail.getSelectedModules().isEmpty()) {
                            try {
                                String modulesJson = new com.fasterxml.jackson.databind.ObjectMapper()
                                    .writeValueAsString(detail.getSelectedModules());
                                inquiryCourse.setSelectedModules(modulesJson);
                            } catch (Exception e) {
                                log.error("모듈 JSON 변환 실패", e);
                            }
                        }
                        inquiryCourse.setDroneOption(detail.getDroneOption());
                        inquiryCourse.setDroneQuantity(detail.getDroneQuantity() != null ? detail.getDroneQuantity() : 0);
                    });
            }
            
            inquiry.getInquiryCourses().add(inquiryCourse);
        }
        
        Inquiry saved = inquiryRepository.save(inquiry);
        log.info("문의 생성 완료 - inquiryId: {}", saved.getId());
        
        return InquiryResponse.fromEntity(saved);
    }
    
    /**
     * 내 문의 목록 조회
     */
    @Transactional(readOnly = true)
    public List<InquiryResponse> getMyInquiries(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        
        List<Inquiry> inquiries = inquiryRepository.findByUserOrderByCreatedAtDesc(user);
        return inquiries.stream()
            .map(InquiryResponse::fromEntity)
            .collect(Collectors.toList());
    }
    
    /**
     * 모든 문의 목록 조회 (관리자용)
     */
    @Transactional(readOnly = true)
    public List<InquiryResponse> getAllInquiries() {
        List<Inquiry> inquiries = inquiryRepository.findAllByOrderByCreatedAtDesc();
        return inquiries.stream()
            .map(InquiryResponse::fromEntity)
            .collect(Collectors.toList());
    }
    
    /**
     * 문의 상세 조회
     */
    @Transactional(readOnly = true)
    public InquiryResponse getInquiry(Long id) {
        Inquiry inquiry = inquiryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("문의를 찾을 수 없습니다"));
        return InquiryResponse.fromEntity(inquiry);
    }
    
    /**
     * 문의 상태 변경
     */
    public InquiryResponse updateStatus(Long id, String status) {
        log.info("문의 상태 변경 - inquiryId: {}, status: {}", id, status);
        
        Inquiry inquiry = inquiryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("문의를 찾을 수 없습니다"));
        
        try {
            Inquiry.InquiryStatus newStatus = Inquiry.InquiryStatus.valueOf(status.toUpperCase());
            inquiry.setStatus(newStatus);
            Inquiry saved = inquiryRepository.save(inquiry);
            
            log.info("문의 상태 변경 완료 - inquiryId: {}", id);
            return InquiryResponse.fromEntity(saved);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("유효하지 않은 상태값입니다: " + status);
        }
    }
    
    /**
     * 문의 삭제
     */
    public void deleteInquiry(Long id) {
        log.info("문의 삭제 시작 - inquiryId: {}", id);
        
        Inquiry inquiry = inquiryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("문의를 찾을 수 없습니다"));
        
        inquiryRepository.delete(inquiry);
        
        log.info("문의 삭제 완료 - inquiryId: {}", id);
    }
}
