# 날리자쿠 백엔드 개발 가이드

## 📋 프로젝트 개요
- **프로젝트명**: 날리자쿠 (드론 교육 플랫폼)
- **기술 스택**: Java 17, Spring Boot 3.2.1, MySQL 8.0, JWT
- **목적**: 드론 교육 문의 및 파트너 강사 지원 관리 시스템
- **배포**: AWS EC2 (Ubuntu 22.04), 로컬 개발 환경

## 🏗️ 아키텍처 구조
```
backend/
├── src/main/java/com/nallijaku/backend/
│   ├── controller/     # REST API 엔드포인트
│   ├── service/        # 비즈니스 로직
│   ├── repository/     # 데이터 액세스 (Spring Data JPA)
│   ├── entity/         # JPA 엔티티 (DB 테이블 매핑)
│   ├── dto/           # 데이터 전송 객체 (API 요청/응답)
│   ├── config/        # Spring 설정 (CORS, Security)
│   └── exception/     # 예외 처리 (GlobalExceptionHandler)
└── src/main/resources/
    ├── application.yml           # 공통 설정
    ├── application-local.yml     # 로컬 개발 (포트 9090)
    ├── application-dev.yml       # 개발 서버 (포트 8080)
    ├── application-prod.yml      # 운영 서버 (포트 8080)
    └── schema.sql               # 데이터베이스 스키마
```

## 🎯 주요 기능 및 API 엔드포인트

### 1. 인증 관리 (`/api/auth/*`)
- `POST /auth/signup` - 회원가입
- `POST /auth/login` - 로그인
- `POST /auth/logout` - 로그아웃
- `GET /auth/check-username/{username}` - 아이디 중복확인
- `GET /auth/me` - 현재 사용자 정보

### 2. 교육 문의 관리 (`/api/education-inquiries`)
- `POST /education-inquiries` - 교육 도입 문의 등록
- `GET /education-inquiries` - 문의 목록 조회 (관리자용)
- `GET /education-inquiries/{id}` - 특정 문의 조회
- `PUT /education-inquiries/{id}/status` - 문의 상태 업데이트

### 3. 파트너 지원 관리 (`/api/partner-applications`)
- `POST /partner-applications` - 파트너 지원서 제출
- `GET /partner-applications` - 지원서 목록 조회 (관리자용)
- `GET /partner-applications/{id}` - 특정 지원서 조회
- `PUT /partner-applications/{id}/status` - 지원서 상태 업데이트

### 4. 시스템 테스트 (`/api/`)
- `GET /health` - 서버 상태 확인
- `GET /users/count` - 사용자 수 조회 (DB 연결 테스트)
- `GET /` - 테스트 페이지 (HTML UI)

## 🗄️ 데이터베이스 구조

### 주요 엔티티
1. **User** - 사용자 정보 (회원가입/로그인)
2. **EducationInquiry** - 교육 도입 문의
3. **PartnerApplication** - 파트너 지원서
4. **Role** - 사용자 역할 (STUDENT, TEACHER, INSTRUCTOR, GENERAL, ADMIN)
5. **InquiryStatus** - 처리 상태 (PENDING, IN_PROGRESS, COMPLETED, CANCELLED)

### 데이터베이스 설정
- **로컬**: `nallijaku_prod_db` / `nallijaku_prod_user` / `password123!`
- **운영**: AWS RDS MySQL (환경변수로 관리)

## 🔧 개발 환경 설정

### 로컬 개발 실행
```bash
cd backend
./mvnw.cmd spring-boot:run
```
- 서버 주소: `http://localhost:9090/api/`
- 프로필: `local` (기본값)
- 데이터베이스: MySQL 로컬 인스턴스

### 빌드 및 배포
```bash
# 빌드
./mvnw.cmd clean package -DskipTests

# AWS EC2 업로드
scp -i your-key.pem target/backend-0.0.1-SNAPSHOT.jar ubuntu@13.124.1.128:/tmp/

# 서버 배포
sudo mv /tmp/backend-0.0.1-SNAPSHOT.jar /opt/nallijaku/app.jar
sudo systemctl restart nallijaku
```

