package com.nallijaku.backend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nallijaku.backend.dto.InstructorCreateRequest;
import com.nallijaku.backend.dto.InstructorDetailResponse;
import com.nallijaku.backend.dto.InstructorResponse;
import com.nallijaku.backend.entity.Instructor;
import com.nallijaku.backend.entity.User;
import com.nallijaku.backend.exception.InstructorNotFoundException;
import com.nallijaku.backend.repository.InstructorRepository;
import com.nallijaku.backend.repository.InstructorCourseRepository;
import com.nallijaku.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 강사 서비스
 */
@Service
@Transactional(readOnly = true)
public class InstructorService {
    
    @Autowired
    private InstructorRepository instructorRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @Autowired
    private com.nallijaku.backend.repository.InstructorClassGroupRepository instructorClassGroupRepository;
    
    @Autowired
    private InstructorCourseRepository instructorCourseRepository;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 전체 또는 지역별 강사 목록 조회 (기본 정보만)
     */
    public List<InstructorResponse> getInstructors(String region) {
        if (region == null || region.equals("전체")) {
            return instructorRepository.findAll().stream()
                    .map(this::toResponse)
                    .collect(Collectors.toList());
        }
        return instructorRepository.findByRegion(region).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 전체 또는 지역별 강사 목록 조회 (상세 정보 포함)
     */
    public List<InstructorDetailResponse> getInstructorsWithDetail(String region) {
        if (region == null || region.equals("전체")) {
            return instructorRepository.findAll().stream()
                    .map(this::toDetailResponse)
                    .collect(Collectors.toList());
        }
        return instructorRepository.findByRegion(region).stream()
                .map(this::toDetailResponse)
                .collect(Collectors.toList());
    }
    /**
     * Featured 강사 조회 (배너용)
     */
    public InstructorResponse getFeaturedInstructor() {
        return instructorRepository.findByIsFeaturedTrue()
                .map(this::toResponse)
                .orElse(null);
    }
    
    /**
     * 강사 상세 정보 조회
     */
    public InstructorDetailResponse getInstructorDetail(Long id) {
        Instructor instructor = instructorRepository.findById(id)
                .orElseThrow(() -> new InstructorNotFoundException(id));
        return toDetailResponse(instructor);
    }
    
    /**
     * userId로 강사 상세 정보 조회
     */
    public InstructorDetailResponse getInstructorByUserId(Long userId) {
        Instructor instructor = instructorRepository.findByUserId(userId)
                .orElse(null);
        
        // instructor가 없으면 기본 정보만 반환
        if (instructor == null) {
            InstructorDetailResponse response = new InstructorDetailResponse();
            response.setId(null);
            response.setName("강사");
            response.setProfileDescription("");
            response.setImageUrl(null);
            return response;
        }
        
        return toDetailResponse(instructor);
    }
    
    /**
     * 강사 계좌 정보 업데이트
     */
    @Transactional
    public InstructorDetailResponse updateBankInfo(Long instructorId, String bankName, String accountNumber) {
        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new InstructorNotFoundException(instructorId));
        
        instructor.setBankName(bankName);
        instructor.setAccountNumber(accountNumber);
        
        Instructor updatedInstructor = instructorRepository.save(instructor);
        return toDetailResponse(updatedInstructor);
    }
    
    /**
     * Entity -> Response DTO 변환
     */
    private InstructorResponse toResponse(Instructor instructor) {
        return new InstructorResponse(
                instructor.getId(),
                instructor.getUserId(),
                instructor.getName(),
                instructor.getRegion(),
                instructor.getCategory(),
                instructor.getSubtitle(),
                instructor.getImageUrl(),
                instructor.getHourlyRate(),
                instructor.getBankName(),
                instructor.getAccountNumber(),
                instructor.getIsFeatured()
        );
    }
    
