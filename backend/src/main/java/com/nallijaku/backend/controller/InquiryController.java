package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.ApiResponse;
import com.nallijaku.backend.dto.InquiryCreateRequest;
import com.nallijaku.backend.dto.InquiryResponse;
import com.nallijaku.backend.security.UserPrincipal;
import com.nallijaku.backend.service.InquiryService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 교육 도입 문의 컨트롤러
 */
@RestController
@RequestMapping("/inquiries")
public class InquiryController {
    
    private static final Logger log = LoggerFactory.getLogger(InquiryController.class);
    
    @Autowired
    private InquiryService inquiryService;
    
    /**
     * 문의 신청
     * POST /inquiries
     */
    @PostMapping
    public ResponseEntity<ApiResponse<InquiryResponse>> createInquiry(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody InquiryCreateRequest request) {
        
        log.info("문의 신청 요청 - userId: {}", userPrincipal.getId());
        
        InquiryResponse response = inquiryService.createInquiry(userPrincipal.getId(), request);
        
        return ResponseEntity.ok(new ApiResponse<>(
            true,
            "문의가 접수되었습니다",
            response
        ));
    }
    
    /**
     * 내 문의 목록 조회
     * GET /inquiries/my
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<InquiryResponse>>> getMyInquiries(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        log.info("내 문의 목록 조회 - userId: {}", userPrincipal.getId());
        
        List<InquiryResponse> inquiries = inquiryService.getMyInquiries(userPrincipal.getId());
        
        return ResponseEntity.ok(new ApiResponse<>(
            true,
            "문의 목록을 조회했습니다",
            inquiries
        ));
    }
}
