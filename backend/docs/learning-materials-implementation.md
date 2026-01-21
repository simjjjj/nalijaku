# 학습자료실 기능 구현 완료 (2025-01-19)

## ✅ 구현 완료 내역

### 1. 백엔드 구조
- **Entity**: `LearningMaterial.java` - 학습자료 엔티티
- **Repository**: `LearningMaterialRepository.java` - 데이터 액세스
- **Service**: `LearningMaterialService.java` - 비즈니스 로직
- **Controller**: `LearningMaterialController.java` - REST API
- **파일 업로드**: `FileStorageService.java` - 이미지 업로드 처리
- **설정**: `FileUploadConfig.java` - 정적 리소스 서빙
- **예외 처리**: `MaterialNotFoundException.java`

### 2. 데이터베이스
```sql
-- 테이블: learning_materials
- id (BIGINT, AUTO_INCREMENT)
- category (VARCHAR(50))
- image (VARCHAR(255))
- alt (VARCHAR(100))
- instructor (VARCHAR(50))
- title (VARCHAR(200))
- subtitle (TEXT)
- description (TEXT)
- price (INT, DEFAULT 0)
- duration (VARCHAR(20))
- level (VARCHAR(20)) - 초급/중급/고급
- created_at (DATETIME)
- updated_at (DATETIME)

-- 초기 데이터: 12개 학습자료
```

### 3. API 엔드포인트

#### 조회 API
```
GET  /api/resources                     - 전체 목록
GET  /api/resources?category=진로        - 카테고리별
GET  /api/resources?instructor=유한상 강사 - 강사별
GET  /api/resources?level=초급           - 난이도별
GET  /api/resources/{id}                - 상세 조회
GET  /api/resources/categories          - 카테고리 목록
GET  /api/resources/instructors         - 강사 목록
GET  /api/resources/recent              - 최근 10개
GET  /api/resources/count               - 총 개수
```

#### 관리자 API
```
POST   /api/resources/upload-image      - 이미지 업로드
POST   /api/resources                   - 학습자료 등록 (이미지 포함)
POST   /api/resources/json              - 학습자료 등록 (JSON)
PUT    /api/resources/{id}              - 수정
DELETE /api/resources/{id}              - 삭제
```

#### 이미지 접근
```
GET  /api/학습자료/{파일명}              - 이미지 파일 서빙
예: https://api.nallijaku.com/학습자료/진로-배송.png
```

### 4. 파일 구조
```
backend/
├── uploads/
│   └── 학습자료/
│       ├── 진로-배송.png
│       ├── 항공법 atoz.png
│       ├── 군드론.png
│       ├── 드론기초자료.png
│       ├── 진로-방제.png
│       ├── 진로-촬영.png
│       ├── 항공역학.png
│       ├── 드론 조종.png
│       ├── 진로-소방.png
│       ├── 진로-스포츠.png
│       ├── 진로-시설.png
│       └── 항공촬영.png
```

### 5. 운영 서버 배포 완료
- **서버 IP**: 13.209.55.84
- **도메인**: https://api.nallijaku.com
- **데이터베이스**: nallijaku_prod_db
- **MySQL 사용자**: nallijaku_prod_user
- **데이터**: 12개 학습자료 삽입 완료

## 📋 초기 데이터 (12개)

| ID | 카테고리 | 제목 | 강사 | 난이도 |
|----|---------|------|------|--------|
| 1 | 진로 | 진로-배송 | 유한상 강사 | 초급 |
| 2 | 항공법 | 항공법 A to Z | 하가연 강사 | 중급 |
| 3 | 군 드론 | 군드론 | 하가연 강사 | 중급 |
| 4 | 드론 기초 | 드론 기초 자료 | 유한상 강사 | 초급 |
| 5 | 진로 | 진로-방제 | 임승원 강사 | 중급 |
| 6 | 진로 | 진로-촬영 | 하가연 강사 | 중급 |
| 7 | 항공 역학 | 양력의 원리를 쉽게 배우는 교육자료 | 유한상 강사 | 중급 |
| 8 | 드론 조종 | 드론 조종법 고급편 | 유한상 강사 | 고급 |
| 9 | 진로 | 진로-소방 | 임승원 강사 | 중급 |
| 10 | 진로 | 진로-스포츠 | 하가연 강사 | 초급 |
| 11 | 진로 | 진로-시설점검드론 | 유한상 강사 | 중급 |
| 12 | 항공촬영기법 | 항공 촬영 기법 | 유한상 강사 | 고급 |

