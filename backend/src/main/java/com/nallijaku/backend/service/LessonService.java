package com.nallijaku.backend.service;

import com.nallijaku.backend.dto.LessonCreateRequest;
import com.nallijaku.backend.dto.LessonResponse;
import com.nallijaku.backend.entity.Lesson;
import com.nallijaku.backend.exception.LessonNotFoundException;
import com.nallijaku.backend.repository.LessonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 콘텐츠 서비스
 */
@Service
@Transactional(readOnly = true)
public class LessonService {
    
    // 허용되는 콘텐츠 타입
    private static final List<String> ALLOWED_TYPES = List.of("이론", "실습", "게임", "토론", "수료증");
    
    @Autowired
    private LessonRepository lessonRepository;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    /**
     * 콘텐츠 타입 검증
     */
    private void validateLessonType(String type) {
        if (type != null && !ALLOWED_TYPES.contains(type)) {
            throw new IllegalArgumentException(
                "유효하지 않은 콘텐츠 타입입니다. 허용되는 타입: " + String.join(", ", ALLOWED_TYPES)
            );
        }
    }
    
    /**
     * 강좌의 콘텐츠 목록 조회
     */
    public List<LessonResponse> getLessonsByCourseId(Long courseId) {
        return lessonRepository.findByCourseIdOrderByOrderAsc(courseId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 허용되는 콘텐츠 타입 목록 조회
     */
    public List<String> getAllowedLessonTypes() {
        return new java.util.ArrayList<>(ALLOWED_TYPES);
    }
    
    /**
     * 강좌의 다음 순서 번호 조회
     */
    private Integer getNextOrder(Long courseId) {
        List<Lesson> lessons = lessonRepository.findByCourseIdOrderByOrderAsc(courseId);
        if (lessons.isEmpty()) {
            return 1;
        }
        return lessons.get(lessons.size() - 1).getOrder() + 1;
    }
    
    /**
     * 콘텐츠 생성
     */
    @Transactional
    public LessonResponse createLesson(Long courseId, LessonCreateRequest request, MultipartFile pdfFile) {
        // 타입 검증
        validateLessonType(request.getType());
        
        // order가 없으면 자동으로 마지막 순서로 추가
        Integer order = request.getOrder();
        if (order == null) {
            order = getNextOrder(courseId);
        }
        
        // 로그: 요청 정보
        System.out.println("=== 콘텐츠 생성 시작 ===");
        System.out.println("courseId: " + courseId);
        System.out.println("order: " + order + (request.getOrder() == null ? " (자동 할당)" : ""));
        System.out.println("materials: " + request.getMaterials());
        System.out.println("description: " + request.getDescription());
        System.out.println("type: " + request.getType());
        
        // PDF 파일 업로드
        String pdfUrl = null;
        if (pdfFile != null && !pdfFile.isEmpty()) {
            System.out.println("PDF 파일 수신: " + pdfFile.getOriginalFilename());
            System.out.println("파일 크기: " + pdfFile.getSize() + " bytes");
            System.out.println("파일 타입: " + pdfFile.getContentType());
            pdfUrl = fileStorageService.storeFile(pdfFile, "lessons");
            System.out.println("저장된 PDF URL: " + pdfUrl);
        } else {
            System.out.println("PDF 파일 없음 (pdfFile is " + (pdfFile == null ? "null" : "empty") + ")");
        }
        
        // 엔티티 생성
        Lesson lesson = new Lesson();
        lesson.setCourseId(courseId);
        lesson.setOrder(order);
        lesson.setMaterials(request.getMaterials());
        lesson.setDescription(request.getDescription());
        lesson.setPdfUrl(pdfUrl);
        lesson.setType(request.getType() != null ? request.getType() : "이론"); // type 설정
        
        // 저장
        Lesson savedLesson = lessonRepository.save(lesson);
        System.out.println("콘텐츠 저장 완료 - ID: " + savedLesson.getId() + ", order: " + savedLesson.getOrder() + ", pdfUrl: " + savedLesson.getPdfUrl() + ", type: " + savedLesson.getType());
        System.out.println("=== 콘텐츠 생성 완료 ===");
        
        return toResponse(savedLesson);
    }
    
    /**
     * 콘텐츠 수정
     */
    @Transactional
    public LessonResponse updateLesson(Long courseId, Integer order, LessonCreateRequest request, MultipartFile pdfFile) {
        // 타입 검증
        validateLessonType(request.getType());
        
        Lesson lesson = lessonRepository.findByCourseIdAndOrder(courseId, order)
                .orElseThrow(() -> new LessonNotFoundException(courseId, order));
        
        // PDF 파일 업데이트 (새 파일이 있는 경우)
        if (pdfFile != null && !pdfFile.isEmpty()) {
            String pdfUrl = fileStorageService.storeFile(pdfFile, "lessons");
            lesson.setPdfUrl(pdfUrl);
        }
        
        // 정보 업데이트
        lesson.setMaterials(request.getMaterials());
        lesson.setDescription(request.getDescription());
        if (request.getType() != null) {
            lesson.setType(request.getType());
        }
        if (request.getOrder() != null && !request.getOrder().equals(order)) {
            lesson.setOrder(request.getOrder());
        }
        
        Lesson updatedLesson = lessonRepository.save(lesson);
        
        return toResponse(updatedLesson);
    }
    
    /**
     * 콘텐츠 순서 변경 (드래그 앤 드롭)
     * 
     * 중복 방지 전략:
     * 1단계: 모든 레슨을 임시 음수 순서로 변경 (중복 회피)
     * 2단계: 최종 순서로 업데이트
     */
    @Transactional
    public void reorderLessons(Long courseId, List<com.nallijaku.backend.dto.LessonReorderRequest.OrderItem> orders) {
        // 1. Null 및 빈 배열 검증
        if (orders == null || orders.isEmpty()) {
            throw new IllegalArgumentException("순서 정보가 비어있습니다");
        }
        
        // 2. 로깅 추가
        System.out.println("=== 레슨 순서 변경 시작 ===");
        System.out.println("courseId: " + courseId);
        System.out.println("orders 개수: " + orders.size());
        
        // 3. 중복 검증을 위한 Set
        java.util.Set<Long> idSet = new java.util.HashSet<>();
        java.util.Set<Integer> orderSet = new java.util.HashSet<>();
        
        // 4. 검증 및 레슨 조회
        java.util.List<Lesson> lessonsToUpdate = new java.util.ArrayList<>();
        
        for (com.nallijaku.backend.dto.LessonReorderRequest.OrderItem item : orders) {
            // ID null 체크
            if (item.getId() == null) {
                throw new IllegalArgumentException("콘텐츠 ID가 null입니다");
            }
            
            // Order null 체크
            if (item.getOrder() == null) {
                throw new IllegalArgumentException("순서 값이 null입니다 (ID: " + item.getId() + ")");
            }
            
            // Order 음수 체크
            if (item.getOrder() < 1) {
                throw new IllegalArgumentException("순서는 1 이상이어야 합니다 (ID: " + item.getId() + ", Order: " + item.getOrder() + ")");
            }
            
            // ID 중복 체크
            if (!idSet.add(item.getId())) {
                throw new IllegalArgumentException("중복된 콘텐츠 ID가 있습니다: " + item.getId());
            }
            
            // Order 중복 체크
            if (!orderSet.add(item.getOrder())) {
                throw new IllegalArgumentException("중복된 순서 값이 있습니다: " + item.getOrder());
            }
            
            // 레슨 조회
            Lesson lesson = lessonRepository.findById(item.getId())
                    .orElseThrow(() -> new LessonNotFoundException("콘텐츠를 찾을 수 없습니다: ID " + item.getId()));
            
            // courseId 검증
            if (!lesson.getCourseId().equals(courseId)) {
                throw new IllegalArgumentException("해당 강좌의 콘텐츠가 아닙니다: ID " + item.getId() + " (강좌 ID: " + lesson.getCourseId() + " != " + courseId + ")");
            }
            
            lessonsToUpdate.add(lesson);
        }
        
        // 5. 1단계: 모든 레슨을 임시 음수 순서로 변경 (유니크 제약조건 회피)
        System.out.println("1단계: 임시 순서로 변경");
        for (int i = 0; i < lessonsToUpdate.size(); i++) {
            Lesson lesson = lessonsToUpdate.get(i);
            int tempOrder = -(i + 1); // -1, -2, -3, ...
            System.out.println("  ID " + lesson.getId() + " -> 임시 순서 " + tempOrder);
            lesson.setOrder(tempOrder);
            lessonRepository.save(lesson);
        }
        
        // 6. flush하여 DB에 반영
        lessonRepository.flush();
        
        // 7. 2단계: 최종 순서로 업데이트
        System.out.println("2단계: 최종 순서로 변경");
        for (int i = 0; i < orders.size(); i++) {
            com.nallijaku.backend.dto.LessonReorderRequest.OrderItem item = orders.get(i);
            Lesson lesson = lessonsToUpdate.get(i);
            System.out.println("  ID " + lesson.getId() + " -> 최종 순서 " + item.getOrder());
            lesson.setOrder(item.getOrder());
            lessonRepository.save(lesson);
        }
        
        System.out.println("=== 레슨 순서 변경 완료 ===");
    }
    
    /**
     * 콘텐츠 삭제
     */
    @Transactional
    public void deleteLesson(Long courseId, Integer order) {
        Lesson lesson = lessonRepository.findByCourseIdAndOrder(courseId, order)
                .orElseThrow(() -> new LessonNotFoundException(courseId, order));
        
        lessonRepository.delete(lesson);
    }
    
    /**
     * Entity -> Response DTO 변환
     */
    private LessonResponse toResponse(Lesson lesson) {
        return new LessonResponse(
                lesson.getId(),
                lesson.getOrder(),
                lesson.getMaterials(),
                lesson.getDescription(),
                lesson.getPdfUrl(),
                lesson.getType()
        );
    }
}