    /**
     * Entity -> DetailResponse DTO 변환
     */
    private InstructorDetailResponse toDetailResponse(Instructor instructor) {
        System.out.println("=== toDetailResponse 시작 ===");
        System.out.println("DB에서 읽은 education: " + instructor.getEducation());
        System.out.println("DB에서 읽은 certificates: " + instructor.getCertificates());
        System.out.println("DB에서 읽은 experience: " + instructor.getExperience());
        System.out.println("DB에서 읽은 awards: " + instructor.getAwards());
        
        // User 정보 조회 (phone 정보를 위해)
        String phone = null;
        if (instructor.getUserId() != null) {
            phone = userRepository.findById(instructor.getUserId())
                    .map(User::getPhone)
                    .orElse(null);
        }
        
        List<InstructorDetailResponse.Education> education = parseJsonToList(
            instructor.getEducation(), 
            new TypeReference<List<InstructorDetailResponse.Education>>() {}
        );
        List<InstructorDetailResponse.Certificate> certificates = parseJsonToList(
            instructor.getCertificates(), 
            new TypeReference<List<InstructorDetailResponse.Certificate>>() {}
        );
        List<InstructorDetailResponse.Experience> experience = parseJsonToList(
            instructor.getExperience(), 
            new TypeReference<List<InstructorDetailResponse.Experience>>() {}
        );
        List<InstructorDetailResponse.Award> awards = parseJsonToList(
            instructor.getAwards(), 
            new TypeReference<List<InstructorDetailResponse.Award>>() {}
        );
        
        System.out.println("파싱된 education: " + education);
        System.out.println("파싱된 certificates: " + certificates);
        System.out.println("파싱된 experience: " + experience);
        System.out.println("파싱된 awards: " + awards);
        
        return new InstructorDetailResponse(
                instructor.getId(),
                instructor.getUserId(),
                instructor.getName(),
                instructor.getRegion(),
                instructor.getCategory(),
                instructor.getSubtitle(),
                instructor.getImageUrl(),
                instructor.getHourlyRate(),
                instructor.getBankName(),
                instructor.getAccountNumber(),
                phone,
                instructor.getProfileDescription(),
                instructor.getCurriculum(),
                education,
                certificates,
                experience,
                awards,
                instructor.getIsFeatured()
        );
    }
    
    /**
     * 강사 등록
     */
    @Transactional
    public InstructorDetailResponse createInstructor(InstructorCreateRequest request, MultipartFile image) {
        // 디버깅 로그
        System.out.println("=== 강사 등록 요청 수신 ===");
        System.out.println("name: " + request.getName());
        System.out.println("region: " + request.getRegion());
        System.out.println("subtitle: " + request.getSubtitle());
        System.out.println("profileDescription: " + request.getProfileDescription());
        System.out.println("curriculum: " + request.getCurriculum());
        System.out.println("education: " + request.getEducation());
        System.out.println("certificates: " + request.getCertificates());
        System.out.println("experience: " + request.getExperience());
        System.out.println("awards: " + request.getAwards());
        System.out.println("isFeatured: " + request.getIsFeatured());
        System.out.println("userId: " + request.getUserId());
        System.out.println("image: " + (image != null ? image.getOriginalFilename() : "null"));
        
        // userId가 제공된 경우 User 조회 및 중복 확인
        if (request.getUserId() != null) {
            // User 존재 확인
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다. ID: " + request.getUserId()));
            
            System.out.println("찾은 User: " + user.getEmail());
            
            // 이미 다른 강사에 연결되어 있는지 확인
            instructorRepository.findByUserId(request.getUserId()).ifPresent(existing -> {
                throw new RuntimeException("해당 사용자는 이미 다른 강사에 연결되어 있습니다.");
            });
        }
        
        // 이미지 업로드
        String imageUrl = fileStorageService.storeFile(image, "강사소개");
        
        // 엔티티 생성
        Instructor instructor = new Instructor();
        instructor.setName(request.getName());
        instructor.setRegion(request.getRegion());
        instructor.setCategory(request.getCategory());
        instructor.setSubtitle(request.getSubtitle());
        instructor.setImageUrl(imageUrl);
        instructor.setHourlyRate(request.getHourlyRate() != null ? request.getHourlyRate() : 0);
        instructor.setBankName(request.getBankName());
        instructor.setAccountNumber(request.getAccountNumber());
        instructor.setProfileDescription(request.getProfileDescription());
        instructor.setCurriculum(request.getCurriculum());
        instructor.setEducation(request.getEducation());
        instructor.setCertificates(request.getCertificates());
        instructor.setExperience(request.getExperience());
        instructor.setAwards(request.getAwards());
        instructor.setIsFeatured(request.getIsFeatured() != null ? request.getIsFeatured() : false);
        instructor.setUserId(request.getUserId());  // userId 설정
        
        // 저장
        Instructor savedInstructor = instructorRepository.save(instructor);
        
        System.out.println("=== 강사 저장 완료 ===");
        System.out.println("ID: " + savedInstructor.getId());
        System.out.println("저장된 userId: " + savedInstructor.getUserId());
        System.out.println("저장된 profileDescription: " + savedInstructor.getProfileDescription());
        System.out.println("저장된 education: " + savedInstructor.getEducation());
        System.out.println("저장된 certificates: " + savedInstructor.getCertificates());
        System.out.println("저장된 experience: " + savedInstructor.getExperience());
        System.out.println("저장된 awards: " + savedInstructor.getAwards());
        
        return toDetailResponse(savedInstructor);
    }
    
