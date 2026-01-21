# 계층형 카테고리 시스템 마이그레이션 가이드

## 변경 사항 요약

### 1. 학습자료 API 응답 형식 변경

**이전 (ENUM 방식)**
```json
{
  "id": 1,
  "category": "DRONE",
  "title": "드론 기초"
}
```

**현재 (계층형 카테고리)**
```json
{
  "id": 1,
  "category": "드론",  // 문자열로 변경
  "title": "드론 기초"
}
```

### 2. 새로운 카테고리 API

#### 전체 카테고리 조회 (계층 구조)
```
GET /api/categories
```

**응답 예시:**
```json
{
  "success": true,
  "message": "카테고리 목록을 조회했습니다",
  "data": {
    "categories": [
      {
        "id": 1,
        "name": "전체",
        "parentId": null,
        "subCategories": []
      },
      {
        "id": 2,
        "name": "창업",
        "parentId": null,
        "subCategories": [
          {"id": 6, "name": "배송", "parentId": 2},
          {"id": 7, "name": "물류", "parentId": 2},
          {"id": 8, "name": "마케팅", "parentId": 2}
        ]
      }
    ]
  }
}
```

#### 모든 서브카테고리 조회 (평면 구조)
```
GET /api/categories/subcategories
```

**응답 예시:**
```json
{
  "success": true,
  "message": "서브카테고리 목록을 조회했습니다",
  "data": [
    {"id": 6, "name": "배송", "parentId": 2},
    {"id": 7, "name": "물류", "parentId": 2},
    {"id": 8, "name": "마케팅", "parentId": 2}
  ]
}
```

### 3. 학습자료 조회 API

#### 전체 학습자료 조회
```
GET /api/resources
```

#### 카테고리별 조회 (ID 또는 이름)
```
GET /api/resources?category=드론
GET /api/resources?category=3
```

#### 서브카테고리별 조회
```
GET /api/resources/subcategories?subCategory=배송
```

### 4. 관리자 카테고리 관리 API

#### 서브카테고리 생성
```
POST /api/admin/categories/subcategories
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "새로운 서브카테고리",
  "parentId": 2
}
```

**응답:**
```json
{
  "success": true,
  "message": "서브카테고리가 생성되었습니다",
  "data": {
    "id": 16,
    "name": "새로운 서브카테고리",
    "parentId": 2
  }
}
```

#### 서브카테고리 삭제 (이름으로)
```
DELETE /api/admin/categories/{parentName}/subcategories/{subName}
Authorization: Bearer {token}

예: DELETE /api/admin/categories/창업/subcategories/물류
```

**응답:**
```json
{
  "success": true,
  "message": "서브카테고리가 삭제되었습니다",
  "data": null
}
```

#### 카테고리 삭제 (ID로)
```
DELETE /api/admin/categories/{id}
Authorization: Bearer {token}

예: DELETE /api/admin/categories/6
```

## 프론트엔드 수정 가이드

### 1. 카테고리 렌더링 수정

**이전:**
```javascript
<div>{course.category}</div>  // 객체를 직접 렌더링 (에러 발생)
```

**현재:**
```javascript
<div>{course.category}</div>  // 문자열이므로 정상 작동
```

### 2. 카테고리 필터링

```javascript
// 메인 카테고리로 필터링
const filtered = courses.filter(c => c.category === "드론");

// 서브카테고리로 필터링 (API 사용)
const response = await axios.get('/api/resources/subcategories?subCategory=배송');
```

### 3. 관리자 페이지 - 서브카테고리 추가

```javascript
const addSubCategory = async (parentId, name) => {
  try {
    const response = await axios.post(
      '/api/admin/categories/subcategories',
      {
        name: name,
        parentId: parentId
      },
      {
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      }
    );
    console.log('서브카테고리 생성 성공:', response.data);
  } catch (error) {
    console.error('서브카테고리 생성 실패:', error.response?.data);
  }
};
```

### 4. 관리자 페이지 - 서브카테고리 삭제

```javascript
const deleteSubCategory = async (parentName, subName) => {
  try {
    const response = await axios.delete(
      `/api/admin/categories/${parentName}/subcategories/${subName}`,
      {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      }
    );
    console.log('서브카테고리 삭제 성공:', response.data);
  } catch (error) {
    console.error('서브카테고리 삭제 실패:', error.response?.data);
  }
};
```

## 현재 카테고리 구조

### 메인 카테고리
1. 전체 (서브카테고리 없음)
2. 창업 → 배송, 물류, 마케팅
3. 드론 → 기초, 조종, 촬영
4. AI → 머신러닝, 딥러닝
5. 환경 → 친환경, 재생에너지

## 주의사항

1. **인증 필요**: 관리자 API는 JWT 토큰이 필요합니다
2. **CORS 설정**: `https://nallijaku.com`, `https://www.nallijaku.com` 허용됨
3. **Validation**: 카테고리 이름은 필수이며 50자 이하여야 합니다
4. **CASCADE 삭제**: 메인 카테고리를 삭제하면 서브카테고리도 함께 삭제됩니다

## 문제 해결

### 400 Bad Request - "카테고리 이름은 필수입니다"
요청 본문에 `name` 필드가 없거나 빈 문자열입니다.

```json
// 올바른 요청
{
  "name": "새 카테고리",
  "parentId": 2
}

// 잘못된 요청
{
  "parentId": 2  // name 필드 누락
}
```

### 401 Unauthorized
JWT 토큰이 없거나 만료되었습니다. 로그인 후 새 토큰을 받으세요.

### 500 Internal Server Error
서버 로그를 확인하세요:
```bash
sudo journalctl -u nallijaku -n 100 --no-pager
```
