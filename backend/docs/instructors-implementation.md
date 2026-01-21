# 강사소개 기능 구현 완료 (2025-11-28)

## ✅ 구현 완료 내역

### 1. 백엔드 구조
- **Entity**: `Instructor.java` - 강사 엔티티
- **Repository**: `InstructorRepository.java` - 데이터 액세스
- **Service**: `InstructorService.java` - 비즈니스 로직
- **Controller**: `InstructorController.java` - REST API
- **DTO**: `InstructorResponse.java`, `InstructorDetailResponse.java`
- **예외 처리**: `InstructorNotFoundException.java`

### 2. 데이터베이스
```sql
-- 테이블: instructors
- id (BIGINT, AUTO_INCREMENT)
- name (VARCHAR(50))
- region (VARCHAR(20))
- subtitle (VARCHAR(200))
- image_url (VARCHAR(500))
- profile_description (TEXT)
- curriculum (TEXT)
- is_featured (BOOLEAN) - 배너 표시 여부
- created_at (TIMESTAMP)

-- 초기 데이터: 4명의 강사
```

### 3. API 엔드포인트

#### 조회 API
```
GET  /api/instructors                - 전체 강사 목록
GET  /api/instructors?region=서울     - 지역별 강사 목록
GET  /api/instructors/featured       - Featured 강사 (배너용)
GET  /api/instructors/{id}           - 강사 상세 정보
```

#### 이미지 접근
```
GET  /강사소개/{파일명}              - 강사 이미지 파일 서빙
예: https://api.nallijaku.com/강사소개/dongyeon.jpeg
```

### 4. 파일 구조
```
backend/
├── uploads/
│   └── 강사소개/
│       ├── dongyeon.jpeg
│       ├── hansang.png
│       ├── seungwon.png
│       └── minsang.png
```

### 5. 운영 서버 배포 완료
- **서버 IP**: 13.209.55.84
- **도메인**: https://api.nallijaku.com
- **데이터베이스**: nallijaku_prod_db
- **MySQL 사용자**: nallijaku_prod_user
- **데이터**: 4명의 강사 정보 삽입 완료

## 📋 초기 데이터 (4명)

| ID | 이름 | 지역 | 부제목 | Featured |
|----|------|------|--------|----------|
| 1 | 이동연 | 수원 | 코딩으로 배우는 드론 | false |
| 2 | 유한상 | 충북 | 대한드론협회 주강사 출신 | false |
| 3 | 임승원 | 서울 | 드론으로 세상을 열다 | false |
| 4 | 이민상 | 경남 | 드론운용병 출신 강사 | true |

## 🎯 프론트엔드 연동 가이드

### 이미지 URL 생성
```javascript
const API_BASE_URL = 'https://api.nallijaku.com';
const imageUrl = `${API_BASE_URL}${instructor.imageUrl}`;
// 예: https://api.nallijaku.com/강사소개/dongyeon.jpeg
```

### 전체 강사 목록 조회
```javascript
const response = await fetch('https://api.nallijaku.com/api/instructors');
const instructors = await response.json();
// instructors: 강사 배열
```

### 지역별 강사 조회
```javascript
const response = await fetch('https://api.nallijaku.com/api/instructors?region=서울');
const instructors = await response.json();
```

### Featured 강사 조회 (배너용)
```javascript
const response = await fetch('https://api.nallijaku.com/api/instructors/featured');
const featuredInstructor = await response.json();
// featuredInstructor: 단일 강사 객체
```

### 강사 상세 정보 조회
```javascript
const response = await fetch('https://api.nallijaku.com/api/instructors/1');
const instructor = await response.json();
// instructor: 상세 정보 포함
```

## 🔧 유용한 SQL 쿼리

### 전체 강사 목록 조회
```sql
SELECT id, name, region, subtitle, is_featured 
FROM instructors 
ORDER BY id;
```

### 지역별 강사 조회
```sql
SELECT * FROM instructors 
WHERE region = '서울';
```

### Featured 강사 조회
```sql
SELECT * FROM instructors 
WHERE is_featured = true;
```

### 새 강사 추가
```sql
INSERT INTO instructors 
(name, region, subtitle, image_url, is_featured, created_at) 
VALUES 
('강사명', '지역', '부제목', '/강사소개/이미지.png', false, NOW());
```

### 강사 정보 수정
```sql
UPDATE instructors 
SET subtitle = '새 부제목', profile_description = '프로필 설명'
WHERE id = 1;
```

