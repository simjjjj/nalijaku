package com.nallijaku.backend.service;

import com.nallijaku.backend.dto.LoginRequest;
import com.nallijaku.backend.dto.SignUpRequest;
import com.nallijaku.backend.entity.Role;
import com.nallijaku.backend.entity.User;
import com.nallijaku.backend.repository.UserRepository;
import com.nallijaku.backend.security.JwtTokenProvider;
import com.nallijaku.backend.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService 테스트")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider tokenProvider;

    @InjectMocks
    private AuthService authService;

    private SignUpRequest signUpRequest;
    private User user;

    @BeforeEach
    void setUp() {
        signUpRequest = new SignUpRequest();
        signUpRequest.setUsername("testuser");
        signUpRequest.setPassword("password123");
        signUpRequest.setConfirmPassword("password123");
        signUpRequest.setEmail("test@example.com");
        signUpRequest.setOrganization("테스트기관");
        signUpRequest.setRole("STUDENT");
        signUpRequest.setPhone("01012345678");
        signUpRequest.setTermsAgreed(true);
        signUpRequest.setDroneExperience(false);

        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("encodedPassword");
        user.setEmail("test@example.com");
        user.setOrganization("테스트기관");
        user.setRole(Role.STUDENT);
        user.setPhone("01012345678");
        user.setTermsAgreed(true);
        user.setDroneExperience(false);
    }

    @Test
    @DisplayName("회원가입 성공")
    void signUp_Success() {
        // given
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // when
        User result = authService.signUp(signUpRequest);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
        assertThat(result.getEmail()).isEqualTo("test@example.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("회원가입 실패 - 중복된 사용자명")
    void signUp_DuplicateUsername() {
        // given
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // when & then
        assertThatThrownBy(() -> authService.signUp(signUpRequest))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("이미 사용 중인 사용자명입니다");
    }

    @Test
    @DisplayName("회원가입 실패 - 중복된 이메일")
    void signUp_DuplicateEmail() {
        // given
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        // when & then
        assertThatThrownBy(() -> authService.signUp(signUpRequest))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("이미 사용 중인 이메일입니다");
    }

    @Test
    @DisplayName("회원가입 실패 - 비밀번호 불일치")
    void signUp_PasswordMismatch() {
        // given
        signUpRequest.setConfirmPassword("differentPassword");

        // when & then
        assertThatThrownBy(() -> authService.signUp(signUpRequest))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("비밀번호와 비밀번호 확인이 일치하지 않습니다");
    }

    @Test
    @DisplayName("로그인 성공")
    void login_Success() {
        // given
        LoginRequest loginRequest = new LoginRequest("testuser", "password123", false);
        
        Authentication authentication = mock(Authentication.class);
        UserPrincipal userPrincipal = UserPrincipal.create(user);
        
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        when(tokenProvider.generateAccessToken(any(Authentication.class))).thenReturn("accessToken");
        when(tokenProvider.generateRefreshToken(any(Authentication.class))).thenReturn("refreshToken");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // when
        Map<String, Object> result = authService.login(loginRequest);

        // then
        assertThat(result).isNotNull();
        assertThat(result.get("accessToken")).isEqualTo("accessToken");
        assertThat(result.get("refreshToken")).isEqualTo("refreshToken");
        assertThat(result.get("tokenType")).isEqualTo("Bearer");
        assertThat(result.get("user")).isNotNull();
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("사용자명 존재 여부 확인 - 존재함")
    void isUsernameExists_True() {
        // given
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // when
        boolean result = authService.isUsernameExists("testuser");

        // then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("사용자명 존재 여부 확인 - 존재하지 않음")
    void isUsernameExists_False() {
        // given
        when(userRepository.existsByUsername("newuser")).thenReturn(false);

        // when
        boolean result = authService.isUsernameExists("newuser");

        // then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("관리자 권한 확인 - 관리자")
    void isAdmin_True() {
        // given
        User adminUser = new User();
        adminUser.setRole(Role.ADMIN);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));

        // when
        boolean result = authService.isAdmin("admin");

        // then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("관리자 권한 확인 - 일반 사용자")
    void isAdmin_False() {
        // given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        // when
        boolean result = authService.isAdmin("testuser");

        // then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Refresh Token으로 Access Token 재발급 성공")
    void refreshAccessToken_Success() {
        // given
        String refreshToken = "validRefreshToken";
        when(tokenProvider.validateToken(refreshToken)).thenReturn(true);
        when(tokenProvider.getUsernameFromToken(refreshToken)).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(tokenProvider.generateAccessToken(any(Authentication.class))).thenReturn("newAccessToken");

        // when
        Map<String, Object> result = authService.refreshAccessToken(refreshToken);

        // then
        assertThat(result).isNotNull();
        assertThat(result.get("accessToken")).isEqualTo("newAccessToken");
        assertThat(result.get("tokenType")).isEqualTo("Bearer");
    }

    @Test
    @DisplayName("Refresh Token 재발급 실패 - 유효하지 않은 토큰")
    void refreshAccessToken_InvalidToken() {
        // given
        String invalidToken = "invalidToken";
        when(tokenProvider.validateToken(invalidToken)).thenReturn(false);

        // when & then
        assertThatThrownBy(() -> authService.refreshAccessToken(invalidToken))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("유효하지 않은 Refresh Token입니다");
    }
}
