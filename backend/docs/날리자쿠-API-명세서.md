# 날리자쿠 API 명세서

**Base URL**: `https://api.nallijaku.com`  
**최종 업데이트**: 2026-01-21

---

## 목차
1. [인증 API](#1-인증-api)
2. [사용자 관리 API](#2-사용자-관리-api)
3. [카테고리 API](#3-카테고리-api)
4. [코스 API](#4-코스-api)
5. [학습자료 API](#5-학습자료-api)
6. [강사 API](#6-강사-api)
7. [강의 API](#7-강의-api)
8. [교육 도입 신청 API](#8-교육-도입-신청-api)
9. [파트너 모집 신청 API](#9-파트너-모집-신청-api)
10. [장바구니 API](#10-장바구니-api)

---

## 1. 인증 API

### 1.1 회원가입
```
POST /api/auth/signup
```

**요청 본문**:
```json
{
  "username": "user123",
  "password": "password123!",
  "name": "홍길동",
  "email": "user@example.com",
  "phone": "010-1234-5678"
}
```

**응답**:
```json
{
  "success": true,
  "message": "회원가입이 완료되었습니다",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "user": {
      "id": 1,
      "username": "user123",
      "name": "홍길동",
      "email": "user@example.com",
      "phone": "010-1234-5678",
      "role": "USER",
      "status": "ACTIVE"
    }
  }
}
```

### 1.2 로그인
```
POST /api/auth/login
```

**요청 본문**:
```json
{
  "username": "user123",
  "password": "password123!"
}
```

**응답**: (회원가입과 동일)

### 1.3 아이디 중복 확인
```
GET /api/checkDuplicatedId/{username}
```

**응답**:
```json
{
  "success": true,
  "message": "사용 가능한 아이디입니다",
  "data": {
    "available": true
  }
}
```

---

## 2. 사용자 관리 API

### 2.1 사용자 수 조회 (공개)
```
GET /api/users/count
```

**응답**:
```json
{
  "success": true,
  "message": "사용자 수를 조회했습니다",
  "data": {
    "count": 1234
  }
}
```

### 2.2 사용자 프로필 조회 (인증 필요)
```
GET /api/users/{userId}
Authorization: Bearer {token}
```

**응답**:
```json
{
  "success": true,
  "message": "사용자 정보를 조회했습니다",
  "data": {
    "id": 1,
    "username": "user123",
    "name": "홍길동",
    "email": "user@example.com",
    "phone": "010-1234-5678",
    "role": "USER",
    "status": "ACTIVE",
    "createdAt": "2026-01-01T00:00:00"
  }
}
```

### 2.3 비밀번호 변경 (인증 필요)
```
PUT /api/users/{userId}/password
Authorization: Bearer {token}
```

**요청 본문**:
```json
{
  "c


---

## 11. 교육 도입 문의 API

### 11.1 문의 신청
```
POST /api/inquiries
```

**권한**: 인증 필요 (로그인한 사용자)

**요청 본문**:
```json
{
  "organizationName": "서울초등학교",
  "contactPerson": "홍길동",
  "phone": "010-1234-5678",
  "email": "contact@school.com",
  "studentCount": "30명",
  "preferredDate": "2026년 3월",
  "message": "드론 교육 도입을 희망합니다.",
  "courseIds": [1, 2, 3]
}
```

**필드 설명**:
- `organizationName` (필수): 기관명
- `contactPerson` (필수): 담당자명
- `phone` (필수): 연락처
- `email` (선택): 이메일
- `studentCount` (선택): 학생 수
- `preferredDate` (선택): 희망 일정
- `message` (선택): 문의 내용
- `courseIds` (필수): 문의할 코스 ID 목록 (최소 1개)

**응답**:
```json
{
  "success": true,
  "message": "문의가 접수되었습니다",
  "data": {
    "id": 1,
    "userId": 5,
    "username": "user123",
    "organizationName": "서울초등학교",
    "contactPerson": "홍길동",
    "phone": "010-1234-5678",
    "email": "contact@school.com",
    "studentCount": "30명",
    "preferredDate": "2026년 3월",
    "message": "드론 교육 도입을 희망합니다.",
    "status": "PENDING",
    "courses": [
      {
        "id": 1,
        "title": "드론 기초 완성 과정",
        "category": "드론"
      },
      {
        "id": 2,
        "title": "드론 조종 실전",
        "category": "드론"
      }
    ],
    "createdAt": "2026-01-26T15:00:00",
    "updatedAt": "2026-01-26T15:00:00"
  }
}
```

### 11.2 내 문의 목록 조회
```
GET /api/inquiries/my
```

**권한**: 인증 필요 (로그인한 사용자)

**응답**:
```json
{
  "success": true,
  "message": "문의 목록을 조회했습니다",
  "data": [
    {
      "id": 1,
      "userId": 5,
      "username": "user123",
      "organizationName": "서울초등학교",
      "contactPerson": "홍길동",
      "phone": "010-1234-5678",
      "email": "contact@school.com",
      "studentCount": "30명",
      "preferredDate": "2026년 3월",
      "message": "드론 교육 도입을 희망합니다.",
      "status": "PENDING",
      "courses": [
        {
          "id": 1,
          "title": "드론 기초 완성 과정",
          "category": "드론"
        }
      ],
      "createdAt": "2026-01-26T15:00:00",
      "updatedAt": "2026-01-26T15:00:00"
    }
  ]
}
```

### 11.3 모든 문의 목록 조회 (관리자)
```
GET /api/admin/inquiries
```

**권한**: ADMIN

**응답**: (내 문의 목록 조회와 동일, 모든 사용자의 문의 포함)

### 11.4 문의 상세 조회 (관리자)
```
GET /api/admin/inquiries/{id}
```

**권한**: ADMIN

**응답**:
```json
{
  "success": true,
  "message": "문의를 조회했습니다",
  "data": {
    "id": 1,
    "userId": 5,
    "username": "user123",
    "organizationName": "서울초등학교",
    "contactPerson": "홍길동",
    "phone": "010-1234-5678",
    "email": "contact@school.com",
    "studentCount": "30명",
    "preferredDate": "2026년 3월",
    "message": "드론 교육 도입을 희망합니다.",
    "status": "PENDING",
    "courses": [
      {
        "id": 1,
        "title": "드론 기초 완성 과정",
        "category": "드론"
      }
    ],
    "createdAt": "2026-01-26T15:00:00",
    "updatedAt": "2026-01-26T15:00:00"
  }
}
```

### 11.5 문의 상태 변경 (관리자)
```
PUT /api/admin/inquiries/{id}/status
```

**권한**: ADMIN

**요청 본문**:
```json
{
  "status": "REVIEWING"
}
```

**상태 값**:
- `PENDING`: 대기중
- `REVIEWING`: 검토중
- `COMPLETED`: 완료

**응답**:
```json
{
  "success": true,
  "message": "문의 상태가 변경되었습니다",
  "data": {
    "id": 1,
    "status": "REVIEWING",
    ...
  }
}
```

---

## 상태 코드

- `200 OK`: 성공
- `201 Created`: 생성 성공
- `400 Bad Request`: 잘못된 요청
- `401 Unauthorized`: 인증 필요
- `403 Forbidden`: 권한 없음
- `404 Not Found`: 리소스를 찾을 수 없음
- `500 Internal Server Error`: 서버 오류
