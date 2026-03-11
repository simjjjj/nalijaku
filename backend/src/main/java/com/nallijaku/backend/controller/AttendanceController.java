package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.*;
import com.nallijaku.backend.entity.Attendance;
import com.nallijaku.backend.entity.InstructorClassGroup;
import com.nallijaku.backend.repository.AttendanceRepository;
import com.nallijaku.backend.repository.InstructorClassGroupRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 출근 관리 컨트롤러
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
public class AttendanceController {
    
    @Autowired
    private AttendanceRepository attendanceRepository;
    
    @Autowired
    private InstructorClassGroupRepository instructorClassGroupRepository;
    
    /**
     * 출근 체크
     * POST /api/attendances
     */
    @PostMapping("/attendances")
    @Transactional
    public ResponseEntity<ApiResponse<AttendanceResponse>> checkIn(
            @Valid @RequestBody AttendanceCheckInRequest request) {
        
        Attendance attendance = new Attendance(
            request.getInstructorId(),
            request.getCourseGroupId(),
            request.getCheckInTime(),
            request.getLatitude(),
            request.getLongitude()
        );
        
        Attendance savedAttendance = attendanceRepository.save(attendance);
        
        AttendanceResponse response = new AttendanceResponse(
            savedAttendance.getId(),
            savedAttendance.getInstructorId(),
            savedAttendance.getCourseGroupId(),
            savedAttendance.getCheckInTime(),
            savedAttendance.getStatus()
        );
        
        return ResponseEntity.ok(ApiResponse.success("출근 체크가 완료되었습니다.", response));
    }
    
    /**
     * 퇴근 체크
     * PUT /api/attendances/{attendanceId}
     */
    @PutMapping("/attendances/{attendanceId}")
    @Transactional
    public ResponseEntity<ApiResponse<AttendanceResponse>> checkOut(
            @PathVariable Long attendanceId,
            @Valid @RequestBody AttendanceCheckOutRequest request) {
        
        return attendanceRepository.findById(attendanceId)
                .map(attendance -> {
                    attendance.setCheckOutTime(request.getCheckOutTime());
                    attendance.setStatus(Attendance.AttendanceStatus.COMPLETED);
                    Attendance updatedAttendance = attendanceRepository.save(attendance);
                    
                    AttendanceResponse response = new AttendanceResponse(
                        updatedAttendance.getId(),
                        updatedAttendance.getInstructorId(),
                        updatedAttendance.getCourseGroupId(),
                        updatedAttendance.getCheckInTime(),
                        updatedAttendance.getStatus()
                    );
                    
                    return ResponseEntity.ok(ApiResponse.success("퇴근 체크가 완료되었습니다.", response));
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 출근 이력 조회
     * GET /api/instructors/{instructorId}/attendances
     */
    @GetMapping("/instructors/{instructorId}/attendances")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getAttendances(
            @PathVariable Long instructorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Attendance.AttendanceStatus status) {
        
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
        
        List<Attendance> attendances;
        if (status != null) {
            attendances = attendanceRepository.findByInstructorIdAndDateRangeAndStatus(
                instructorId, startDateTime, endDateTime, status);
        } else {
            attendances = attendanceRepository.findByInstructorIdAndDateRange(
                instructorId, startDateTime, endDateTime);
        }
        
        List<AttendanceResponse> responses = attendances.stream()
                .map(attendance -> {
                    // 학교명 조회 (강의 그룹에서)
                    String schoolName = instructorClassGroupRepository.findById(attendance.getCourseGroupId())
                            .map(InstructorClassGroup::getSchoolName)
                            .orElse("알 수 없음");
                    
                    return new AttendanceResponse(
                        attendance.getId(),
                        attendance.getCheckInTime().toLocalDate(),
                        schoolName,
                        attendance.getCheckInTime().toLocalTime(),
                        attendance.getCheckOutTime() != null ? attendance.getCheckOutTime().toLocalTime() : null,
                        attendance.getStatus(),
                        attendance.getPayment()
                    );
                })
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success("출근 이력 조회 성공", responses));
    }
}