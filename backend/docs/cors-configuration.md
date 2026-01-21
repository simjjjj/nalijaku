# CORS 설정 가이드

## 📋 CORS 설정 현황

### ✅ 전역 CORS 설정 (WebConfig.java)

**파일:** `backend/src/main/java/com/nallijaku/backend/config/WebConfig.java`

```java
@Override
public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/**")
            .allowedOrigins(
                "https://nallijaku.com",
                "https://www.nallijaku.com", 
                "https://api.nallijaku.com",
                "http://localhost:3000",  // 로컬 개발용
                "http://localhost:3001"   // 로컬 개발용
            )
            .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
            .allowedHeaders("*")
            .allowCredentials(true)
            .maxAge(3600);
}
```

**설정 내용:**
- ✅ 모든 경로 (`/**`)에 CORS 적용
- ✅ 허용된 도메인: nallijaku.com, www.nallijaku.com, api.nallijaku.com, localhost:3000/3001
- ✅ 허용된 HTTP 메서드: GET, POST, PUT, DELETE, PATCH, OPTIONS
- ✅ 모든 헤더 허용
- ✅ 쿠키/인증 정보 허용 (allowCredentials: true)
- ✅ Preflight 캐시: 1시간

---

## ✅ 컨트롤러별 CORS 설정

모든 컨트롤러에 `@CrossOrigin` 어노테이션 적용:

### 1. AuthController ✅
```java
@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
```

### 2. UserController ✅
```java
@RestController
@RequestMapping("/users")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
```

### 3. AdminUserController ✅
```java
@RestController
@RequestMapping("/admin/users")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
```

### 4. EducationInquiryController ✅
```java
@RestController
@RequestMapping({"/education-inquiries", "/education-applications"})
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
```

### 5. PartnerApplicationController ✅
```java
@RestController
@RequestMapping("/partner-applications")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
```

### 6. InstructorController ✅
```java
@RestController
@RequestMapping("/instructors")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
```

### 7. LearningMaterialController ✅
```java
@RestController
@RequestMapping("/resources")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
```

### 8. CartController ✅
```java
@RestController
@RequestMapping("/cart")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
```

### 9. TestController ✅
```java
@RestController
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
```

### 10. PerformanceTestController ✅
```java
@RestController
@RequestMapping("/performance")
@Profile("performance")
@CrossOrigin(origins = {"http://localhost:3000", "https://nallijaku.com", "https://www.nallijaku.com"})
```

---

## 🔒 Spring Security 설정

**현재 상태:** Spring Security 비활성화

`application.yml`:
```yaml
spring:
  autoconfigure:
    exclude:
      - org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration
```

---

## 🧪 CORS 테스트 방법

### 1. 브라우저 콘솔에서 테스트
```javascript
// 프론트엔드 (localhost:3000)에서 실행
fetch('https://api.nallijaku.com/api/health')
  .then(res => res.text())
  .then(data => console.log(data))
  .catch(err => console.error(err));
```

### 2. curl로 Preflight 요청 테스트
```bash
curl -X OPTIONS https://api.nallijaku.com/api/education-inquiries \
  -H "Origin: http://localhost:3000" \
  -H "Access-Control-Request-Method: GET" \
  -H "Access-Control-Request-Headers: Content-Type" \
  -v
```

**예상 응답 헤더:**
```
Access-Control-Allow-Origin: http://localhost:3000
Access-Control-Allow-Methods: GET, POST, PUT, DELETE, PATCH, OPTIONS
Access-Control-Allow-Headers: *
Access-Control-Allow-Credentials: true
Access-Control-Max-Age: 3600
```

---

## ⚠️ 주의사항

### 1. allowCredentials(true) 사용 시
- `allowedOrigins`에 와일드카드(`*`) 사용 불가
- 반드시 특정 도메인 명시 필요
- 현재 설정: ✅ 특정 도메인만 허용

### 2. 프로덕션 배포 시
- `http://localhost:3000`, `http://localhost:3001` 제거 고려
- 또는 프로필별로 다른 CORS 설정 적용

### 3. 새 도메인 추가 시
- `WebConfig.java`의 `allowedOrigins`에 추가
- 각 컨트롤러의 `@CrossOrigin`에도 추가

---

## 🐛 CORS 문제 해결

### 문제 1: "No 'Access-Control-Allow-Origin' header"
**원인:** 요청 도메인이 허용 목록에 없음  
**해결:** `WebConfig.java`에 도메인 추가

### 문제 2: "Credentials flag is 'true', but 'Access-Control-Allow-Credentials' header is ''"
**원인:** `allowCredentials(true)` 설정 누락  
**해결:** 이미 설정됨 ✅

### 문제 3: Preflight 요청 실패
**원인:** OPTIONS 메서드 허용 안 됨  
**해결:** `allowedMethods`에 "OPTIONS" 추가됨 ✅

### 문제 4: 특정 컨트롤러만 CORS 에러
**원인:** 컨트롤러에 `@CrossOrigin` 누락  
**해결:** 모든 컨트롤러에 추가 완료 ✅

---

## 📝 체크리스트

- [x] WebConfig에 전역 CORS 설정
- [x] 모든 컨트롤러에 @CrossOrigin 추가
- [x] allowedMethods에 OPTIONS 포함
- [x] allowCredentials 설정
- [x] 프론트엔드 도메인 허용 (localhost:3000, nallijaku.com)
- [x] Spring Security 비활성화 (또는 CORS 설정)

---

**작성일:** 2025-12-08  
**최종 업데이트:** 2025-12-08  
**상태:** ✅ 모든 CORS 설정 완료
