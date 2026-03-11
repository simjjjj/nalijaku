package com.nallijaku.backend.repository;

import com.nallijaku.backend.entity.Settlement;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 정산 관리 Repository
 */
@Repository
public interface SettlementRepository extends JpaRepository<Settlement, Long> {
    
    /**
     * 강사별 특정 년월 정산 조회
     */
    Optional<Settlement> findByInstructorIdAndYearAndMonth(Long instructorId, Integer year, Integer month);
    
    /**
     * 강사별 정산 이력 조회 (최신순)
     */
    @Query("SELECT s FROM Settlement s WHERE s.instructorId = :instructorId " +
           "ORDER BY s.year DESC, s.month DESC")
    List<Settlement> findByInstructorIdOrderByYearDescMonthDesc(@Param("instructorId") Long instructorId);
    
    /**
     * 강사별 정산 이력 조회 (제한된 개수) - Pageable 사용
     */
    @Query("SELECT s FROM Settlement s WHERE s.instructorId = :instructorId " +
           "ORDER BY s.year DESC, s.month DESC")
    List<Settlement> findByInstructorIdWithLimit(@Param("instructorId") Long instructorId, 
                                                Pageable pageable);
}