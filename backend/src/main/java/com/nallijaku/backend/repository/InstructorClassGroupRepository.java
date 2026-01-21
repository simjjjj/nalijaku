package com.nallijaku.backend.repository;

import com.nallijaku.backend.entity.InstructorClassGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InstructorClassGroupRepository extends JpaRepository<InstructorClassGroup, Long> {
    
    /**
     * 특정 강사의 모든 강의 그룹 조회
     */
    @Query("SELECT DISTINCT icg FROM InstructorClassGroup icg " +
           "LEFT JOIN FETCH icg.courses c " +
           "LEFT JOIN FETCH c.learningMaterial lm " +
           "LEFT JOIN FETCH lm.category " +
           "WHERE icg.instructor.id = :instructorId " +
           "ORDER BY icg.createdAt DESC")
    List<InstructorClassGroup> findByInstructorIdWithCourses(@Param("instructorId") Long instructorId);
    
    /**
     * 특정 강사의 강의 그룹 개수 조회
     */
    long countByInstructorId(Long instructorId);
}