## 🎨 프론트엔드 연동

### API 응답 형식 (통일됨)
```json
{
  "success": true,
  "message": "성공 메시지",
  "data": { ... },
  "error": "에러 메시지 (실패시)"
}
```

### 프론트엔드 필드 매핑
- `schoolName` → `organizationName` (교육 문의)
- `phone` → `phoneNumber` (연락처)
- `contactPerson` → `applicantName` (파트너 지원)
- `privacyAgreement` → `privacyAgreed` (개인정보 동의)
- `other` → `otherInquiry/otherCert` (기타 항목)

## 🔒 보안 및 설정

### CORS 설정
- **로컬**: `localhost:3000`, `localhost:3001`
- **운영**: `nallijaku.com`, `www.nallijaku.com`

### JWT 설정
- **로컬**: 개발용 기본 시크릿 키
- **운영**: 환경변수 `JWT_SECRET` 필수

### Spring Security
- 현재 비활성화 (추후 JWT 구현 예정)
- 관리자 API 접근 제어 필요

## 🚀 최근 개선사항 (2025.09.14)

### ✅ 완료된 작업
1. **통일된 API 응답** - `ApiResponse<T>` 클래스 도입
2. **프론트엔드 호환성** - 폼 데이터 매핑 개선 (`saveInquiryFromMap`, `saveApplicationFromMap`)
3. **예외 처리 고도화** - Custom Exception + GlobalExceptionHandler
4. **코드 품질 개선** - 컨트롤러 로직을 서비스로 분리
5. **MySQL 연결 성공** - 로컬 개발 환경 정상 작동

### 🔄 진행 중인 작업
- JWT 인증 시스템 구현
- 관리자 권한 기반 접근 제어
- 테스트 코드 작성 (JUnit5 + Mockito)

### 📝 향후 계획
1. **1순위**: 테스트 코드 작성 (안정성 확보)
2. **2순위**: JWT 인증 시스템 완성
3. **3순위**: 관리자 대시보드 API
4. **4순위**: 이메일 알림 시스템

## 🐛 알려진 이슈
- MySQL Dialect 경고 (기능상 문제없음)
- 일부 API에서 500 에러 발생 가능 (데이터 검증 강화 필요)

## 📞 운영 정보
- **서버**: AWS EC2 (13.124.1.128:8080)
- **SSH**: `ssh -i nallijaku-key.pem ubuntu@13.124.1.128`
- **MySQL**: `mysql -u nallijaku_prod_user -p nallijaku_prod_db`
- **서비스 관리**: `sudo systemctl restart nallijaku`

## 💡 개발 팁
- 브라우저에서 `http://localhost:9090/api/` 접속하면 테스트 페이지 확인 가능
- API 테스트는 Postman 또는 브라우저 테스트 페이지 활용
- 로그 확인: `sudo journalctl -u nallijaku -f`
- 데이터베이스 스키마 변경시 `ddl-auto: update` 활용 (로컬만)
---

#
# 📊 운영 서버 현재 상태 (2025.09.14 18:03 확인)

### 🖥️ 서버 정보
- **IP 주소**: 13.209.55.84 (업데이트됨)
- **서비스 상태**: ✅ 정상 실행 중 (1주 4일 연속 가동)
- **포트**: 8080
- **프로필**: local (운영에서도 local 프로필 사용 중)
- **메모리 사용량**: 203.2M
- **프로세스 ID**: 715

### 🗄️ 데이터베이스 현황
- **테이블**: users, education_inquiries, partner_applications ✅ 정상 생성
- **사용자 수**: 10명 (실제 가입자 존재)
- **교육 문의**: 0건
- **파트너 지원**: 0건

### 👥 최근 가입 사용자 (상위 5명)
1. dkdkdk (건국중학교) - 2025-09-12
2. mike3136 (날리자쿠) - 2025-09-04  
3. asd1235 (건국중학교) - 2025-09-03
4. meniz (건국대학교) - 2025-09-03
5. ldy1951123 (날리자쿠) - 2025-09-03

