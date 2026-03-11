package com.nallijaku.backend.config;

import com.nallijaku.backend.security.CustomUserDetailsService;
import com.nallijaku.backend.security.JwtAuthenticationEntryPoint;
import com.nallijaku.backend.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 설정
 * JWT 기반 인증/인가 구현
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private JwtAuthenticationEntryPoint unauthorizedHandler;

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(request -> {
                org.springframework.web.cors.CorsConfiguration config = new org.springframework.web.cors.CorsConfiguration();
                config.setAllowedOrigins(java.util.Arrays.asList(
                    "https://nallijaku.com",
                    "https://www.nallijaku.com",
                    "https://api.nallijaku.com",
                    "http://localhost:3000"
                ));
                config.setAllowedMethods(java.util.Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
                config.setAllowedHeaders(java.util.Arrays.asList("*"));
                config.setAllowCredentials(true);
                config.setMaxAge(3600L);
                return config;
            }))
            .csrf(csrf -> csrf.disable())
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(unauthorizedHandler)
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                // 공개 API - 인증 불필요
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/checkDuplicatedId/**").permitAll()
                .requestMatchers("/health").permitAll()
                .requestMatchers("/test/**").permitAll()
                
                // 정적 리소스 (이미지 파일) - 공개
                .requestMatchers("/uploads/**").permitAll()
                .requestMatchers("/학습자료/**").permitAll()
                .requestMatchers("/강사소개/**").permitAll()
                .requestMatchers("/lessons/**").permitAll()
                .requestMatchers("/syllabuses/**").permitAll()
                
                // 사용자 수 조회 - 공개
                .requestMatchers(HttpMethod.GET, "/users/count").permitAll()
                
                // 사용자 프로필 조회 - 인증 필요
                .requestMatchers(HttpMethod.GET, "/users/*").authenticated()
                .requestMatchers(HttpMethod.GET, "/users/*/courses").authenticated()
                
                // 비밀번호 변경 - 인증 필요
                .requestMatchers(HttpMethod.PUT, "/users/*/password").authenticated()
                
                // 사용자 관리 API - ADMIN 권한 필요
                .requestMatchers(HttpMethod.PUT, "/users/*/role").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/users/*/status").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/users/*/lock").hasRole("ADMIN")
                
                // 회원 탈퇴 - 본인 또는 ADMIN (Controller에서 본인 확인)
                .requestMatchers(HttpMethod.DELETE, "/users/*").authenticated()
                
                // 교육 도입 신청 - POST만 공개
                .requestMatchers(HttpMethod.POST, "/education-inquiries").permitAll()
                .requestMatchers(HttpMethod.POST, "/education-applications").permitAll()
                
                // 파트너 모집 신청 - POST만 공개
                .requestMatchers(HttpMethod.POST, "/partner-applications").permitAll()
                
                // 강사 목록/상세 조회 - 공개
                .requestMatchers(HttpMethod.GET, "/instructors").permitAll()
                .requestMatchers(HttpMethod.GET, "/instructors/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/instructors/user/*").permitAll()
                
                // 정산 관련 API - 인증 필요 (강사 본인 또는 ADMIN)
                .requestMatchers(HttpMethod.GET, "/instructors/*/settlements").authenticated()
                .requestMatchers(HttpMethod.GET, "/instructors/*/settlement-history").authenticated()
                .requestMatchers(HttpMethod.GET, "/instructors/*/settlement-test").permitAll() // 테스트용
                
                // 출근 관리 API - 인증 필요 (강사 본인 또는 ADMIN)
                .requestMatchers(HttpMethod.POST, "/instructors/*/attendance/check-in").authenticated()
                .requestMatchers(HttpMethod.PUT, "/instructors/*/attendance/check-out").authenticated()
                .requestMatchers(HttpMethod.GET, "/instructors/*/attendance/history").authenticated()
                
                // Push 알림 API - 인증 필요
                .requestMatchers(HttpMethod.POST, "/push-subscriptions").authenticated()
                .requestMatchers(HttpMethod.PUT, "/users/*/notification-settings").authenticated()
                .requestMatchers(HttpMethod.POST, "/notifications/send").hasRole("ADMIN")
                
                // 강의 목록/상세 조회 - 공개
                .requestMatchers(HttpMethod.GET, "/lessons").permitAll()
                .requestMatchers(HttpMethod.GET, "/lessons/**").permitAll()
                
                // 학습 자료 조회 - 공개 (GET 요청만)
                .requestMatchers(HttpMethod.GET, "/resources/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/resources").permitAll()
                
                // 카테고리 조회 - 공개 (GET 요청만)
                .requestMatchers(HttpMethod.GET, "/categories").permitAll()
                .requestMatchers(HttpMethod.GET, "/categories/**").permitAll()
                
                // 코스 조회 - 공개 (GET 요청만)
                .requestMatchers(HttpMethod.GET, "/courses").permitAll()
                .requestMatchers(HttpMethod.GET, "/courses/**").permitAll()
                
                // 교육 도입 문의 - POST는 인증 필요, 내 문의 조회도 인증 필요
                .requestMatchers(HttpMethod.POST, "/inquiries").authenticated()
                .requestMatchers(HttpMethod.GET, "/inquiries/my").authenticated()
                
                // 관리자 전용 API - ADMIN 권한 필요
                .requestMatchers("/admin/**").hasRole("ADMIN")
                
                // 교육 도입 신청 관리 - ADMIN 권한 필요
                .requestMatchers(HttpMethod.GET, "/education-inquiries").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/education-inquiries/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/education-inquiries/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/education-inquiries/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/education-inquiries/*").hasRole("ADMIN")
                
                .requestMatchers(HttpMethod.GET, "/education-applications").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/education-applications/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/education-applications/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/education-applications/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/education-applications/*").hasRole("ADMIN")
                
                // 파트너 신청 관리 - ADMIN 권한 필요
                .requestMatchers(HttpMethod.GET, "/partner-applications").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/partner-applications/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/partner-applications/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/partner-applications/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/partner-applications/*").hasRole("ADMIN")
                
                // 강사 관리 - ADMIN 권한 필요
                .requestMatchers(HttpMethod.POST, "/instructors").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/instructors/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/instructors/*/link-user/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/instructors/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/instructors/*/assign-courses").hasRole("ADMIN")
                
                // 강의 삭제 - INSTRUCTOR 또는 ADMIN 권한 필요
                .requestMatchers(HttpMethod.DELETE, "/instructors/*/courses/*").hasAnyRole("INSTRUCTOR", "ADMIN")
                
                // 강의 공지사항 관리 - INSTRUCTOR 또는 ADMIN 권한 필요
                .requestMatchers(HttpMethod.PUT, "/instructors/*/courses/*/announcement").hasAnyRole("INSTRUCTOR", "ADMIN")
                
                // 강의 그룹 관리 - ADMIN 권한 필요
                .requestMatchers(HttpMethod.POST, "/instructors/*/class-groups").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/instructors/*/class-groups").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/instructors/*/class-groups/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/instructors/*/class-groups/*/announcement").hasAnyRole("INSTRUCTOR", "ADMIN")
                
                // 강의 관리 - ADMIN 권한 필요
                .requestMatchers(HttpMethod.POST, "/lessons").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/lessons/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/lessons/*").hasRole("ADMIN")
                
                // 학습 자료 관리 - ADMIN 권한 필요
                .requestMatchers(HttpMethod.POST, "/resources/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/resources/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/resources/reorder").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/resources/*/lessons/reorder").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/resources/**").hasRole("ADMIN")
                
                // 나머지 모든 요청 - 인증 필요
                .anyRequest().authenticated()
            );

        http.authenticationProvider(authenticationProvider());
        http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
