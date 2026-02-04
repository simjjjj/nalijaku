package com.nallijaku.backend.controller;

import com.nallijaku.backend.entity.LearningMaterial;
import com.nallijaku.backend.dto.LearningMaterialResponse;
import com.nallijaku.backend.service.LearningMaterialService;
import com.nallijaku.backend.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/resources")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
public class LearningMaterialController {

    @Autowired
    private LearningMaterialService learningMaterialService;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @Autowired
    private com.nallijaku.backend.repository.CategoryRepository categoryRepository;

    /**
     * 모든 학습자료 조회 (필터링 지원)
     * GET /api/resources
     * GET /api/resources?category=진로
     * GET /api/resources?instructor=유한상 강사
     * GET /api/resources?level=초급
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllMaterials(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String instructor,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String title) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<LearningMaterial> materials;
            
            if (category != null && !category.isEmpty()) {
                materials = learningMaterialService.getMaterialsByCategory(category);
            } else if (instructor != null && !instructor.isEmpty()) {
                materials = learningMaterialService.getMaterialsByInstructor(instructor);
            } else if (level != null && !level.isEmpty()) {
                materials = learningMaterialService.getMaterialsByLevel(level);
            } else if (title != null && !title.isEmpty()) {
                materials = learningMaterialService.searchMaterialsByTitle(title);
            } else {
                // displayOrder로 정렬된 목록 조회
                materials = learningMaterialService.getAllMaterialsOrderByDisplayOrder();
            }
            
            // Entity를 DTO로 변환
            List<LearningMaterialResponse> materialResponses = materials.stream()
                .map(LearningMaterialResponse::new)
                .collect(Collectors.toList());
            
            response.put("success", true);
            response.put("message", "학습자료 목록 조회 성공");
            response.put("data", materialResponses);
            response.put("count", materialResponses.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "학습자료 목록 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 특정 학습자료 조회
     * GET /api/resources/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getMaterialById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<LearningMaterial> material = learningMaterialService.getMaterialById(id);
            
            if (material.isPresent()) {
                LearningMaterialResponse materialResponse = new LearningMaterialResponse(material.get());
                
                response.put("success", true);
                response.put("message", "학습자료 조회 성공");
                response.put("data", materialResponse);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "해당 ID의 학습자료를 찾을 수 없습니다.");
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "학습자료 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 카테고리 목록 조회 (계층형 구조)
     * GET /api/resources/categories
     */
    @GetMapping("/categories")
    public ResponseEntity<Map<String, Object>> getAllCategories() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<com.nallijaku.backend.entity.Category> categories = learningMaterialService.getAllCategories();
            
            // 프론트엔드 요구사항에 맞게 변환
            List<Map<String, Object>> formattedCategories = categories.stream()
                .map(category -> {
                    Map<String, Object> categoryMap = new HashMap<>();
                    categoryMap.put("id", category.getId());
                    categoryMap.put("name", category.getName());
                    categoryMap.put("displayOrder", category.getDisplayOrder());
                    return categoryMap;
                })
                .collect(java.util.stream.Collectors.toList());
            
            response.put("success", true);
            response.put("message", "카테고리 목록 조회 성공");
            response.put("categories", formattedCategories);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "카테고리 목록 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 강사 목록 조회
     * GET /api/resources/instructors
     */
    @GetMapping("/instructors")
    public ResponseEntity<Map<String, Object>> getAllInstructors() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<String> instructors = learningMaterialService.getAllInstructors();
            
