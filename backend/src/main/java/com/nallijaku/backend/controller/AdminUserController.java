package com.nallijaku.backend.controller;

import com.nallijaku.backend.dto.ApiResponse;
import com.nallijaku.backend.entity.Role;
import com.nallijaku.backend.entity.User;
import com.nallijaku.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 관리자용 사용자 관리 컨트롤러
 */
@RestController
@RequestMapping("/admin/users")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
public class AdminUserController {
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * 전체 사용자 목록 조회
     * GET /api/admin/users
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllUsers(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String keyword) {
        
        List<User> users;
        
        // 역할별 필터링
        if (role != null && !role.isEmpty()) {
            try {
                Role roleEnum = Role.valueOf(role.toUpperCase());
                users = userRepository.findByRole(roleEnum);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(
                    ApiResponse.error("유효하지 않은 역할입니다: " + role)
                );
            }
        }
        // 키워드 검색
        else if (keyword != null && !keyword.isEmpty()) {
            users = userRepository.searchUsers(keyword);
        }
        // 전체 조회
        else {
            users = userRepository.findAll();
        }
        
        // 비밀번호 제외하고 응답
        List<Map<String, Object>> userList = users.stream()
                .map(this::toUserResponse)
                .collect(Collectors.toList());
        
        Map<String, Object> data = new HashMap<>();
        data.put("users", userList);
        data.put("total", userList.size());
        
        return ResponseEntity.ok(
            ApiResponse.success("사용자 목록 조회 성공", data)
        );
    }
    
    /**
     * 특정 사용자 상세 조회
     * GET /api/admin/users/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserById(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(user -> {
                    Map<String, Object> userData = toUserResponse(user);
                    return ResponseEntity.ok(
                        ApiResponse.success("사용자 조회 성공", userData)
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 사용자 계정 활성화/비활성화
     * PATCH /api/admin/users/{id}/status
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateUserStatus(
            @PathVariable Long id,
            @RequestParam Boolean enabled) {
        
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
     * 사용자 계정 잠금/해제
     * PATCH /api/admin/users/{id}/lock
     */
    @PatchMapping("/{id}/lock")
    public ResponseEntity<ApiResponse<Map<String, Object>>> lockUser(
            @PathVariable Long id,
            @RequestParam Boolean locked) {
        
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
     * 사용자 역할 변경
     * PATCH /api/admin/users/{id}/role
     */
    @PatchMapping("/{id}/role")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateUserRole(
            @PathVariable Long id,
            @RequestParam String role) {
        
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
     * 사용자 삭제
     * DELETE /api/admin/users/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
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
     * 전체 사용자 수 조회 (간단 버전)
     * GET /api/admin/users/count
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
     * 사용자 통계 조회
     * GET /api/admin/users/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserStats() {
        List<User> allUsers = userRepository.findAll();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", allUsers.size());
        stats.put("students", allUsers.stream().filter(u -> u.getRole() == Role.STUDENT).count());
        stats.put("teachers", allUsers.stream().filter(u -> u.getRole() == Role.TEACHER).count());
        stats.put("instructors", allUsers.stream().filter(u -> u.getRole() == Role.INSTRUCTOR).count());
        stats.put("general", allUsers.stream().filter(u -> u.getRole() == Role.GENERAL).count());
        stats.put("admins", allUsers.stream().filter(u -> u.getRole() == Role.ADMIN).count());
        stats.put("active", allUsers.stream().filter(User::getAccountEnabled).count());
        stats.put("locked", allUsers.stream().filter(User::getAccountLocked).count());
        stats.put("emailVerified", allUsers.stream().filter(User::getEmailVerified).count());
        
        return ResponseEntity.ok(
            ApiResponse.success("사용자 통계 조회 성공", stats)
        );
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
