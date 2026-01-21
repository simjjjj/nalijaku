package com.nallijaku.backend.repository;

import com.nallijaku.backend.entity.Instructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 강사 Repository
 */
@Repository
public interface InstructorRepository extends JpaRepository<Instructor, Long> {
    
    /**
     * 지역별 강사 조회
     */
    List<Instructor> findByRegion(String region);
    
    /**
     * Featured 강사 조회 (배너용)
     */
    Optional<Instructor> findByIsFeaturedTrue();
    
    /**
     * userId로 강사 조회
     */
    Optional<Instructor> findByUserId(Long userId);
}