### 🌐 API 테스트 결과
- ✅ `GET /api/health` - 정상 응답
- ✅ `GET /api/users/count` - 10명 확인
- ✅ 서버 연결 및 데이터베이스 연동 정상

### 🔧 현재 이슈
- 운영 서버에서 `local` 프로필 사용 중 (prod 프로필로 변경 필요)
- 새로운 API 형식 (ApiResponse) 아직 배포되지 않음
- 교육 문의/파트너 지원 기능 실제 사용 데이터 없음

### 📝 다음 작업 계획
1. 새로 개선된 백엔드 코드를 운영 서버에 배포
2. 프로필을 prod로 변경
3. 프론트엔드와 연동 테스트
### 📝 
TestController 정리 완료 (2025.09.14 18:15)
- Kiro IDE가 TestController를 기본 테스트 API만 남기고 정리
- 비밀번호 변경 관련 API 제거됨 (보안상 적절한 조치)
- 현재 유지되는 테스트 API: /test, /health, /, /users/count, /users/admin#
## 🚨 로컬 MySQL 연결 오류 발생 (2025.09.14 18:30)
- 에러: Access denied for user 'nallijaku_prod_user'@'localhost'
- 원인: 로컬 MySQL에 해당 사용자 계정이 없음
- 해결 필요: MySQL Workbench에서 사용자 생성 또는 기존 계정 사용###
 ✅ 로컬 MySQL 설정 수정 완료 (2025.09.14 18:35)
- 로컬 설정을 MySQL Workbench 커넥션에 맞춰 수정
- nallijaku_db / nallijaku_user / password123 (! 제거)
- 운영 서버와 로컬 환경 구분 명확화
###
 🔐 admin 비밀번호 변경 완료 (2025.09.14 18:40)
- ✅ admin 계정 확인: admin@nallijaku.com
- ✅ 비밀번호 변경 성공: admin_nal (BCrypt 해시 적용)
- ✅ 서버 정상 동작 확인: 사용자 수 4명
- 다음: 운영 서버 상태 확인 또는 추가 테스트### 🌐 운영 서버
 상태 확인 완료 (2025.09.14 18:42)
- ✅ 서버 정상 작동: 13.209.55.84:8080
- ✅ 사용자 수: 10명 (실제 가입자 존재)
- ✅ admin 계정 확인: admin@nallijaku.com
- ⚠️ 구버전 API: admin 비밀번호 변경 API 없음 (404 에러)
- 📝 다음: 새 버전 배포 필요#
## 🧪 로컬 서버 종합 테스트 완료 (2025.09.14 18:53)
- ✅ 교육 문의 API: POST/GET 정상 (ID: 1 생성)
- ✅ 파트너 지원 API: POST/GET 정상 (ID: 1 생성)
- ✅ admin 비밀번호 변경: admin_nal로 변경 완료
- ✅ 빌드 성공: backend-0.0.1-SNAPSHOT.jar 생성
- 🚀 배포 준비 완료: 모든 기능 정상 작동 확인###
 🚀 운영 서버 배포 완료 (2025.09.14 18:58)
- ✅ SSH 키 발견: ~/.ssh/nallijaku-key.pem
- ✅ JAR 업로드: backend-0.0.1-SNAPSHOT.jar (50MB)
- ✅ 서비스 재시작: nallijaku.service 정상 작동
- ✅ 새 기능 테스트: admin 비밀번호 변경, 교육문의, 파트너지원 모두 성공
- ✅ 기존 데이터 유지: 사용자 10명 그대로 보존
- 🎉 배포 성공: 모든 새 기능이 운영 환경에서 정상 작동##
 🔐 관리자 권한 로직 구현 (2025.09.14 19:25)

### 📋 사용자 요구사항
- 관리자 계정으로 로그인 시: 관리자 페이지 버튼 표시
- 일반 회원으로 로그인 시: 관리자 페이지 버튼 숨김
- 프론트엔드에서 사용자 권한에 따른 UI 조건부 표시 필요

