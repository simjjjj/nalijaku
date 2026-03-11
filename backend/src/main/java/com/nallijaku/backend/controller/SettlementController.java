package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.ApiResponse;
import com.nallijaku.backend.dto.SettlementHistoryResponse;
import com.nallijaku.backend.dto.SettlementResponse;
import com.nallijaku.backend.entity.Attendance;
import com.nallijaku.backend.entity.InstructorClassGroup;
import com.nallijaku.backend.entity.Settlement;
import com.nallijaku.backend.repository.AttendanceRepository;
import com.nallijaku.backend.repository.InstructorClassGroupRepository;
import com.nallijaku.backend.repository.SettlementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 정산 관리 컨트롤러
 */
@RestController
@RequestMapping("")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
public class SettlementController {
    
    private static final Logger logger = LoggerFactory.getLogger(SettlementController.class);
    
    @Autowired
    private SettlementRepository settlementRepository;
    
    @Autowired
    private AttendanceRepository attendanceRepository;
    
    @Autowired
    private InstructorClassGroupRepository instructorClassGroupRepository;
    
    /**
     * 월별 정산 내역 조회
     * GET /api/instructors/{instructorId}/settlements
     */
    @GetMapping("/instructors/{instructorId}/settlements")
    public ResponseEntity<ApiResponse<SettlementResponse>> getMonthlySettlement(
            @PathVariable Long instructorId,
            @RequestParam Integer year,
            @RequestParam Integer month) {
        
        logger.info("월별 정산 내역 조회 요청 - instructorId: {}, year: {}, month: {}", instructorId, year, month);
        
        try {
            // 해당 월의 출근 기록 조회
            List<Attendance> attendances = attendanceRepository.findByInstructorIdAndYearAndMonth(
                instructorId, year, month);
            
            logger.info("출근 기록 조회 결과 - 건수: {}", attendances.size());
            
            // 정산 항목 생성
            List<SettlementResponse.SettlementItem> items = new ArrayList<>();
            int totalAmount = 0;
            
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            
            for (Attendance attendance : attendances) {
                if (attendance.getCheckOutTime() != null) {
                    // 근무 시간 계산
                    Duration duration = Duration.between(attendance.getCheckInTime(), attendance.getCheckOutTime());
                    int hours = (int) duration.toHours();
                    
                    // 학교명 조회
                    String schoolName = instructorClassGroupRepository.findById(attendance.getCourseGroupId())
                            .map(InstructorClassGroup::getSchoolName)
                            .orElse("알 수 없음");
                    
                    // 정산 금액 계산 (시간당 50,000원 가정)
                    int amount = hours * 50000;
                    totalAmount += amount;
                    
                    SettlementResponse.SettlementItem item = new SettlementResponse.SettlementItem(
                        attendance.getCheckInTime().format(dateFormatter),
                        schoolName,
                        attendance.getCheckInTime().format(timeFormatter),
                        attendance.getCheckOutTime().format(timeFormatter),
                        hours,
                        amount
                    );
                    items.add(item);
                }
            }
            
            // 정산 정보 조회 또는 생성
            Settlement settlement = settlementRepository.findByInstructorIdAndYearAndMonth(
                instructorId, year, month).orElse(null);
            
            Settlement.SettlementStatus status = settlement != null ? 
                settlement.getStatus() : Settlement.SettlementStatus.PENDING;
            
            SettlementResponse response = new SettlementResponse(
                year, month, totalAmount, status, 
                settlement != null ? settlement.getPaidAt() : null, 
                items
            );
            
            logger.info("월별 정산 내역 조회 성공 - totalAmount: {}, items: {}", totalAmount, items.size());
            return ResponseEntity.ok(ApiResponse.success("월별 정산 내역 조회 성공", response));
            
        } catch (Exception e) {
            logger.error("월별 정산 내역 조회 중 오류 발생", e);
            throw e;
        }
    }
    
    /**
     * 정산 이력 조회
     * GET /api/instructors/{instructorId}/settlement-history
     */
    @GetMapping("/instructors/{instructorId}/settlement-history")
    public ResponseEntity<ApiResponse<List<SettlementHistoryResponse>>> getSettlementHistory(
            @PathVariable Long instructorId,
            @RequestParam(defaultValue = "12") Integer limit) {
        
        logger.info("정산 이력 조회 요청 - instructorId: {}, limit: {}", instructorId, limit);
        
        try {
            List<Settlement> settlements = settlementRepository.findByInstructorIdWithLimit(
                instructorId, PageRequest.of(0, limit));
            
            logger.info("정산 이력 조회 결과 - 건수: {}", settlements.size());
            
            List<SettlementHistoryResponse> responses = settlements.stream()
                    .map(settlement -> new SettlementHistoryResponse(
                        settlement.getYear(),
                        settlement.getMonth(),
                        settlement.getTotalAmount(),
                        settlement.getStatus(),
                        settlement.getPaidAt()
                    ))
                    .collect(Collectors.toList());
            
            logger.info("정산 이력 조회 성공 - 응답 건수: {}", responses.size());
            return ResponseEntity.ok(ApiResponse.success("정산 이력 조회 성공", responses));
            
        } catch (Exception e) {
            logger.error("정산 이력 조회 중 오류 발생", e);
            throw e;
        }
    }
    
    /**
     * 디버깅용 간단한 정산 테스트 엔드포인트
     * GET /api/instructors/{instructorId}/settlement-test
     */
    @GetMapping("/instructors/{instructorId}/settlement-test")
    public ResponseEntity<ApiResponse<String>> testSettlement(@PathVariable Long instructorId) {
        logger.info("정산 테스트 요청 - instructorId: {}", instructorId);
        
        try {
            // 1. 테이블 존재 확인
            long settlementCount = settlementRepository.count();
            long attendanceCount = attendanceRepository.count();
            
            // 2. 해당 강사의 데이터 확인
            List<Settlement> settlements = settlementRepository.findByInstructorIdOrderByYearDescMonthDesc(instructorId);
            List<Attendance> attendances = attendanceRepository.findByInstructorIdAndYearAndMonth(instructorId, 2026, 2);
            
            String result = String.format(
                "테스트 결과:\n" +
                "- 전체 정산 데이터: %d건\n" +
                "- 전체 출근 데이터: %d건\n" +
                "- 강사 %d의 정산 데이터: %d건\n" +
                "- 강사 %d의 2026년 2월 출근 데이터: %d건",
                settlementCount, attendanceCount, instructorId, settlements.size(), instructorId, attendances.size()
            );
            
            logger.info("정산 테스트 결과: {}", result);
            return ResponseEntity.ok(ApiResponse.success("테스트 완료", result));
            
        } catch (Exception e) {
            logger.error("정산 테스트 중 오류 발생", e);
            return ResponseEntity.ok(ApiResponse.error("테스트 실패: " + e.getMessage()));
        }
    }
}