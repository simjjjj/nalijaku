package com.nallijaku.backend.repository;

import com.nallijaku.backend.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    
    // 카테고리별 코스 조회
    List<Course> findByCategory(String category);
    
    // 카테고리별 코스 조회 (표시 순서대로)
    List<Course> findByCategoryOrderByDisplayOrderAsc(String category);
    
    // 모든 코스 조회 (표시 순서대로)
    List<Course> findAllByOrderByDisplayOrderAsc();
    
    // 강사별 코스 조회
    List<Course> findByInstructor(String instructor);
    
    // 난이도별 코스 조회
    List<Course> findByDifficulty(String difficulty);
}
