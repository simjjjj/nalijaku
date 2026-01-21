package com.nallijaku.backend.repository;

import com.nallijaku.backend.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 차시 Repository
 */
@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    
    /**
     * 강좌 ID로 차시 목록 조회 (순서대로)
     */
    List<Lesson> findByCourseIdOrderByOrderAsc(Long courseId);
    
    /**
     * 강좌 ID와 차시 번호로 조회
     */
    Optional<Lesson> findByCourseIdAndOrder(Long courseId, Integer order);
    
    /**
     * 강좌 ID로 차시 삭제
     */
    void deleteByCourseId(Long courseId);
}
