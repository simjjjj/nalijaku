package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.ApiResponse;
import com.nallijaku.backend.dto.LoginRequest;
import com.nallijaku.backend.dto.SignUpRequest;
import com.nallijaku.backend.entity.User;
import com.nallijaku.backend.security.UserPrincipal;
import com.nallijaku.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 회원가입
     * POST /api/auth/signup
     */
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<Map<String, Object>>> signUp(@Valid @RequestBody SignUpRequest signUpRequest) {
        try {
            User savedUser = authService.signUp(signUpRequest);

            Map<String, Object> data = new HashMap<>();
            data.put("userId", savedUser.getId());
            data.put("username", savedUser.getUsername());

            return ResponseEntity.ok(
                ApiResponse.success("회원가입이 완료되었습니다.", data)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(e.getMessage())
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse.error("회원가입 중 오류가 발생했습니다: " + e.getMessage())
            );
        }
    }

    /**
     * 로그인
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Map<String, Object> loginData = authService.login(loginRequest);
            
            return ResponseEntity.ok(
                ApiResponse.success("로그인 성공", loginData)
            );
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(e.getMessage())
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse.error("로그인 중 오류가 발생했습니다: " + e.getMessage())
            );
        }
    }

    /**
     * 강사 로그인 (출근부 앱용)
     * POST /api/auth/teacher-login
     */
    @PostMapping("/teacher-login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> teacherLogin(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Map<String, Object> loginData = authService.login(loginRequest);
            
            return ResponseEntity.ok(
                ApiResponse.success("로그인 성공", loginData)
            );
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(e.getMessage())
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse.error("로그인 중 오류가 발생했습니다: " + e.getMessage())
            );
        }
    }

    /**
     * 로그아웃
     * POST /api/auth/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        // JWT는 stateless이므로 서버에서 할 일은 없음
        // 클라이언트에서 토큰을 삭제하면 됨
        return ResponseEntity.ok(
            ApiResponse.success("로그아웃되었습니다.")
        );
    }

    /**
     * Refresh Token으로 Access Token 갱신
     * POST /api/auth/refresh
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<Map<String, Object>>> refreshToken(@RequestBody Map<String, String> request) {
        try {
            String refreshToken = request.get("refreshToken");
            if (refreshToken == null || refreshToken.isEmpty()) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("Refresh Token이 필요합니다.")
                );
            }

            Map<String, Object> tokenData = authService.refreshAccessToken(refreshToken);
            
            return ResponseEntity.ok(
                ApiResponse.success("토큰 갱신 성공", tokenData)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error(e.getMessage())
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse.error("토큰 갱신 중 오류가 발생했습니다: " + e.getMessage())
            );
        }
    }

    /**
     * 현재 로그인한 사용자 정보 조회
     * GET /api/auth/me
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated() || 
                authentication.getPrincipal().equals("anonymousUser")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    ApiResponse.error("인증되지 않은 사용자입니다.")
                );
            }

            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", userPrincipal.getId());
            userInfo.put("username", userPrincipal.getUsername());
            userInfo.put("email", userPrincipal.getEmail());
            userInfo.put("role", userPrincipal.getRole().name());
            userInfo.put("roleDescription", userPrincipal.getRole().getDescription());
            
            return ResponseEntity.ok(
                ApiResponse.success("사용자 정보 조회 성공", userInfo)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiResponse.error("사용자 정보 조회 중 오류가 발생했습니다: " + e.getMessage())
            );
        }
    }
    /**
     * 아이디 중복 확인
     * GET /api/checkDuplicatedId/{username} 
     */
    @GetMapping({"/check-username/{username}", "/checkDuplicatedId/{username}"})
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkUsername(@PathVariable String username) {
        boolean exists = authService.isUsernameExists(username);

        Map<String, Object> data = new HashMap<>();
        data.put("exists", exists);
        data.put("available", !exists);

        String message = exists ? "이미 사용 중인 아이디입니다." : "사용 가능한 아이디입니다.";
        
        return ResponseEntity.ok(
            ApiResponse.success(message, data)
        );
    }

    /**
     * 사용자 권한 확인 (관리자 페이지 버튼 표시용)
     * GET /api/auth/check-admin/{username}
     */
    @GetMapping("/check-admin/{username}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkAdminRole(@PathVariable String username) {
        boolean isAdmin = authService.isAdmin(username);
        
        Map<String, Object> data = new HashMap<>();
        data.put("isAdmin", isAdmin);
        data.put("username", username);
        
        String message = isAdmin ? "관리자 권한이 있습니다." : "일반 사용자입니다.";
        
        return ResponseEntity.ok(
            ApiResponse.success(message, data)
        );
    }
}
