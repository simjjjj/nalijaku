package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.ApiResponse;
import com.nallijaku.backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 공개 API 컨트롤러
 * /api 직접 경로로 접근하는 공개 API들
 */
@RestController
@RequestMapping("")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
public class PublicApiController {

    @Autowired
    private AuthService authService;

    /**
     * 아이디 중복 확인 (레거시 경로 지원)
     * GET /api/checkDuplicatedId/{username}
     */
    @GetMapping("/checkDuplicatedId/{username}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkDuplicatedId(@PathVariable String username) {
        boolean exists = authService.isUsernameExists(username);

        Map<String, Object> data = new HashMap<>();
        data.put("exists", exists);
        data.put("available", !exists);

        String message = exists ? "이미 사용 중인 아이디입니다." : "사용 가능한 아이디입니다.";
        
        return ResponseEntity.ok(
            ApiResponse.success(message, data)
        );
    }
}
