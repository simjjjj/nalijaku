# 카테고리 API 가이드

## 카테고리 목록 조회

### API 엔드포인트
```
GET /api/resources/categories
```

### 인증
- 인증 불필요 (공개 API)

### 응답 예시
```json
{
  "success": true,
  "message": "카테고리 목록 조회 성공",
  "data": [
    "전체",
    "창업",
    "드론",
    "AI",
    "환경"
  ],
  "count": 5
}
```

### 카테고리 설명
- **전체**: 모든 학습자료 표시
- **창업**: 창업 관련 학습자료
- **드론**: 드론 관련 학습자료
- **AI**: AI 관련 학습자료
- **환경**: 환경 관련 학습자료

## 카테고리별 학습자료 조회

### API 엔드포인트
```
GET /api/resources?category={카테고리명}
```

### 예시
```
GET /api/resources?category=전체
GET /api/resources?category=창업
GET /api/resources?category=드론
GET /api/resources?category=AI
GET /api/resources?category=환경
```

### 응답 예시
```json
{
  "success": true,
  "message": "학습자료 목록 조회 성공",
  "data": [
    {
      "id": 1,
      "category": "DRONE",
      "title": "드론 기초 자료",
      "instructor": "홍길동",
      "image": "/학습자료/drone-basic.jpg",
      "price": 0,
      "duration": "2시간",
      "level": "초급"
    }
  ],
  "count": 1
}
```

## 학습자료 등록 (관리자)

### API 엔드포인트
```
POST /api/resources
```

### 인증
- JWT 토큰 필요
- ADMIN 권한 필요

### 요청 (multipart/form-data)
```
file: (이미지 파일)
category: "창업" | "드론" | "AI" | "환경"
title: "강좌 제목"
subtitle: "부제목" (선택)
description: "설명"
instructor: "강사명"
price: 0
duration: "2시간"
level: "초급" | "중급" | "고급"
```

### 주의사항
- category는 "전체", "창업", "드론", "AI", "환경" 중 하나여야 합니다
- "전체"는 필터링용이므로 실제 등록 시에는 사용하지 않습니다

## 프론트엔드 구현 가이드

### 1. 카테고리 목록 가져오기
```javascript
const response = await axios.get('/api/resources/categories');
const categories = response.data.data; // ["전체", "창업", "드론", "AI", "환경"]
```

### 2. 카테고리별 필터링
```javascript
const category = "드론";
const response = await axios.get(`/api/resources?category=${category}`);
const materials = response.data.data;
```

### 3. 관리자 - 강좌 추가
```javascript
const formData = new FormData();
formData.append('file', imageFile);
formData.append('category', '드론'); // "전체" 제외한 4개 중 선택
formData.append('title', '강좌 제목');
formData.append('description', '설명');
formData.append('instructor', '강사명');
formData.append('price', 0);
formData.append('duration', '2시간');
formData.append('level', '초급');

const response = await axios.post('/api/resources', formData, {
  headers: {
    'Content-Type': 'multipart/form-data',
    'Authorization': `Bearer ${token}`
  }
});
```

## 테스트

### 카테고리 목록 조회 테스트
```bash
curl https://api.nallijaku.com/api/resources/categories
```

### 예상 응답
```json
{"data":["전체","창업","드론","AI","환경"],"success":true,"count":5,"message":"카테고리 목록 조회 성공"}
```

## 문제 해결

### Q: 카테고리가 "전체", "DRONE"만 표시됩니다
**A**: 브라우저 캐시 문제입니다. 다음을 시도하세요:
1. 브라우저 캐시 지우기 (Ctrl+Shift+Delete)
2. 강력 새로고침 (Ctrl+Shift+R 또는 Ctrl+F5)
3. 시크릿 모드로 테스트
4. 개발자 도구(F12) → Network 탭에서 실제 API 응답 확인

### Q: API는 5개를 반환하는데 화면에는 2개만 표시됩니다
**A**: 프론트엔드 코드 문제입니다. 다음을 확인하세요:
1. API 응답을 제대로 파싱하고 있는지 확인
2. 카테고리를 하드코딩하고 있지 않은지 확인
3. 다른 API를 호출하고 있지 않은지 확인

## 백엔드 상태

✅ **정상 작동 중**
- `/api/resources/categories` API는 5개 카테고리를 정확히 반환합니다
- 카테고리별 필터링이 정상 작동합니다
- 학습자료 등록 시 카테고리 검증이 정상 작동합니다

**백엔드에서 수정할 사항 없음**