            response.put("success", true);
            response.put("message", "강사 목록 조회 성공");
            response.put("data", instructors);
            response.put("count", instructors.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "강사 목록 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 최근 학습자료 조회
     * GET /api/resources/recent
     */
    @GetMapping("/recent")
    public ResponseEntity<Map<String, Object>> getRecentMaterials() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<LearningMaterial> materials = learningMaterialService.getRecentMaterials();
            
            // Entity를 DTO로 변환
            List<LearningMaterialResponse> materialResponses = materials.stream()
                .map(LearningMaterialResponse::new)
                .collect(Collectors.toList());
            
            response.put("success", true);
            response.put("message", "최근 학습자료 조회 성공");
            response.put("data", materialResponses);
            response.put("count", materialResponses.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "최근 학습자료 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 서브카테고리별 학습자료 조회
     * GET /api/resources/subcategories?subCategory=배송
     */
    @GetMapping("/subcategories")
    public ResponseEntity<Map<String, Object>> getMaterialsBySubCategory(
            @RequestParam(required = false) String subCategory) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<LearningMaterial> materials;
            
            if (subCategory != null && !subCategory.isEmpty()) {
                materials = learningMaterialService.getMaterialsByCategory(subCategory);
            } else {
                materials = learningMaterialService.getAllMaterials();
            }
            
            // Entity를 DTO로 변환
            List<LearningMaterialResponse> materialResponses = materials.stream()
                .map(LearningMaterialResponse::new)
                .collect(Collectors.toList());
            
            response.put("success", true);
            response.put("message", "학습자료 목록 조회 성공");
            response.put("data", materialResponses);
            response.put("count", materialResponses.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "학습자료 목록 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 학습자료 총 개수 조회
     * GET /api/resources/count
     */
    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> getTotalCount() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            long count = learningMaterialService.getTotalCount();
            
            response.put("success", true);
            response.put("message", "학습자료 총 개수 조회 성공");
            response.put("count", count);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "학습자료 총 개수 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 이미지 업로드 (관리자용)
     * POST /api/resources/upload-image
     */
    @PostMapping("/upload-image")
    public ResponseEntity<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 파일 검증
            if (file.isEmpty()) {
                response.put("success", false);
                response.put("message", "파일이 비어있습니다.");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 이미지 파일 확인
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                response.put("success", false);
                response.put("message", "이미지 파일만 업로드 가능합니다.");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 파일 크기 제한 (10MB)
            if (file.getSize() > 10 * 1024 * 1024) {
                response.put("success", false);
                response.put("message", "파일 크기는 10MB를 초과할 수 없습니다.");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 파일 저장
            String filePath = fileStorageService.storeLearningMaterialImage(file);
            
            response.put("success", true);
            response.put("message", "이미지가 업로드되었습니다.");
            response.put("filePath", filePath);
            response.put("fileName", file.getOriginalFilename());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "이미지 업로드 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 강의계획서 PDF 업로드 (관리자용)
     * POST /api/resources/upload-pdf
     */
    @PostMapping("/upload-pdf")
    public ResponseEntity<Map<String, Object>> uploadPdf(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 파일 검증
            if (file.isEmpty()) {
                response.put("success", false);
                response.put("message", "파일이 비어있습니다.");
                return ResponseEntity.badRequest().body(response);
            }
            
            // PDF 파일 저장
            String filePath = fileStorageService.storeSyllabusPdf(file);
            
            response.put("success", true);
            response.put("message", "PDF 업로드 성공");
            response.put("filePath", filePath);
            response.put("fileName", file.getOriginalFilename());
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "PDF 업로드 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 학습자료 등록 (관리자용) - 이미지 포함
     * POST /api/resources
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createMaterial(
            @RequestParam("file") MultipartFile file,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("title") String title,
            @RequestParam(value = "subtitle", required = false) String subtitle,
            @RequestParam("description") String description,
            @RequestParam("instructor") String instructor,
            @RequestParam(value = "price", defaultValue = "0") Integer price,
            @RequestParam("duration") String duration,
            @RequestParam("level") String level) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 카테고리 조회
            com.nallijaku.backend.entity.Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("유효하지 않은 카테고리 ID입니다: " + categoryId));
            
            // 이미지 업로드
            String imagePath = fileStorageService.storeLearningMaterialImage(file);
            
            // 학습자료 생성
            LearningMaterial material = new LearningMaterial();
            material.setCategory(category);
            material.setImage(imagePath);
            material.setAlt(title); // alt는 title과 동일하게
            material.setInstructor(instructor);
            material.setTitle(title);
            material.setSubtitle(subtitle);
            material.setDescription(description);
            material.setPrice(price);
            material.setDuration(duration);
            material.setLevel(level);
            
            LearningMaterial savedMaterial = learningMaterialService.saveMaterial(material);
            
            response.put("success", true);
            response.put("message", "학습자료가 등록되었습니다.");
            response.put("data", savedMaterial);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "학습자료 등록 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 학습자료 등록 (JSON 방식 - 이미지 URL만 전달)
     * POST /api/resources/json
     */
    @PostMapping("/json")
    public ResponseEntity<Map<String, Object>> createMaterialJson(@Valid @RequestBody LearningMaterial material) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            LearningMaterial savedMaterial = learningMaterialService.saveMaterial(material);
            
            response.put("success", true);
            response.put("message", "학습자료가 등록되었습니다.");
            response.put("data", savedMaterial);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "학습자료 등록 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 학습자료 수정 (관리자용)
     * PUT /api/resources/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateMaterial(
            @PathVariable Long id,
            @Valid @RequestBody com.nallijaku.backend.dto.LearningMaterialUpdateRequest request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            LearningMaterial updatedMaterial = learningMaterialService.updateMaterialFromRequest(id, request);
            LearningMaterialResponse materialResponse = new LearningMaterialResponse(updatedMaterial);
            
            response.put("success", true);
            response.put("message", "학습자료가 수정되었습니다");
            response.put("data", materialResponse);
            
            return ResponseEntity.ok(response);
            
        } catch (com.nallijaku.backend.exception.LearningMaterialNotFoundException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("code", "RESOURCE_NOT_FOUND");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "학습자료 수정 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 학습자료 삭제 (관리자용) - 이미지 파일도 함께 삭제
     * DELETE /api/resources/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteMaterial(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 학습자료 조회
            Optional<LearningMaterial> material = learningMaterialService.getMaterialById(id);
            
            if (material.isPresent()) {
                // 이미지 파일 삭제
                String imagePath = material.get().getImage();
                if (imagePath != null && !imagePath.isEmpty()) {
                    try {
                        fileStorageService.deleteFile(imagePath);
                    } catch (Exception e) {
                        // 이미지 삭제 실패해도 계속 진행
                        System.err.println("이미지 삭제 실패: " + e.getMessage());
                    }
                }
                
                // 학습자료 삭제
                learningMaterialService.deleteMaterial(id);
                
                response.put("success", true);
                response.put("message", "학습자료가 삭제되었습니다");
                
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "학습자료를 찾을 수 없습니다");
                response.put("code", "RESOURCE_NOT_FOUND");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
        } catch (com.nallijaku.backend.exception.LearningMaterialNotFoundException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("code", "RESOURCE_NOT_FOUND");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "학습자료 삭제 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    // ==================== 콘텐츠 관련 API ====================
    
    @Autowired
    private com.nallijaku.backend.service.LessonService lessonService;
    
    /**
     * 콘텐츠 타입 목록 조회
     * GET /api/resources/lesson-types
     */
    @GetMapping("/lesson-types")
    public ResponseEntity<Map<String, Object>> getLessonTypes() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<String> types = lessonService.getAllowedLessonTypes();
            
            response.put("success", true);
            response.put("message", "콘텐츠 타입 목록 조회 성공");
            response.put("data", types);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "콘텐츠 타입 목록 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 강좌의 콘텐츠 목록 조회
     * GET /api/resources/{resourceId}/lessons
     */
    @GetMapping("/{resourceId}/lessons")
    public ResponseEntity<Map<String, Object>> getLessons(@PathVariable Long resourceId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<com.nallijaku.backend.dto.LessonResponse> lessons = lessonService.getLessonsByCourseId(resourceId);
            
            response.put("success", true);
            response.put("message", "콘텐츠 목록 조회 성공");
            response.put("data", lessons);
            response.put("count", lessons.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "콘텐츠 목록 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 콘텐츠 생성 (관리자용)
     * POST /api/resources/{resourceId}/lessons
     * 
     * order 필드는 선택사항 - 없으면 자동으로 마지막 순서로 추가됨
     */
    @PostMapping("/{resourceId}/lessons")
    public ResponseEntity<Map<String, Object>> createLesson(
            @PathVariable Long resourceId,
            @RequestParam(value = "order", required = false) Integer order,
            @RequestParam(value = "materials", required = false, defaultValue = "") String materials,
            @RequestParam("description") String description,
            @RequestParam(value = "type", required = false, defaultValue = "이론") String type,
            @RequestParam(value = "pdfFile", required = false) MultipartFile pdfFile) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 로그 추가
            System.out.println("=== Controller 파라미터 수신 ===");
            System.out.println("resourceId: " + resourceId);
            System.out.println("order: " + order + (order == null ? " (자동 할당)" : ""));
            System.out.println("materials: " + materials);
            System.out.println("description: " + description);
            System.out.println("type: " + type);
            System.out.println("pdfFile: " + (pdfFile != null ? pdfFile.getOriginalFilename() : "null"));
            
            // DTO 생성
            com.nallijaku.backend.dto.LessonCreateRequest request = new com.nallijaku.backend.dto.LessonCreateRequest();
            request.setOrder(order); // null일 수 있음
            request.setMaterials(materials);
            request.setDescription(description);
            request.setType(type);
            
            com.nallijaku.backend.dto.LessonResponse lesson = lessonService.createLesson(resourceId, request, pdfFile);
            
            response.put("success", true);
            response.put("message", "콘텐츠가 생성되었습니다.");
            response.put("data", lesson);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "콘텐츠 생성 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 콘텐츠 순서 변경 (드래그 앤 드롭)
     * PATCH /api/resources/{resourceId}/lessons/reorder
     * 
     * Request Body:
     * {
     *   "orders": [
     *     { "id": 1, "order": 1 },
     *     { "id": 3, "order": 2 },
     *     { "id": 2, "order": 3 }
     *   ]
     * }
     */
    @PatchMapping("/{resourceId}/lessons/reorder")
    public ResponseEntity<Map<String, Object>> reorderLessons(
            @PathVariable Long resourceId,
            @Valid @RequestBody com.nallijaku.backend.dto.LessonReorderRequest request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 요청 로깅
            System.out.println("=== Controller: 레슨 순서 변경 요청 ===");
            System.out.println("resourceId: " + resourceId);
            System.out.println("request: " + request);
            System.out.println("orders: " + (request.getOrders() != null ? request.getOrders().size() : "null"));
            
            if (request.getOrders() != null) {
                for (com.nallijaku.backend.dto.LessonReorderRequest.OrderItem item : request.getOrders()) {
                    System.out.println("  - ID: " + item.getId() + ", Order: " + item.getOrder());
                }
            }
            
            lessonService.reorderLessons(resourceId, request.getOrders());
            
            response.put("success", true);
            response.put("message", "콘텐츠 순서가 변경되었습니다");
            
            return ResponseEntity.ok(response);
            
        } catch (com.nallijaku.backend.exception.LessonNotFoundException e) {
            System.err.println("레슨을 찾을 수 없음: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("code", "NOT_FOUND");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (IllegalArgumentException e) {
            System.err.println("잘못된 요청: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("code", "BAD_REQUEST");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            System.err.println("순서 변경 중 예외 발생: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "순서 변경 중 오류가 발생했습니다: " + e.getMessage());
            response.put("code", "INTERNAL_ERROR");
            response.put("error", e.getClass().getName());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 콘텐츠 수정 (관리자용)
     * PUT /api/resources/{resourceId}/lessons/{order}
     */
    @PutMapping("/{resourceId}/lessons/{order}")
    public ResponseEntity<Map<String, Object>> updateLesson(
            @PathVariable Long resourceId,
            @PathVariable Integer order,
            @RequestParam(value = "newOrder", required = false) Integer newOrder,
            @RequestParam(value = "materials", required = false, defaultValue = "") String materials,
            @RequestParam("description") String description,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "pdfFile", required = false) MultipartFile pdfFile) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // DTO 생성
            com.nallijaku.backend.dto.LessonCreateRequest request = new com.nallijaku.backend.dto.LessonCreateRequest();
            request.setOrder(newOrder != null ? newOrder : order);
            request.setMaterials(materials);
            request.setDescription(description);
            request.setType(type);
            
            com.nallijaku.backend.dto.LessonResponse lesson = lessonService.updateLesson(resourceId, order, request, pdfFile);
            
            response.put("success", true);
            response.put("message", "콘텐츠가 수정되었습니다.");
            response.put("data", lesson);
            
            return ResponseEntity.ok(response);
            
        } catch (com.nallijaku.backend.exception.LessonNotFoundException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "콘텐츠 수정 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 콘텐츠 삭제 (관리자용)
     * DELETE /api/resources/{resourceId}/lessons/{order}
     */
    @DeleteMapping("/{resourceId}/lessons/{order}")
    public ResponseEntity<Map<String, Object>> deleteLesson(
            @PathVariable Long resourceId,
            @PathVariable Integer order) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            lessonService.deleteLesson(resourceId, order);
            
            response.put("success", true);
            response.put("message", "콘텐츠가 삭제되었습니다.");
            
            return ResponseEntity.ok(response);
            
        } catch (com.nallijaku.backend.exception.LessonNotFoundException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "콘텐츠 삭제 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 학습자료 순서 변경 (드래그 앤 드롭)
     * PATCH /api/resources/reorder
     * Authorization: Bearer {admin_token}
     * 
     * Request Body:
     * {
     *   "orders": [
     *     { "id": 1, "order": 1 },
     *     { "id": 3, "order": 2 },
     *     { "id": 2, "order": 3 }
     *   ]
     * }
     */
    @PatchMapping("/reorder")
    public ResponseEntity<Map<String, Object>> reorderMaterials(
            @Valid @RequestBody com.nallijaku.backend.dto.MaterialOrderRequest request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            learningMaterialService.reorderMaterials(request.getOrders());
            
            response.put("success", true);
            response.put("message", "강의 순서가 변경되었습니다");
            
            return ResponseEntity.ok(response);
            
        } catch (com.nallijaku.backend.exception.LearningMaterialNotFoundException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("code", "NOT_FOUND");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "순서 변경 중 오류가 발생했습니다: " + e.getMessage());
            response.put("code", "INTERNAL_ERROR");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
