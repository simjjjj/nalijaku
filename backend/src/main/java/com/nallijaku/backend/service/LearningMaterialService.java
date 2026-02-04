package com.nallijaku.backend.service;

import com.nallijaku.backend.entity.LearningMaterial;
import com.nallijaku.backend.entity.Category;
import com.nallijaku.backend.repository.LearningMaterialRepository;
import com.nallijaku.backend.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class LearningMaterialService {
    
    private static final Logger log = LoggerFactory.getLogger(LearningMaterialService.class);

    @Autowired
    private LearningMaterialRepository learningMaterialRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private com.nallijaku.backend.repository.CourseRepository courseRepository;
    
    @Autowired
    private LessonService lessonService;
    
    @Autowired
    private com.nallijaku.backend.repository.InstructorCourseRepository instructorCourseRepository;

    @Transactional(readOnly = true)
    public List<LearningMaterial> getAllMaterials() {
        List<LearningMaterial> materials = learningMaterialRepository.findAll();
        materials.forEach(this::loadLessons);
        return materials;
    }

    @Transactional(readOnly = true)
    public Optional<LearningMaterial> getMaterialById(Long id) {
        Optional<LearningMaterial> material = learningMaterialRepository.findById(id);
        material.ifPresent(this::loadLessonsAndCourseMaterials);
        return material;
    }
    
    private void loadLessons(LearningMaterial material) {
        material.setLessons(lessonService.getLessonsByCourseId(material.getId()));
    }
    
    private void loadLessonsAndCourseMaterials(LearningMaterial material) {
        // 차시 목록 로드
        material.setLessons(lessonService.getLessonsByCourseId(material.getId()));
        
        // 같은 코스에 속한 학습자료 목록 로드
        if (material.getCourse() != null) {
            List<LearningMaterial> courseMaterials = learningMaterialRepository
                .findByCourseIdOrderByOrderInCourse(material.getCourse().getId());
            
            // 순환 참조 방지를 위해 간단한 DTO로 변환
            List<com.nallijaku.backend.dto.LearningMaterialResponse> materialResponses = courseMaterials.stream()
                .map(m -> {
                    com.nallijaku.backend.dto.LearningMaterialResponse response = 
                        new com.nallijaku.backend.dto.LearningMaterialResponse();
                    response.setId(m.getId());
                    response.setTitle(m.getTitle());
                    response.setSubtitle(m.getSubtitle());
                    response.setDuration(m.getDuration());
                    response.setPrice(m.getPrice());
                    response.setImage(m.getImage());
                    response.setOrderInCourse(m.getOrderInCourse());
                    return response;
                })
                .collect(java.util.stream.Collectors.toList());
            
            // LearningMaterial에 임시로 저장 (transient 필드 사용)
            material.setCourseMaterials(materialResponses);
        }
    }

    @Transactional(readOnly = true)
    public List<LearningMaterial> getMaterialsByCategory(String categoryIdentifier) {
        if ("전체".equals(categoryIdentifier) || "ALL".equalsIgnoreCase(categoryIdentifier)) {
            return getAllMaterials();
        }
        
        try {
            Long categoryId = Long.parseLong(categoryIdentifier);
            Optional<Category> category = categoryRepository.findById(categoryId);
            if (category.isPresent()) {
                return learningMaterialRepository.findByCategory(category.get());
            }
        } catch (NumberFormatException e) {
        }
        
        Optional<Category> category = categoryRepository.findByName(categoryIdentifier);
        if (category.isPresent()) {
            return learningMaterialRepository.findByCategory(category.get());
        }
        
        return List.of();
    }

    @Transactional(readOnly = true)
    public List<LearningMaterial> getMaterialsByInstructor(String instructor) {
        return learningMaterialRepository.findByInstructor(instructor);
    }

    @Transactional(readOnly = true)
    public List<LearningMaterial> getMaterialsByLevel(String level) {
        return learningMaterialRepository.findByLevel(level);
    }

    @Transactional(readOnly = true)
    public List<LearningMaterial> searchMaterialsByTitle(String title) {
        return learningMaterialRepository.findByTitleContaining(title);
    }

    @Transactional(readOnly = true)
    public List<LearningMaterial> getMaterialsByCategoryAndLevel(String categoryIdentifier, String level) {
        try {
            Long categoryId = Long.parseLong(categoryIdentifier);
            Optional<Category> category = categoryRepository.findById(categoryId);
            if (category.isPresent()) {
                return learningMaterialRepository.findByCategoryAndLevel(category.get(), level);
            }
        } catch (NumberFormatException e) {
        }
        
        Optional<Category> category = categoryRepository.findByName(categoryIdentifier);
        if (category.isPresent()) {
            return learningMaterialRepository.findByCategoryAndLevel(category.get(), level);
        }
        
        return List.of();
    }

    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAllByOrderByDisplayOrderAsc();
    }

    @Transactional(readOnly = true)
    public List<String> getAllInstructors() {
        return learningMaterialRepository.findAllInstructors();
    }

    @Transactional(readOnly = true)
    public List<LearningMaterial> getRecentMaterials() {
        return learningMaterialRepository.findTop10ByOrderByCreatedAtDesc();
    }

    public LearningMaterial saveMaterial(LearningMaterial material) {
        return learningMaterialRepository.save(material);
    }

    public LearningMaterial updateMaterial(Long id, LearningMaterial updatedMaterial) {
        Optional<LearningMaterial> existingMaterial = learningMaterialRepository.findById(id);
        if (existingMaterial.isPresent()) {
            LearningMaterial material = existingMaterial.get();
            
            if (updatedMaterial.getCategory() != null && updatedMaterial.getCategory().getId() != null) {
                Optional<Category> category = categoryRepository.findById(updatedMaterial.getCategory().getId());
                category.ifPresent(material::setCategory);
            }
            
            material.setImage(updatedMaterial.getImage());
            material.setAlt(updatedMaterial.getAlt());
            material.setInstructor(updatedMaterial.getInstructor());
            material.setTitle(updatedMaterial.getTitle());
            material.setSubtitle(updatedMaterial.getSubtitle());
            material.setDescription(updatedMaterial.getDescription());
            material.setPrice(updatedMaterial.getPrice());
            material.setDuration(updatedMaterial.getDuration());
            material.setLevel(updatedMaterial.getLevel());
            
            return learningMaterialRepository.save(material);
        }
        throw new RuntimeException("학습자료를 찾을 수 없습니다. ID: " + id);
    }
    
    public LearningMaterial updateMaterialFromRequest(Long id, com.nallijaku.backend.dto.LearningMaterialUpdateRequest request) {
        log.debug("=== updateMaterialFromRequest 시작 ===");
        log.debug("ID: {}", id);
        log.debug("category: {}", request.getCategory());
        log.debug("courseId: {}", request.getCourseId());
        log.debug("orderInCourse: {}", request.getOrderInCourse());
        
        LearningMaterial material = learningMaterialRepository.findById(id)
            .orElseThrow(() -> new com.nallijaku.backend.exception.LearningMaterialNotFoundException(id));
        
        // 카테고리 처리 (단순화)
        if (request.getCategory() != null && !request.getCategory().trim().isEmpty()) {
            Optional<Category> category = categoryRepository.findByName(request.getCategory().trim());
            if (category.isPresent()) {
                material.setCategory(category.get());
                log.debug("카테고리 설정: {} (id={})", category.get().getName(), category.get().getId());
            } else {
                throw new IllegalArgumentException("카테고리를 찾을 수 없습니다: " + request.getCategory());
            }
        } else {
            throw new IllegalArgumentException("카테고리는 필수입니다");
        }
        
        // 코스 처리 (선택적)
        if (request.getCourseId() != null) {
            Optional<com.nallijaku.backend.entity.Course> course = courseRepository.findById(request.getCourseId());
            if (course.isPresent()) {
                material.setCourse(course.get());
                log.debug("코스 설정: {} (id={})", course.get().getTitle(), course.get().getId());
            } else {
                log.warn("코스를 찾을 수 없습니다: {}", request.getCourseId());
                material.setCourse(null);
            }
        } else {
            material.setCourse(null);
        }
        material.setOrderInCourse(request.getOrderInCourse());
        
        material.setImage(request.getImage());
        material.setAlt(request.getAlt());
        material.setInstructor(request.getInstructor());
        material.setTitle(request.getTitle());
        material.setSubtitle(request.getSubtitle());
        material.setDescription(request.getDescription());
        material.setPrice(request.getPrice());
        material.setDuration(request.getDuration());
        material.setLevel(request.getLevel());
        
        // 강의계획서 PDF 처리 (선택사항)
        if (request.getSyllabusPdf() != null) {
            material.setSyllabusPdf(request.getSyllabusPdf());
            log.debug("강의계획서 PDF 설정: {}", request.getSyllabusPdf());
        }
        
        LearningMaterial saved = learningMaterialRepository.save(material);
        log.debug("저장 완료: category_id={}, course_id={}", 
            saved.getCategory().getId(), 
            saved.getCourse() != null ? saved.getCourse().getId() : null);
        
        return saved;
    }

    public void deleteMaterial(Long id) {
        if (!learningMaterialRepository.existsById(id)) {
            throw new com.nallijaku.backend.exception.LearningMaterialNotFoundException(id);
        }
        
        // 1. instructor_courses에서 해당 학습자료를 참조하는 레코드 삭제
        List<com.nallijaku.backend.entity.InstructorCourse> instructorCourses = 
            instructorCourseRepository.findByLearningMaterialId(id);
        
        if (!instructorCourses.isEmpty()) {
            log.info("학습자료 ID {}를 참조하는 {} 개의 instructor_courses 레코드 삭제", id, instructorCourses.size());
            instructorCourseRepository.deleteAll(instructorCourses);
        }
        
        // 2. 학습자료 삭제
        learningMaterialRepository.deleteById(id);
        log.info("학습자료 ID {} 삭제 완료", id);
    }

    @Transactional(readOnly = true)
    public long getTotalCount() {
        return learningMaterialRepository.count();
    }
    
    /**
     * 학습자료 순서 변경
     */
    public void reorderMaterials(List<com.nallijaku.backend.dto.MaterialOrderRequest.OrderItem> orders) {
        log.info("=== 학습자료 순서 변경 시작 ===");
        log.info("변경할 항목 수: {}", orders.size());
        
        for (com.nallijaku.backend.dto.MaterialOrderRequest.OrderItem item : orders) {
            LearningMaterial material = learningMaterialRepository.findById(item.getId())
                    .orElseThrow(() -> new com.nallijaku.backend.exception.LearningMaterialNotFoundException(item.getId()));
            
            material.setDisplayOrder(item.getOrder());
            learningMaterialRepository.save(material);
            
            log.debug("학습자료 ID {} 순서 변경: {}", item.getId(), item.getOrder());
        }
        
        log.info("학습자료 순서 변경 완료");
    }
    
    /**
     * 순서대로 정렬된 모든 학습자료 조회
     */
    @Transactional(readOnly = true)
    public List<LearningMaterial> getAllMaterialsOrderByDisplayOrder() {
        List<LearningMaterial> materials = learningMaterialRepository.findAllOrderByDisplayOrder();
        materials.forEach(this::loadLessons);
        return materials;
    }
}
