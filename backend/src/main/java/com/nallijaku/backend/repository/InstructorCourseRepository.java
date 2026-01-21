package com.nallijaku.backend.repository;

import com.nallijaku.backend.entity.InstructorCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InstructorCourseRepository extends JpaRepository<InstructorCourse, Long> {
    
    /**
     * 특정 강사에게 할당된 모든 강의 조회
     */
    @Query("SELECT ic FROM InstructorCourse ic " +
           "JOIN FETCH ic.learningMaterial lm " +
           "LEFT JOIN FETCH lm.category " +
           "WHERE ic.instructor.id = :instructorId " +
           "ORDER BY ic.assignedAt DESC")
    List<InstructorCourse> findByInstructorId(@Param("instructorId") Long instructorId);
    
    /**
     * 특정 강사-강의 조합이 이미 존재하는지 확인
     */
    boolean existsByInstructorIdAndLearningMaterialId(Long instructorId, Long learningMaterialId);
    
    /**
     * 특정 강사의 특정 강의 할당 삭제
     */
    void deleteByInstructorIdAndLearningMaterialId(Long instructorId, Long learningMaterialId);
    
    /**
     * 특정 강사의 모든 강의 할당 삭제
     */
    void deleteByInstructorId(Long instructorId);
    
    /**
     * 특정 학습자료를 참조하는 모든 강의 할당 조회
     */
    List<InstructorCourse> findByLearningMaterialId(Long learningMaterialId);
}