### Featured 강사 변경
```sql
-- 기존 Featured 해제
UPDATE instructors SET is_featured = false WHERE is_featured = true;
-- 새 Featured 설정
UPDATE instructors SET is_featured = true WHERE id = 4;
```

## 📊 통계

- **총 강사 수**: 4명
- **지역**: 4개 (수원, 충북, 서울, 경남)
- **Featured 강사**: 1명 (이민상)

## 🚀 배포 명령어

### 빌드 및 배포
```bash
# 1. 빌드
cd backend
.\mvnw.cmd clean package -DskipTests

# 2. 업로드
scp -i C:\Users\82105\.ssh\nallijaku-key.pem target\backend-0.0.1-SNAPSHOT.jar ubuntu@13.209.55.84:/tmp/
scp -i C:\Users\82105\.ssh\nallijaku-key.pem -r uploads\강사소개 ubuntu@13.209.55.84:/tmp/

# 3. 서버 배포
ssh -i C:\Users\82105\.ssh\nallijaku-key.pem ubuntu@13.209.55.84
sudo systemctl stop nallijaku
sudo mv /tmp/backend-0.0.1-SNAPSHOT.jar /opt/nallijaku/app.jar
sudo chown nallijaku:nallijaku /opt/nallijaku/app.jar
sudo mkdir -p /opt/nallijaku/uploads/강사소개
sudo mv /tmp/강사소개/* /opt/nallijaku/uploads/강사소개/
sudo chown -R nallijaku:nallijaku /opt/nallijaku/uploads
sudo systemctl start nallijaku
```

### 데이터베이스 설정
```bash
# SQL 파일 업로드
scp -i C:\Users\82105\.ssh\nallijaku-key.pem backend\instructors-setup.sql ubuntu@13.209.55.84:/tmp/

# SQL 실행
ssh -i C:\Users\82105\.ssh\nallijaku-key.pem ubuntu@13.209.55.84
mysql -u nallijaku_prod_user -p'password123!' nallijaku_prod_db < /tmp/instructors-setup.sql
```

## ✅ 완료 체크리스트

- [x] Entity, Repository, Service, Controller 구현
- [x] DTO 클래스 생성 (Response, DetailResponse)
- [x] 예외 처리 추가 (InstructorNotFoundException)
- [x] GlobalExceptionHandler에 예외 핸들러 추가
- [x] 데이터베이스 테이블 생성
- [x] 초기 데이터 4명 삽입
- [x] 강사 이미지 파일 업로드 (로컬/서버)
- [x] FileUploadConfig에 강사소개 경로 추가
- [x] 운영 서버 배포 완료
- [x] API 테스트 완료

## 🔍 API 테스트 결과

### 전체 강사 목록
```bash
curl https://api.nallijaku.com/api/instructors
# 결과: 4명의 강사 정보 반환 ✅
```

### Featured 강사
```bash
curl https://api.nallijaku.com/api/instructors/featured
# 결과: 이민상 강사 정보 반환 ✅
```

### 강사 상세 정보
```bash
curl https://api.nallijaku.com/api/instructors/1
# 결과: 이동연 강사 상세 정보 반환 ✅
```

## 📝 다음 작업

- [ ] 프론트엔드 연동 테스트
- [ ] 관리자 페이지에서 강사 추가/수정/삭제 기능 구현
- [ ] 강사 프로필 상세 정보 입력 (profile_description, curriculum)
- [ ] 강사 이미지 최적화 (리사이징, 압축)
- [ ] 강사별 담당 강좌 연결 기능

## 🐛 트러블슈팅

### 문제: API 호출 시 500 에러 발생
**원인**: `context-path: /api` 설정으로 인해 실제 경로가 `/api/api/instructors`가 되어야 함

**해결**: InstructorController의 `@RequestMapping`을 `/api/instructors`에서 `/instructors`로 변경
- 변경 전: `@RequestMapping("/api/instructors")`
- 변경 후: `@RequestMapping("/instructors")`

### 문제: 데이터베이스 INSERT 시 created_at 에러
**원인**: MySQL strict mode에서 created_at 필드에 기본값이 없음

**해결**: INSERT 문에 `created_at = NOW()` 명시적으로 추가

---
**작성일**: 2025-11-28  
**작성자**: Backend Developer  
**상태**: ✅ 배포 완료
