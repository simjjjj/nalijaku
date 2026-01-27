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
     */
    @Transactional
    public void reorderLessons(Long courseId, List<com.nallijaku.backend.dto.LessonReorderRequest.OrderItem> orders) {
        for (com.nallijaku.backend.dto.LessonReorderRequest.OrderItem item : orders) {
            Lesson lesson = lessonRepository.findById(item.getId())
                    .orElseThrow(() -> new LessonNotFoundException("콘텐츠를 찾을 수 없습니다: ID " + item.getId()));
            
            // courseId 검증
            if (!lesson.getCourseId().equals(courseId)) {
                throw new IllegalArgumentException("해당 강좌의 콘텐츠가 아닙니다: ID " + item.getId());
            }
            
            lesson.setOrder(item.getOrder());
            lessonRepository.save(lesson);
        }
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
