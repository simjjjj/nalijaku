package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.ApiResponse;
import com.nallijaku.backend.dto.UserUpdateRequest;
import com.nallijaku.backend.dto.UserResponse;
import com.nallijaku.backend.entity.Role;
import com.nallijaku.backend.entity.User;
import com.nallijaku.backend.repository.UserRepository;
import com.nallijaku.backend.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 사용자 관련 공개 API 컨트롤러
 * (관리자 전용이 아닌 일반 사용자 API)
 */
@RestController
@RequestMapping("/users")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
public class UserController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * 전체 사용자 수 조회
     * GET /api/users/count
     */
    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserCount() {
        long count = userRepository.count();
        
        Map<String, Object> data = new HashMap<>();
        data.put("count", count);
        
        return ResponseEntity.ok(
            ApiResponse.success("사용자 수 조회 성공", data)
        );
    }
    
    /**
     * 특정 사용자 프로필 조회
     * GET /api/users/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserById(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(user -> {
                    Map<String, Object> data = toUserResponse(user);
                    return ResponseEntity.ok(
                        ApiResponse.success("사용자 프로필 조회 성공", data)
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 전체 사용자 목록 조회 (공개 API - 비밀번호 제외)
     * GET /api/users
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllUsers() {
        List<User> users = userRepository.findAll();
        
        // 비밀번호 제외하고 응답
        List<Map<String, Object>> userList = users.stream()
                .map(this::toUserResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(
            ApiResponse.success("사용자 목록 조회 성공", userList)
        );
    }
    
    /**
     * 사용자 역할 변경 (관리자 전용)
     * PUT /api/users/{id}/role
     * Request Body: { "role": "GENERAL|TEACHER|INSTRUCTOR|STUDENT|ADMIN" }
     */
    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateUserRole(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        
        String role = request.get("role");
        if (role == null || role.isEmpty()) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("역할(role)은 필수입니다.")
            );
        }
        
        try {
            Role roleEnum = Role.valueOf(role.toUpperCase());
            
            return userRepository.findById(id)
                    .map(user -> {
                        user.setRole(roleEnum);
                        User updatedUser = userRepository.save(user);
                        
                        Map<String, Object> data = toUserResponse(updatedUser);
                        
                        return ResponseEntity.ok(
                            ApiResponse.success("사용자 역할이 변경되었습니다.", data)
                        );
                    })
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("유효하지 않은 역할입니다: " + role)
            );
        }
    }
    
    /**
     * 사용자 계정 활성화/비활성화 (관리자 전용)
     * PATCH /api/users/{id}/status
     * Request Body: { "enabled": true|false }
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateUserStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> request) {
        
        Boolean enabled = request.get("enabled");
        if (enabled == null) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("enabled 값은 필수입니다.")
            );
        }
        
        return userRepository.findById(id)
                .map(user -> {
                    user.setAccountEnabled(enabled);
                    User updatedUser = userRepository.save(user);
                    
                    Map<String, Object> data = toUserResponse(updatedUser);
                    String message = enabled ? "계정이 활성화되었습니다." : "계정이 비활성화되었습니다.";
                    
                    return ResponseEntity.ok(
                        ApiResponse.success(message, data)
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 사용자 계정 잠금/해제 (관리자 전용)
     * PATCH /api/users/{id}/lock
     * Request Body: { "locked": true|false }
     */
    @PatchMapping("/{id}/lock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> lockUser(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> request) {
        
        Boolean locked = request.get("locked");
        if (locked == null) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("locked 값은 필수입니다.")
            );
        }
        
        return userRepository.findById(id)
                .map(user -> {
                    user.setAccountLocked(locked);
                    User updatedUser = userRepository.save(user);
                    
                    Map<String, Object> data = toUserResponse(updatedUser);
                    String message = locked ? "계정이 잠금되었습니다." : "계정 잠금이 해제되었습니다.";
                    
                    return ResponseEntity.ok(
                        ApiResponse.success(message, data)
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 비밀번호 변경
     * PUT /api/users/{id}/password
     * Request Body: { "currentPassword": "현재비밀번호", "newPassword": "새비밀번호" }
     */
    @PutMapping("/{id}/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        
        String currentPassword = request.get("currentPassword");
        String newPassword = request.get("newPassword");
        
        if (currentPassword == null || currentPassword.isEmpty()) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("현재 비밀번호는 필수입니다.")
            );
        }
        
        if (newPassword == null || newPassword.isEmpty()) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("새 비밀번호는 필수입니다.")
            );
        }
        
        if (newPassword.length() < 6) {
            return ResponseEntity.badRequest().body(
                ApiResponse.error("새 비밀번호는 최소 6자 이상이어야 합니다.")
            );
        }
        
        return userRepository.findById(id)
                .map(user -> {
                    // 현재 비밀번호 확인
                    if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                        return ResponseEntity.badRequest().body(
                            ApiResponse.<Void>error("현재 비밀번호가 일치하지 않습니다.")
                        );
                    }
                    
                    // 새 비밀번호 설정
                    user.setPassword(passwordEncoder.encode(newPassword));
                    userRepository.save(user);
                    
                    return ResponseEntity.ok(
                        ApiResponse.<Void>success("비밀번호가 변경되었습니다.")
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 사용자 정보 수정 (연락처)
     * PUT /api/users/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {
        
        return userRepository.findById(id)
                .map(user -> {
                    // 연락처 업데이트
                    if (request.getPhone() != null) {
                        user.setPhone(request.getPhone());
                    }
                    
                    User updatedUser = userRepository.save(user);
                    
                    UserResponse response = new UserResponse(
                        updatedUser.getId(),
                        updatedUser.getUsername(),
                        updatedUser.getPhone(),
                        updatedUser.getEmail(),
                        updatedUser.getOrganization()
                    );
                    
                    return ResponseEntity.ok(
                        ApiResponse.success("사용자 정보가 수정되었습니다.", response)
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 사용자 수강 강의 목록 조회
     * GET /api/users/{id}/courses
     */
    @GetMapping("/{id}/courses")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getUserCourses(@PathVariable Long id) {
        // TODO: 실제 수강 강의 데이터 연동 필요
        // 현재는 더미 데이터 반환
        List<Map<String, Object>> courses = List.of(
            Map.of(
                "id", 1L,
                "title", "드론 기초 과정",
                "progress", 75,
                "status", "진행중",
                "instructor", "유한상 강사",
                "thumbnail", "/학습자료/드론기초자료.png"
            ),
            Map.of(
                "id", 2L,
                "title", "항공법 A to Z",
                "progress", 100,
                "status", "수료",
                "instructor", "김드론 강사",
                "thumbnail", "/학습자료/항공법 atoz.png"
            )
        );
        
        return ResponseEntity.ok(
            ApiResponse.success("수강 강의 목록 조회 성공", courses)
        );
    }
    
    /**
     * 사용자 삭제 (본인 또는 관리자)
     * DELETE /api/users/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        // 본인 또는 ADMIN만 삭제 가능
        if (!userPrincipal.getId().equals(id) && userPrincipal.getRole() != Role.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                ApiResponse.<Void>error("본인 또는 관리자만 회원 탈퇴가 가능합니다.")
            );
        }
        
        return userRepository.findById(id)
                .map(user -> {
                    // 관리자 계정은 삭제 불가
                    if (user.getRole() == Role.ADMIN) {
                        return ResponseEntity.badRequest().body(
                            ApiResponse.<Void>error("관리자 계정은 삭제할 수 없습니다.")
                        );
                    }
                    
                    userRepository.delete(user);
                    return ResponseEntity.ok(
                        ApiResponse.<Void>success("사용자가 삭제되었습니다.")
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * User Entity를 응답 Map으로 변환 (비밀번호 제외)
     */
    private Map<String, Object> toUserResponse(User user) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", user.getId());
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("organization", user.getOrganization());
        response.put("role", user.getRole().name());
        response.put("roleDescription", user.getRole().getDescription());
        response.put("phone", user.getPhone());
        response.put("droneExperience", user.getDroneExperience());
        response.put("termsAgreed", user.getTermsAgreed());
        response.put("emailVerified", user.getEmailVerified());
        response.put("accountLocked", user.getAccountLocked());
        response.put("accountEnabled", user.getAccountEnabled());
        response.put("lastLoginAt", user.getLastLoginAt());
        response.put("createdAt", user.getCreatedAt());
        response.put("updatedAt", user.getUpdatedAt());
        return response;
    }
}
