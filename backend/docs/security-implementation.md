# Spring Security + JWT 구현 가이드

## 개요
날리자쿠 백엔드에 JWT 기반 인증/인가 시스템을 구현했습니다.

## 구조

### Security 패키지
```
security/
├── JwtTokenProvider.java           # JWT 토큰 생성/검증
├── JwtAuthenticationFilter.java    # JWT 인증 필터
├── JwtAuthenticationEntryPoint.java # 인증 실패 핸들러
├── CustomUserDetailsService.java   # 사용자 정보 로드
└── UserPrincipal.java              # UserDetails 구현체
```

### Config 패키지
```
config/
├── SecurityConfig.java  # Spring Security 설정 (JWT 포함)
└── WebConfig.java       # CORS 설정
```

## API 접근 제어

### 공개 API (인증 불필요)
- `POST /api/auth/signup` - 회원가입
- `POST /api/auth/login` - 로그인
- `GET /api/auth/check-username/{username}` - 사용자명 중복 확인
- `GET /api/users/count` - 사용자 수 조회
- `POST /api/education-inquiries` - 교육 도입 신청
- `POST /api/partner-applications` - 파트너 모집 신청
- `GET /api/instructors` - 강사 목록 조회
- `GET /api/instructors/{id}` - 강사 상세 조회
- `GET /api/lessons` - 강의 목록 조회
- `GET /api/resources` - 학습 자료 조회

### 인증 필요 API
- `GET /api/auth/me` - 현재 사용자 정보 조회
- `POST /api/auth/refresh` - 토큰 갱신
- `GET /api/users` - 사용자 목록 조회
- `GET /api/cart` - 장바구니 조회

### 관리자 전용 API (ADMIN 권한)
- `GET /api/admin/**` - 모든 관리자 API
- `GET /api/education-inquiries` - 신청 목록 조회
- `PATCH /api/education-inquiries/{id}/status` - 상태 변경
- `DELETE /api/education-inquiries/{id}` - 신청 삭제
- `GET /api/partner-applications` - 신청 목록 조회
- `PATCH /api/partner-applications/{id}/status` - 상태 변경
- `DELETE /api/partner-applications/{id}` - 신청 삭제
- `POST /api/instructors` - 강사 등록
- `PUT /api/instructors/{id}` - 강사 수정
- `DELETE /api/instructors/{id}` - 강사 삭제
- `POST /api/lessons` - 강의 등록
- `PUT /api/lessons/{id}` - 강의 수정
- `DELETE /api/lessons/{id}` - 강의 삭제

## JWT 토큰 구조

### Access Token
- **유효기간**: 1시간
- **용도**: API 요청 인증
- **포함 정보**:
  - `sub`: 사용자명
  - `userId`: 사용자 ID
  - `role`: 사용자 권한
  - `iat`: 발급 시간
  - `exp`: 만료 시간

### Refresh Token
- **유효기간**: 7일
- **용도**: Access Token 갱신
- **포함 정보**:
  - `sub`: 사용자명
  - `userId`: 사용자 ID
  - `tokenType`: "refresh"
  - `iat`: 발급 시간
  - `exp`: 만료 시간

## 프론트엔드 연동

### 1. 로그인
```typescript
const response = await fetch('/api/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ username, password })
});

const data = await response.json();
// data.data.accessToken
// data.data.refreshToken
// data.data.user

// 토큰 저장
localStorage.setItem('accessToken', data.data.accessToken);
localStorage.setItem('refreshToken', data.data.refreshToken);
```

### 2. API 요청 시 토큰 포함
```typescript
const accessToken = localStorage.getItem('accessToken');

const response = await fetch('/api/some-protected-endpoint', {
  method: 'GET',
  headers: {
    'Authorization': `Bearer ${accessToken}`,
    'Content-Type': 'application/json'
  }
});
```

### 3. 토큰 갱신
```typescript
const refreshToken = localStorage.getItem('refreshToken');

const response = await fetch('/api/auth/refresh', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ refreshToken })
});

const data = await response.json();
localStorage.setItem('accessToken', data.data.accessToken);
```

