package com.nallijaku.backend.repository;

import com.nallijaku.backend.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 출근 관리 Repository
 */
@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    
    /**
     * 강사별 출근 이력 조회 (기간별)
     */
    @Query("SELECT a FROM Attendance a WHERE a.instructorId = :instructorId " +
           "AND a.checkInTime >= :startDate AND a.checkInTime <= :endDate " +
           "ORDER BY a.checkInTime DESC")
    List<Attendance> findByInstructorIdAndDateRange(@Param("instructorId") Long instructorId,
                                                   @Param("startDate") LocalDateTime startDate,
                                                   @Param("endDate") LocalDateTime endDate);
    
    /**
     * 강사별 출근 이력 조회 (상태별)
     */
    @Query("SELECT a FROM Attendance a WHERE a.instructorId = :instructorId " +
           "AND a.checkInTime >= :startDate AND a.checkInTime <= :endDate " +
           "AND a.status = :status ORDER BY a.checkInTime DESC")
    List<Attendance> findByInstructorIdAndDateRangeAndStatus(@Param("instructorId") Long instructorId,
                                                            @Param("startDate") LocalDateTime startDate,
                                                            @Param("endDate") LocalDateTime endDate,
                                                            @Param("status") Attendance.AttendanceStatus status);
    
    /**
     * 강사별 월별 출근 이력 조회
     */
    @Query("SELECT a FROM Attendance a WHERE a.instructorId = :instructorId " +
           "AND YEAR(a.checkInTime) = :year AND MONTH(a.checkInTime) = :month " +
           "ORDER BY a.checkInTime")
    List<Attendance> findByInstructorIdAndYearAndMonth(@Param("instructorId") Long instructorId,
                                                      @Param("year") Integer year,
                                                      @Param("month") Integer month);
}