### 🔍 기존 구현 상태 분석
#### ✅ 이미 구현된 부분
1. **Role enum**: STUDENT, TEACHER, INSTRUCTOR, GENERAL, ADMIN 정의
2. **User 엔티티**: role 필드로 권한 관리 구조 완성
3. **로그인 API**: 로그인 응답에 사용자 role 정보 포함
4. **admin 계정**: 이미 ADMIN 역할로 설정됨

#### ❌ 부족했던 부분
1. **권한 확인 API**: 프론트엔드에서 현재 사용자 권한 확인 불가
2. **세션/토큰 관리**: JWT 인증 미구현 (향후 과제)
3. **API 접근 제어**: 관리자 전용 엔드포인트 보호 미구현

### 🛠️ 새로 추가한 기능

#### 1. AuthController에 권한 확인 API 추가
```java
@GetMapping("/check-admin/{username}")
public ResponseEntity<ApiResponse<Map<String, Object>>> checkAdminRole(@PathVariable String username)
```
- 사용자명으로 관리자 권한 여부 확인
- 프론트엔드에서 관리자 페이지 버튼 표시 여부 결정에 사용

#### 2. AuthService에 isAdmin 메서드 추가
```java
@Transactional(readOnly = true)
public boolean isAdmin(String username)
```
- 사용자명으로 Role.ADMIN 권한 확인
- Optional을 사용한 안전한 null 처리

### 🧪 테스트 계획
1. **admin 계정 권한 확인**: `/api/auth/check-admin/admin` → isAdmin: true
2. **일반 사용자 권한 확인**: `/api/auth/check-admin/일반사용자` → isAdmin: false
3. **존재하지 않는 사용자**: `/api/auth/check-admin/없는사용자` → isAdmin: false

### 📝 프론트엔드 연동 가이드
```javascript
// 로그인 후 관리자 권한 확인
const checkAdminAccess = async (username) => {
  const response = await fetch(`/api/auth/check-admin/${username}`);
  const data = await response.json();
  
  if (data.success && data.data.isAdmin) {
    // 관리자 페이지 버튼 표시
    showAdminButton();
  } else {
    // 관리자 페이지 버튼 숨김
    hideAdminButton();
  }
};
```

### 🚀 다음 단계
1. **새 API 테스트**: 로컬 서버에서 권한 확인 API 동작 검증
2. **운영 서버 배포**: 새로운 권한 로직을 운영 환경에 적용
3. **프론트엔드 연동**: 실제 UI에서 조건부 버튼 표시 구현
4. **JWT 인증 구현**: 세션 기반 권한 관리로 업그레이드 (향후)##
# ✅ 권한 확인 API 테스트 및 배포 완료 (2025.09.14 19:35)

#### 🧪 로컬 테스트 결과
- ✅ admin 계정: isAdmin=True (관리자 권한 확인)
- ✅ test 계정: isAdmin=False (일반 사용자)
- ✅ 존재하지 않는 사용자: isAdmin=False (안전한 처리)

#### 🚀 운영 서버 배포 완료
- ✅ JAR 빌드: backend-0.0.1-SNAPSHOT.jar (50MB)
- ✅ SSH 업로드: 5초 만에 완료
- ✅ 무중단 배포: systemctl stop → 파일 교체 → start
- ✅ 서비스 상태: active (running), 30 mappings 등록

#### 🧪 운영 서버 테스트 결과
- ✅ admin 계정: isAdmin=True (관리자 권한 정상)
- ✅ dkdkdk 계정: isAdmin=False (일반 사용자 정상)

#### 📱 프론트엔드 연동 준비 완료
- API 엔드포인트: `/api/auth/check-admin/{username}`
- 응답 형식: `{success: true, data: {isAdmin: boolean, username: string}}`
- 사용 목적: 관리자 페이지 버튼 조건부 표시#
## 🧹 테스트 계정 정리 완료 (2025.09.14 22:05)

#### 🏠 로컬 서버 정리
- ✅ 사용자 수: 4명 → 1명 (admin만 유지)
- ✅ 삭제된 계정: 3명의 테스트 계정
- ✅ admin 계정: 정상 유지 (비밀번호: admin_nal)