    /**
     * 강사 정보 수정
     */
    @Transactional
    public InstructorDetailResponse updateInstructor(Long id, InstructorCreateRequest request, MultipartFile image) {
        // 디버깅 로그
        System.out.println("=== 강사 수정 요청 수신 ===");
        System.out.println("ID: " + id);
        System.out.println("name: " + request.getName());
        System.out.println("region: " + request.getRegion());
        System.out.println("subtitle: " + request.getSubtitle());
        System.out.println("profileDescription: " + request.getProfileDescription());
        System.out.println("curriculum: " + request.getCurriculum());
        System.out.println("education: " + request.getEducation());
        System.out.println("certificates: " + request.getCertificates());
        System.out.println("experience: " + request.getExperience());
        System.out.println("awards: " + request.getAwards());
        System.out.println("isFeatured: " + request.getIsFeatured());
        System.out.println("userId: " + request.getUserId());
        System.out.println("image: " + (image != null ? image.getOriginalFilename() : "null"));
        
        Instructor instructor = instructorRepository.findById(id)
                .orElseThrow(() -> new InstructorNotFoundException(id));
        
        System.out.println("=== 수정 전 기존 데이터 ===");
        System.out.println("기존 userId: " + instructor.getUserId());
        System.out.println("기존 profileDescription: " + instructor.getProfileDescription());
        System.out.println("기존 education: " + instructor.getEducation());
        System.out.println("기존 certificates: " + instructor.getCertificates());
        System.out.println("기존 experience: " + instructor.getExperience());
        System.out.println("기존 awards: " + instructor.getAwards());
        
        // userId가 제공된 경우 User 조회 및 중복 확인
        if (request.getUserId() != null && !request.getUserId().equals(instructor.getUserId())) {
            // User 존재 확인
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다. ID: " + request.getUserId()));
            
            System.out.println("찾은 User: " + user.getEmail());
            
            // 이미 다른 강사에 연결되어 있는지 확인
            instructorRepository.findByUserId(request.getUserId()).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new RuntimeException("해당 사용자는 이미 다른 강사에 연결되어 있습니다.");
                }
            });
        }
        
        // 이미지 업데이트 (새 이미지가 있는 경우)
        if (image != null && !image.isEmpty()) {
            String imageUrl = fileStorageService.storeFile(image, "강사소개");
            instructor.setImageUrl(imageUrl);
        }
        
        // 정보 업데이트
        instructor.setName(request.getName());
        instructor.setRegion(request.getRegion());
        instructor.setCategory(request.getCategory());
        instructor.setSubtitle(request.getSubtitle());
        instructor.setHourlyRate(request.getHourlyRate() != null ? request.getHourlyRate() : 0);
        instructor.setBankName(request.getBankName());
        instructor.setAccountNumber(request.getAccountNumber());
        instructor.setProfileDescription(request.getProfileDescription());
        instructor.setCurriculum(request.getCurriculum());
        instructor.setEducation(request.getEducation());
        instructor.setCertificates(request.getCertificates());
        instructor.setExperience(request.getExperience());
        instructor.setAwards(request.getAwards());
        if (request.getIsFeatured() != null) {
            instructor.setIsFeatured(request.getIsFeatured());
        }
        if (request.getUserId() != null) {
            instructor.setUserId(request.getUserId());  // userId 업데이트
        }
        
        System.out.println("=== 수정 후 저장 전 데이터 ===");
        System.out.println("설정된 userId: " + instructor.getUserId());
        System.out.println("설정된 profileDescription: " + instructor.getProfileDescription());
        System.out.println("설정된 education: " + instructor.getEducation());
        System.out.println("설정된 certificates: " + instructor.getCertificates());
        System.out.println("설정된 experience: " + instructor.getExperience());
        System.out.println("설정된 awards: " + instructor.getAwards());
        
        Instructor updatedInstructor = instructorRepository.save(instructor);
        
        System.out.println("=== 강사 수정 완료 ===");
        System.out.println("저장된 userId: " + updatedInstructor.getUserId());
        System.out.println("저장된 profileDescription: " + updatedInstructor.getProfileDescription());
        System.out.println("저장된 education: " + updatedInstructor.getEducation());
        System.out.println("저장된 certificates: " + updatedInstructor.getCertificates());
        System.out.println("저장된 experience: " + updatedInstructor.getExperience());
        System.out.println("저장된 awards: " + updatedInstructor.getAwards());
        
        return toDetailResponse(updatedInstructor);
    }
    
    /**
     * 강사 삭제
     */
    @Transactional
    public void deleteInstructor(Long id) {
        Instructor instructor = instructorRepository.findById(id)
                .orElseThrow(() -> new InstructorNotFoundException(id));
        
        System.out.println("=== 강사 삭제 시작 ===");
        System.out.println("강사 ID: " + id);
        System.out.println("강사명: " + instructor.getName());
        
        // 연관된 강의 그룹 삭제 (cascade로 자동 삭제되지만 명시적으로 처리)
        List<com.nallijaku.backend.entity.InstructorClassGroup> classGroups = 
            instructorClassGroupRepository.findByInstructorIdWithCourses(id);
        
        if (!classGroups.isEmpty()) {
            System.out.println("연관된 강의 그룹 " + classGroups.size() + "개 삭제 중...");
            instructorClassGroupRepository.deleteAll(classGroups);
        }
        
        // 연관된 강의 할당 삭제 (구 방식)
        List<com.nallijaku.backend.entity.InstructorCourse> instructorCourses = 
            instructorCourseRepository.findByInstructorId(id);
        
        if (!instructorCourses.isEmpty()) {
            System.out.println("연관된 강의 할당 " + instructorCourses.size() + "개 삭제 중...");
            instructorCourseRepository.deleteAll(instructorCourses);
        }
        
        // 강사 삭제
        instructorRepository.delete(instructor);
        System.out.println("강사 삭제 완료");
    }
    
    /**
     * JSON 문자열을 객체 리스트로 파싱 (제네릭)
     */
    private <T> List<T> parseJsonToList(String json, TypeReference<List<T>> typeReference) {
        if (json == null || json.trim().isEmpty()) {
            System.out.println("JSON이 null 또는 비어있음");
            return new ArrayList<>();
        }
        try {
            System.out.println("JSON 파싱 시도: " + json);
            List<T> result = objectMapper.readValue(json, typeReference);
            System.out.println("파싱 성공: " + result);
            return result;
        } catch (Exception e) {
            System.err.println("JSON 파싱 실패: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
