# 학습자료 순서 변경 API

## 개요
관리자가 드래그 앤 드롭으로 학습자료의 표시 순서를 변경할 수 있는 API입니다.

## API 명세

### 1. 순서 변경
**엔드포인트**: `PATCH /api/resources/reorder`

**권한**: ADMIN

**요청 헤더**:
```
Authorization: Bearer {admin_token}
Content-Type: application/json
```

**요청 본문**:
```json
{
  "orders": [
    { "id": 1, "order": 1 },
    { "id": 3, "order": 2 },
    { "id": 2, "order": 3 },
    { "id": 5, "order": 4 }
  ]
}
```

**필드 설명**:
- `orders`: 순서 정보 배열 (필수)
  - `id`: 학습자료 ID (필수)
  - `order`: 새로운 순서 (필수, 1부터 시작)

**응답 (성공 - 200)**:
```json
{
  "success": true,
  "message": "강의 순서가 변경되었습니다"
}
```

**응답 (실패 - 403 Forbidden)**:
```json
{
  "success": false,
  "message": "권한이 없습니다",
  "code": "FORBIDDEN"
}
```

**응답 (실패 - 404 Not Found)**:
```json
{
  "success": false,
  "message": "학습자료를 찾을 수 없습니다. ID: 999",
  "code": "NOT_FOUND"
}
```

**응답 (실패 - 400 Bad Request)**:
```json
{
  "success": false,
  "message": "순서 정보는 필수입니다",
  "code": "VALIDATION_ERROR"
}
```

---

### 2. 학습자료 목록 조회 (순서 적용)
**엔드포인트**: `GET /api/resources`

**권한**: 공개

**변경 사항**:
- 응답 데이터가 `display_order` 필드 기준으로 정렬됨
- `display_order`가 NULL인 경우 `created_at` 기준으로 정렬

**응답**:
```json
{
  "success": true,
  "message": "학습자료 목록 조회 성공",
  "data": [
    {
      "id": 1,
      "title": "드론 기초",
      "displayOrder": 1,
      ...
    },
    {
      "id": 3,
      "title": "드론 조종",
      "displayOrder": 2,
      ...
    }
  ],
  "count": 2
}
```

---

## 데이터베이스 스키마

### learning_materials 테이블
```sql
ALTER TABLE learning_materials 
ADD COLUMN display_order INT NULL COMMENT '표시 순서 (드래그 앤 드롭용)';

CREATE INDEX idx_learning_materials_display_order 
ON learning_materials(display_order);
```

---

## 사용 예시

### 프론트엔드 코드 예시

```typescript
// 순서 변경 함수
async function reorderMaterials(materials: Material[]) {
  const orders = materials.map((material, index) => ({
    id: material.id,
    order: index + 1
  }));

  const response = await fetch('/api/resources/reorder', {
    method: 'PATCH',
    headers: {
      'Authorization': `Bearer ${adminToken}`,
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ orders })
  });

  const result = await response.json();
  
  if (result.success) {
    console.log('순서 변경 성공');
  } else {
    console.error('순서 변경 실패:', result.message);
  }
}

// 드래그 앤 드롭 핸들러
function handleDragEnd(result: DropResult) {
  if (!result.destination) return;

  const items = Array.from(materials);
  const [reorderedItem] = items.splice(result.source.index, 1);
  items.splice(result.destination.index, 0, reorderedItem);

  setMaterials(items);
  reorderMaterials(items);
}
```

---

## 배포 가이드

### 1. 데이터베이스 마이그레이션
```bash
# 로컬 환경
mysql -u nallijaku_user -p nallijaku_db < alter-learning-materials-add-display-order.sql

# 운영 환경
cd backend/deploy
run-sql.cmd alter-learning-materials-add-display-order.sql
```

### 2. 백엔드 배포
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

## 주의사항

1. **권한 확인**: ADMIN 권한이 있는 사용자만 순서 변경 가능
2. **전체 순서 전송**: 순서 변경 시 모든 학습자료의 순서를 전송해야 함
3. **순서 번호**: 1부터 시작하며 연속적이어야 함
4. **트랜잭션**: 순서 변경은 트랜잭션으로 처리되어 일부만 실패하는 경우 없음

---

## 테스트

### Postman 테스트

**1. 순서 변경 테스트**
```
PATCH https://api.nallijaku.com/api/resources/reorder
Authorization: Bearer {admin_token}
Content-Type: application/json

Body:
{
  "orders": [
    { "id": 1, "order": 1 },
    { "id": 2, "order": 2 }
  ]
}
```

**2. 목록 조회 테스트**
```
GET https://api.nallijaku.com/api/resources
```

---

## 문제 해결

### Q: 순서가 변경되지 않아요
A: 
1. ADMIN 권한 확인
2. 백엔드 로그 확인 (`logs.cmd`)
3. 데이터베이스에서 `display_order` 컬럼 확인

### Q: 일부 학습자료만 순서가 변경돼요
A: 모든 학습자료의 순서를 포함해서 요청해야 합니다.

### Q: 순서가 NULL로 표시돼요
A: 데이터베이스 마이그레이션이 제대로 실행되었는지 확인하세요.

---

**작성일**: 2026-01-16
**작성자**: 날리자쿠 개발팀