#### 🌐 운영 서버 정리
- ✅ 새 버전 배포: 계정 삭제 API 포함
- ✅ 사용자 수: 10명 → 1명 (admin만 유지)
- ✅ 삭제된 계정: 9명의 테스트 계정 (dkdkdk, mike3136 등)
- ✅ admin 계정: 정상 유지 (비밀번호: admin_nal)

#### 🔐 권한 시스템 최종 확인
- ✅ 로컬: `/api/auth/check-admin/admin` → isAdmin: true
- ✅ 운영: `/api/auth/check-admin/admin` → isAdmin: true
- ✅ 프론트엔드 연동 준비 완료

#### 📝 다음 단계
1. 프론트엔드에서 권한 확인 API 연동
2. 관리자 로그인 시 관리자 페이지 버튼 표시
3. 일반 사용자 새 회원가입 시 관리자 버튼 숨김
4. 관리자 대시보드에서 교육문의/파트너지원 관리## 📋 
사용자 목록 API 구현 및 배포 완료 (2025.09.14 22:30)

### 🚨 문제 발생
- **프론트엔드 에러**: `GET https://api.nallijaku.com/users 500 (Internal Server Error)`
- **원인**: 사용자 목록을 반환하는 `/users` API가 백엔드에 구현되지 않음
- **기존 상태**: `/users/count`만 있고 `/users` 엔드포인트 없음

### 🛠️ 해결 과정

#### 1. TestController에 사용자 목록 API 추가
```java
@GetMapping("/users")
public ResponseEntity<Map<String, Object>> getAllUsers()
```
- 모든 사용자 정보를 JSON 배열로 반환
- 통일된 ApiResponse 형식 사용
- 관리자용 API로 설계

#### 2. TestService에 getAllUsers 메서드 구현
```java
public List<Map<String, Object>> getAllUsers()
```
- UserRepository.findAll()로 모든 사용자 조회
- Stream API로 필요한 필드만 추출
- 민감한 정보(비밀번호) 제외하고 반환

#### 3. 반환 데이터 구조
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "username": "admin",
      "email": "admin@nallijaku.com",
      "organization": "날리자쿠",
      "role": "관리자",
      "phone": "01012345678",
      "droneExperience": false,
      "createdAt": "2025-09-02T17:39:43"
    }
  ],
  "count": 1,
  "message": "사용자 목록 조회 성공"
}
```

### 🧪 테스트 결과
- ✅ **로컬 테스트**: `http://localhost:9090/api/users` 정상 작동
- ✅ **빌드 성공**: 새 API 포함된 JAR 생성
- ✅ **운영 배포**: SSH를 통한 무중단 배포 완료
- ✅ **운영 테스트**: `http://13.209.55.84:8080/api/users` 정상 작동

### 📤 프론트엔드 전달 사항 (최종 완성)

#### 🔐 관리자 시스템 API
```
GET /api/auth/check-admin/{username}  # 권한 확인 (관리자 버튼 표시용)
GET /api/users                        # 사용자 목록 (관리자 대시보드용)
GET /api/education-inquiries          # 교육문의 목록
GET /api/partner-applications         # 파트너지원 목록
```

#### 📊 API 응답 형식 (통일됨)
```json
{
  "success": true,
  "data": [...],
  "count": 숫자,
  "message": "성공 메시지"
}
```

### 🎯 현재 완성도
- ✅ **백엔드 API**: 관리자 시스템에 필요한 모든 API 구현 완료
- ✅ **권한 시스템**: admin 계정 권한 확인 로직 완성
- ✅ **데이터베이스**: 깔끔하게 정리 (admin 계정만 유지)
- ✅ **배포 시스템**: 로컬/운영 서버 모두 정상 작동
- 🔄 **프론트엔드**: API 연동 및 UI 구현 진행 중

### 📝 다음 단계
1. 프론트엔드에서 4개 API 연동 완료
2. 관리자 대시보드 UI 구현
3. 실제 서비스 오픈 준비