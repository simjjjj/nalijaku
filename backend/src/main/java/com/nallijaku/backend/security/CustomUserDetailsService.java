package com.nallijaku.backend.security;

import com.nallijaku.backend.entity.User;
import com.nallijaku.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Spring Security의 UserDetailsService 구현체
 * 사용자 인증 정보를 데이터베이스에서 로드
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> 
                    new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username)
                );

        return UserPrincipal.create(user);
    }

    /**
     * ID로 사용자 로드 (JWT 토큰에서 사용)
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> 
                    new UsernameNotFoundException("사용자를 찾을 수 없습니다. ID: " + id)
                );

        return UserPrincipal.create(user);
    }
}
