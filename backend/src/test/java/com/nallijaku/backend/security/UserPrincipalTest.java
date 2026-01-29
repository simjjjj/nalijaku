package com.nallijaku.backend.security;

import com.nallijaku.backend.entity.Role;
import com.nallijaku.backend.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.time.LocalDateTime;
import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("UserPrincipal 테스트")
class UserPrincipalTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("encodedPassword");
        user.setEmail("test@test.com");
        user.setRole(Role.STUDENT);
        user.setAccountEnabled(true);
        user.setAccountLocked(false);
        user.setEmailVerified(true);
        user.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("User 엔티티로부터 UserPrincipal 생성")
    void createFromUser() {
        // when
        UserPrincipal userPrincipal = UserPrincipal.create(user);

        // then
        assertThat(userPrincipal).isNotNull();
        assertThat(userPrincipal.getId()).isEqualTo(1L);
        assertThat(userPrincipal.getUsername()).isEqualTo("testuser");
        assertThat(userPrincipal.getPassword()).isEqualTo("encodedPassword");
        assertThat(userPrincipal.getEmail()).isEqualTo("test@test.com");
        assertThat(userPrincipal.getRole()).isEqualTo(Role.STUDENT);
    }

    @Test
    @DisplayName("권한(Authority) 확인 - STUDENT")
    void getAuthorities_Student() {
        // when
        UserPrincipal userPrincipal = UserPrincipal.create(user);
        Collection<? extends GrantedAuthority> authorities = userPrincipal.getAuthorities();

        // then
        assertThat(authorities).hasSize(1);
        assertThat(authorities.iterator().next().getAuthority()).isEqualTo("ROLE_STUDENT");
    }

    @Test
    @DisplayName("권한(Authority) 확인 - ADMIN")
    void getAuthorities_Admin() {
        // given
        user.setRole(Role.ADMIN);

        // when
        UserPrincipal userPrincipal = UserPrincipal.create(user);
        Collection<? extends GrantedAuthority> authorities = userPrincipal.getAuthorities();

        // then
        assertThat(authorities).hasSize(1);
        assertThat(authorities.iterator().next().getAuthority()).isEqualTo("ROLE_ADMIN");
    }

    @Test
    @DisplayName("권한(Authority) 확인 - TEACHER")
    void getAuthorities_Teacher() {
        // given
        user.setRole(Role.TEACHER);

        // when
        UserPrincipal userPrincipal = UserPrincipal.create(user);
        Collection<? extends GrantedAuthority> authorities = userPrincipal.getAuthorities();

        // then
        assertThat(authorities).hasSize(1);
        assertThat(authorities.iterator().next().getAuthority()).isEqualTo("ROLE_TEACHER");
    }

    @Test
    @DisplayName("계정 활성화 상태 확인 - 활성화")
    void isEnabled_True() {
        // given
        user.setAccountEnabled(true);

        // when
        UserPrincipal userPrincipal = UserPrincipal.create(user);

        // then
        assertThat(userPrincipal.isEnabled()).isTrue();
    }

    @Test
    @DisplayName("계정 활성화 상태 확인 - 비활성화")
    void isEnabled_False() {
        // given
        user.setAccountEnabled(false);

        // when
        UserPrincipal userPrincipal = UserPrincipal.create(user);

        // then
        assertThat(userPrincipal.isEnabled()).isFalse();
    }

    @Test
    @DisplayName("계정 잠금 상태 확인 - 잠금 안됨")
    void isAccountNonLocked_True() {
        // given
        user.setAccountLocked(false);

        // when
        UserPrincipal userPrincipal = UserPrincipal.create(user);

        // then
        assertThat(userPrincipal.isAccountNonLocked()).isTrue();
    }

    @Test
    @DisplayName("계정 잠금 상태 확인 - 잠금됨")
    void isAccountNonLocked_False() {
        // given
        user.setAccountLocked(true);

        // when
        UserPrincipal userPrincipal = UserPrincipal.create(user);

        // then
        assertThat(userPrincipal.isAccountNonLocked()).isFalse();
    }

    @Test
    @DisplayName("계정 만료 여부 - 항상 만료되지 않음")
    void isAccountNonExpired() {
        // when
        UserPrincipal userPrincipal = UserPrincipal.create(user);

        // then
        assertThat(userPrincipal.isAccountNonExpired()).isTrue();
    }

    @Test
    @DisplayName("비밀번호 만료 여부 - 항상 만료되지 않음")
    void isCredentialsNonExpired() {
        // when
        UserPrincipal userPrincipal = UserPrincipal.create(user);

        // then
        assertThat(userPrincipal.isCredentialsNonExpired()).isTrue();
    }

    @Test
    @DisplayName("모든 역할에 대한 UserPrincipal 생성 테스트")
    void createForAllRoles() {
        // given
        Role[] roles = {Role.STUDENT, Role.TEACHER, Role.INSTRUCTOR, Role.GENERAL, Role.ADMIN};

        for (Role role : roles) {
            user.setRole(role);

            // when
            UserPrincipal userPrincipal = UserPrincipal.create(user);

            // then
            assertThat(userPrincipal.getRole()).isEqualTo(role);
            assertThat(userPrincipal.getAuthorities().iterator().next().getAuthority())
                    .isEqualTo("ROLE_" + role.name());
        }
    }

    @Test
    @DisplayName("활성화되고 잠금되지 않은 계정")
    void enabledAndUnlockedAccount() {
        // given
        user.setAccountEnabled(true);
        user.setAccountLocked(false);

        // when
        UserPrincipal userPrincipal = UserPrincipal.create(user);

        // then
        assertThat(userPrincipal.isEnabled()).isTrue();
        assertThat(userPrincipal.isAccountNonLocked()).isTrue();
        assertThat(userPrincipal.isAccountNonExpired()).isTrue();
        assertThat(userPrincipal.isCredentialsNonExpired()).isTrue();
    }

    @Test
    @DisplayName("비활성화되고 잠긴 계정")
    void disabledAndLockedAccount() {
        // given
        user.setAccountEnabled(false);
        user.setAccountLocked(true);

        // when
        UserPrincipal userPrincipal = UserPrincipal.create(user);

        // then
        assertThat(userPrincipal.isEnabled()).isFalse();
        assertThat(userPrincipal.isAccountNonLocked()).isFalse();
    }
}
