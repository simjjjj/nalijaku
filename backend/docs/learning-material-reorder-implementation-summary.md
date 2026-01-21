# 학습자료 순서 변경 기능 구현 완료

## ✅ 구현 완료 항목

### 1. 데이터베이스 스키마 변경
- **파일**: `src/main/resources/db/migration/V3__add_display_order_to_learning_materials.sql`
- **변경사항**:
  - `learning_materials` 테이블에 `display_order` 컬럼 추가
  - 인덱스 생성 (성능 최적화)
  - 기존 데이터에 순서 자동 부여 (생성일 기준)

### 2. 엔티티 수정
- **파일**: `entity/LearningMaterial.java`
- **변경사항**:
  - `displayOrder` 필드 추가
  - Getter/Setter 추가

### 3. DTO 추가
- **파일**: `dto/MaterialOrderRequest.java` (신규)
- **내용**:
  - 순서 변경 요청 DTO
  - `OrderItem` 내부 클래스 (id, order)
  - Validation 추가

### 4. Repository 수정
- **파일**: `repository/LearningMaterialRepository.java`
- **추가 메서드**:
  - `findAllOrderByDisplayOrder()`: displayOrder로 정렬된 전체 목록
  - `findByCategoryOrderByDisplayOrder()`: 카테고리별 정렬된 목록

### 5. Service 수정
- **파일**: `service/LearningMaterialService.java`
- **추가 메서드**:
  - `reorderMaterials()`: 순서 변경 처리
  - `getAllMaterialsOrderByDisplayOrder()`: 정렬된 목록 조회

### 6. Controller 수정
- **파일**: `controller/LearningMaterialController.java`
- **추가 API**:
  - `PATCH /api/resources/reorder`: 순서 변경 API
- **수정 API**:
  - `GET /api/resources`: displayOrder로 정렬하도록 변경

### 7. 보안 설정
- **파일**: `config/SecurityConfig.java`
- **변경사항**:
  - `PATCH /api/resources/reorder`: ADMIN 권한 필요

### 8. 문서화
- **파일**: `docs/learning-material-reorder-api.md`
- **내용**:
  - API 명세
  - 사용 예시
  - 배포 가이드
  - 문제 해결

---

## 📋 API 명세

### 순서 변경 API
```
PATCH /api/resources/reorder
Authorization: Bearer {admin_token}
Content-Type: application/json

Request:
{
  "orders": [
    { "id": 1, "order": 1 },
    { "id": 3, "order": 2 },
    { "id": 2, "order": 3 }
  ]
}

Response (200):
{
  "success": true,
  "message": "강의 순서가 변경되었습니다"
}
```

### 목록 조회 API (수정됨)
```
GET /api/resources

Response:
{
  "success": true,
  "message": "학습자료 목록 조회 성공",
  "data": [
    {
      "id": 1,
      "title": "드론 기초",
      "displayOrder": 1,
      ...
    }
  ]
}
```

---

## 🚀 배포 방법

### 1. 로컬 테스트
```bash
# 백엔드 빌드
cd backend
mvnw.cmd clean package -DskipTests

# 로컬 실행
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
```

### 2. 운영 서버 배포
```bash
cd backend/deploy
deploy.cmd
```

### 3. 배포 확인
```bash
# 로그 확인
logs.cmd

# API 테스트
curl -X GET https://api.nallijaku.com/api/resources
```

---

## 🔍 테스트 방법

### Postman 테스트

**1. 순서 변경**
```
PATCH https://api.nallijaku.com/api/resources/reorder
Authorization: Bearer {admin_token}

Body:
{
  "orders": [
    { "id": 1, "order": 1 },
    { "id": 2, "order": 2 }
  ]
}
```

**2. 목록 조회 (순서 확인)**
```
GET https://api.nallijaku.com/api/resources
```

### 데이터베이스 확인
```sql
-- 순서 확인
SELECT id, title, display_order, created_at 
FROM learning_materials 
ORDER BY display_order;

-- 순서가 NULL인 항목 확인
SELECT id, title, display_order 
FROM learning_materials 
WHERE display_order IS NULL;
```

---

## 📝 주의사항

1. **Flyway 마이그레이션**
   - V3 마이그레이션이 자동으로 실행됨
   - 기존 데이터에 자동으로 순서 부여됨

2. **권한 확인**
   - ADMIN 권한만 순서 변경 가능
   - 일반 사용자는 조회만 가능

3. **순서 번호**
   - 1부터 시작
   - 연속적이어야 함
   - 중복 불가

4. **정렬 우선순위**
   - displayOrder가 있으면 displayOrder 기준
   - displayOrder가 NULL이면 created_at 기준

---

## 🐛 문제 해결

### Q: 마이그레이션이 실행되지 않아요
A: 
```bash
# Flyway 상태 확인
SELECT * FROM flyway_schema_history;

# 수동 실행 (필요시)
cd backend/deploy
run-sql.cmd V3__add_display_order_to_learning_materials.sql
```

### Q: 순서가 변경되지 않아요
A:
1. ADMIN 권한 확인
2. 로그 확인: `logs.cmd`
3. DB 확인: `SELECT * FROM learning_materials ORDER BY display_order;`

### Q: 일부만 순서가 변경돼요
A: 모든 학습자료의 순서를 포함해서 요청해야 합니다.

---

## 📊 변경 파일 목록

### 신규 파일
- `src/main/resources/db/migration/V3__add_display_order_to_learning_materials.sql`
- `src/main/java/com/nallijaku/backend/dto/MaterialOrderRequest.java`
- `docs/learning-material-reorder-api.md`
- `docs/learning-material-reorder-implementation-summary.md`

### 수정 파일
- `src/main/java/com/nallijaku/backend/entity/LearningMaterial.java`
- `src/main/java/com/nallijaku/backend/repository/LearningMaterialRepository.java`
- `src/main/java/com/nallijaku/backend/service/LearningMaterialService.java`
- `src/main/java/com/nallijaku/backend/controller/LearningMaterialController.java`
- `src/main/java/com/nallijaku/backend/config/SecurityConfig.java`

---

## ✨ 다음 단계

1. **로컬 테스트**
   - 순서 변경 API 테스트
   - 목록 조회 순서 확인

2. **운영 배포**
   - `deploy.cmd` 실행
   - 마이그레이션 자동 실행 확인

3. **프론트엔드 연동**
   - 드래그 앤 드롭 UI 구현
   - API 호출 연동

---

**작성일**: 2026-01-16
**작성자**: 날리자쿠 백엔드팀
**상태**: ✅ 구현 완료, 배포 대기
