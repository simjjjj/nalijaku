package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.ApiResponse;
import com.nallijaku.backend.dto.InquiryResponse;
import com.nallijaku.backend.service.InquiryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 관리자용 교육 도입 문의 컨트롤러
 */
@RestController
@RequestMapping("/admin/inquiries")
public class AdminInquiryController {
    
    private static final Logger log = LoggerFactory.getLogger(AdminInquiryController.class);
    
    @Autowired
    private InquiryService inquiryService;
    
    /**
     * 모든 문의 목록 조회
     * GET /admin/inquiries
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<InquiryResponse>>> getAllInquiries() {
        log.info("모든 문의 목록 조회 (관리자)");
        
        List<InquiryResponse> inquiries = inquiryService.getAllInquiries();
        
        return ResponseEntity.ok(new ApiResponse<>(
            true,
            "문의 목록을 조회했습니다",
            inquiries
        ));
    }
    
    /**
     * 문의 상세 조회
     * GET /admin/inquiries/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InquiryResponse>> getInquiry(@PathVariable Long id) {
        log.info("문의 상세 조회 - inquiryId: {}", id);
        
        InquiryResponse inquiry = inquiryService.getInquiry(id);
        
        return ResponseEntity.ok(new ApiResponse<>(
            true,
            "문의를 조회했습니다",
            inquiry
        ));
    }
    
    /**
     * 문의 상태 변경
     * PUT /admin/inquiries/{id}/status?status={상태값}
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<InquiryResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        
        log.info("문의 상태 변경 - inquiryId: {}, status: {}", id, status);
        
        InquiryResponse response = inquiryService.updateStatus(id, status);
        
        return ResponseEntity.ok(new ApiResponse<>(
            true,
            "문의 상태가 변경되었습니다",
            response
        ));
    }
    
    /**
     * 문의 삭제
     * DELETE /admin/inquiries/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteInquiry(@PathVariable Long id) {
        log.info("문의 삭제 - inquiryId: {}", id);
        
        inquiryService.deleteInquiry(id);
        
        return ResponseEntity.ok(new ApiResponse<>(
            true,
            "문의가 삭제되었습니다",
            null
        ));
    }
}