## 🎯 프론트엔드 연동 가이드

### 이미지 URL 생성
```javascript
const API_BASE_URL = 'https://api.nallijaku.com';
const imageUrl = `${API_BASE_URL}${material.image}`;
// 예: https://api.nallijaku.com/학습자료/진로-배송.png
```

### 학습자료 목록 조회
```javascript
const response = await fetch('https://api.nallijaku.com/resources');
const result = await response.json();
// result.data: 학습자료 배열
// result.count: 총 개수
```

### 관리자 - 새 강좌 추가
```javascript
// 방법 1: 이미지 먼저 업로드
const formData = new FormData();
formData.append('file', imageFile);
const uploadRes = await fetch('https://api.nallijaku.com/resources/upload-image', {
  method: 'POST',
  body: formData
});
const { filePath } = await uploadRes.json();

// 방법 2: 한 번에 업로드
const formData = new FormData();
formData.append('file', imageFile);
formData.append('category', '진로');
formData.append('title', '새 강좌');
// ... 나머지 필드
await fetch('https://api.nallijaku.com/resources', {
  method: 'POST',
  body: formData
});
```

## 🔧 유용한 SQL 쿼리

### 전체 목록 조회
```sql
SELECT id, category, title, instructor, level, duration 
FROM learning_materials 
ORDER BY id;
```

### 카테고리별 통계
```sql
SELECT category, COUNT(*) as count 
FROM learning_materials 
GROUP BY category;
```

### 새 강좌 추가
```sql
INSERT INTO learning_materials 
(category, image, alt, instructor, title, subtitle, description, price, duration, level, created_at, updated_at) 
VALUES 
('카테고리', '/학습자료/이미지.png', 'alt', '강사명', '제목', '부제목', '설명', 0, '2시간', '초급', NOW(), NOW());
```

### 강좌 수정
```sql
UPDATE learning_materials 
SET title = '새제목', description = '새설명', updated_at = NOW()
WHERE id = 1;
```

### 강좌 삭제
```sql
DELETE FROM learning_materials WHERE id = 13;
```

## 📊 통계

- **총 강좌 수**: 12개
- **카테고리**: 7개 (진로, 항공법, 군 드론, 드론 기초, 항공 역학, 드론 조종, 항공촬영기법)
- **강사**: 3명 (유한상, 하가연, 임승원)
- **난이도**: 초급(3), 중급(7), 고급(2)

## 🚀 배포 명령어

### 빌드 및 배포
```bash
# 1. 빌드
cd backend
./mvnw.cmd clean package -DskipTests

# 2. 업로드
scp -i C:\Users\82105\.ssh\nallijaku-key.pem target\backend-0.0.1-SNAPSHOT.jar ubuntu@13.209.55.84:/tmp/
scp -i C:\Users\82105\.ssh\nallijaku-key.pem -r uploads\학습자료 ubuntu@13.209.55.84:/tmp/

# 3. 서버 배포
ssh -i C:\Users\82105\.ssh\nallijaku-key.pem ubuntu@13.209.55.84
sudo systemctl stop nallijaku
sudo mv /tmp/backend-0.0.1-SNAPSHOT.jar /opt/nallijaku/app.jar
sudo chown nallijaku:nallijaku /opt/nallijaku/app.jar
sudo mkdir -p /opt/nallijaku/uploads/학습자료
sudo mv /tmp/학습자료/* /opt/nallijaku/uploads/학습자료/
sudo chown -R nallijaku:nallijaku /opt/nallijaku/uploads
sudo systemctl start nallijaku
```

## ✅ 완료 체크리스트

- [x] Entity, Repository, Service, Controller 구현
- [x] 파일 업로드 기능 구현
- [x] 정적 리소스 서빙 설정
- [x] 예외 처리 추가
- [x] 데이터베이스 테이블 생성
- [x] 초기 데이터 12개 삽입
- [x] 이미지 파일 업로드 (로컬/서버)
- [x] 운영 서버 배포 완료
- [x] API 테스트 완료

## 📝 다음 작업

- [ ] 프론트엔드 연동 테스트
- [ ] 관리자 페이지에서 강좌 추가/수정/삭제 기능 테스트
- [ ] 이미지 최적화 (리사이징, 압축)
- [ ] 페이징 구현 (대량 데이터 대비)
- [ ] 검색 기능 강화
- [ ] 조회수 기능 추가

---
**작성일**: 2025-01-19  
**작성자**: Backend Developer  
**상태**: ✅ 배포 완료