### 4. 401 에러 처리
```typescript
// Axios Interceptor 예시
axios.interceptors.response.use(
  response => response,
  async error => {
    if (error.response?.status === 401) {
      // 토큰 갱신 시도
      try {
        const refreshToken = localStorage.getItem('refreshToken');
        const response = await axios.post('/api/auth/refresh', { refreshToken });
        
        localStorage.setItem('accessToken', response.data.data.accessToken);
        
        // 원래 요청 재시도
        error.config.headers['Authorization'] = `Bearer ${response.data.data.accessToken}`;
        return axios(error.config);
      } catch (refreshError) {
        // 갱신 실패 시 로그아웃
        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);
```

## 환경 변수 설정

### 로컬 개발
```bash
# .env 파일 또는 IDE 설정
JWT_SECRET=local-development-jwt-secret-key-for-testing-only-not-for-production-must-be-at-least-512-bits
```

### 프로덕션
```bash
# 환경 변수로 설정 (최소 512비트 = 64자)
export JWT_SECRET="your-super-secret-production-jwt-key-that-is-at-least-512-bits-long"
export PROD_DATABASE_URL="jdbc:mysql://..."
export PROD_DATABASE_USERNAME="..."
export PROD_DATABASE_PASSWORD="..."
```

## 보안 고려사항

### 1. JWT Secret 관리
- ✅ 최소 512비트 (64자) 이상의 강력한 비밀키 사용
- ✅ 환경 변수로 관리, 코드에 하드코딩 금지
- ✅ 프로덕션과 개발 환경 분리

### 2. 토큰 저장
- ✅ Access Token: localStorage 또는 sessionStorage
- ✅ Refresh Token: httpOnly 쿠키 권장 (현재는 localStorage)
- ⚠️ XSS 공격 방지를 위해 httpOnly 쿠키 사용 고려

### 3. HTTPS 사용
- ✅ 프로덕션 환경에서 반드시 HTTPS 사용
- ✅ 토큰이 평문으로 전송되므로 HTTPS 필수

### 4. 토큰 만료 시간
- ✅ Access Token: 짧게 (1시간)
- ✅ Refresh Token: 길게 (7일)
- ✅ 보안과 사용성의 균형

### 5. CORS 설정
- ✅ 허용된 도메인만 명시
- ✅ 와일드카드(*) 사용 금지
- ✅ credentials: true 설정

## 테스트

### 1. 로그인 테스트
```bash
curl -X POST http://localhost:9090/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password"}'
```

### 2. 보호된 API 테스트
```bash
curl -X GET http://localhost:9090/api/users \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

### 3. 관리자 API 테스트
```bash
curl -X GET http://localhost:9090/api/education-inquiries \
  -H "Authorization: Bearer ADMIN_ACCESS_TOKEN"
```

## 문제 해결

### 401 Unauthorized
- 토큰이 없거나 유효하지 않음
- 토큰이 만료됨
- Authorization 헤더 형식 확인: `Bearer {token}`

### 403 Forbidden
- 권한이 부족함 (ADMIN 권한 필요)
- 사용자 Role 확인

### CORS 에러
- SecurityConfig의 CORS 설정 확인
- WebConfig의 CORS 설정 확인
- 프론트엔드 도메인이 허용 목록에 있는지 확인

## 다음 단계

### 추가 구현 권장사항
1. **Refresh Token Rotation**: 토큰 갱신 시 새로운 Refresh Token 발급
2. **Token Blacklist**: 로그아웃 시 토큰 무효화
3. **Rate Limiting**: 로그인 시도 횟수 제한
4. **2FA (Two-Factor Authentication)**: 이중 인증
5. **비밀번호 정책**: 복잡도 요구사항
6. **계정 잠금**: 로그인 실패 시 자동 잠금
7. **감사 로그**: 보안 이벤트 로깅

## 참고 자료
- [Spring Security 공식 문서](https://docs.spring.io/spring-security/reference/)
- [JWT.io](https://jwt.io/)
- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
