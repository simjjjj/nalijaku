package com.nallijaku.backend.repository;

import com.nallijaku.backend.entity.LearningMaterial;
import com.nallijaku.backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LearningMaterialRepository extends JpaRepository<LearningMaterial, Long> {
    
    // 카테고리별 학습자료 조회
    List<LearningMaterial> findByCategory(Category category);
    
    // 강사별 학습자료 조회
    List<LearningMaterial> findByInstructor(String instructor);
    
    // 난이도별 학습자료 조회
    List<LearningMaterial> findByLevel(String level);
    
    // 제목으로 검색
    List<LearningMaterial> findByTitleContaining(String title);
    
    // 카테고리와 난이도로 검색
    List<LearningMaterial> findByCategoryAndLevel(Category category, String level);
    
    // 모든 강사 목록 조회 (중복 제거)
    @Query("SELECT DISTINCT l.instructor FROM LearningMaterial l ORDER BY l.instructor")
    List<String> findAllInstructors();
    
    // 최근 등록된 학습자료 조회
    List<LearningMaterial> findTop10ByOrderByCreatedAtDesc();
    
    // 카테고리 ID로 학습자료 개수 조회
    long countByCategoryId(Long categoryId);
    
    // 순서대로 정렬된 모든 학습자료 조회
    @Query("SELECT l FROM LearningMaterial l ORDER BY " +
           "CASE WHEN l.displayOrder IS NULL THEN 1 ELSE 0 END, " +
           "l.displayOrder ASC, l.createdAt ASC")
    List<LearningMaterial> findAllOrderByDisplayOrder();
    
    // 카테고리별 순서대로 정렬된 학습자료 조회
    @Query("SELECT l FROM LearningMaterial l WHERE l.category = :category ORDER BY " +
           "CASE WHEN l.displayOrder IS NULL THEN 1 ELSE 0 END, " +
           "l.displayOrder ASC, l.createdAt ASC")
    List<LearningMaterial> findByCategoryOrderByDisplayOrder(Category category);
    
    // 같은 코스에 속한 학습자료 조회 (순서대로)
    @Query("SELECT l FROM LearningMaterial l WHERE l.course.id = :courseId ORDER BY " +
           "CASE WHEN l.orderInCourse IS NULL THEN 1 ELSE 0 END, " +
           "l.orderInCourse ASC, l.createdAt ASC")
    List<LearningMaterial> findByCourseIdOrderByOrderInCourse(@Param("courseId") Long courseId);
}
