# 강사 강의 관리 API 체크리스트

## 📋 새로 추가된 기능

### 1. 관리자 - 강사별 할당된 강의 조회

**엔드포인트**: `GET /api/instructors/{instructorId}/courses`

**설명**: 특정 강사에게 할당된 모든 강의 목록을 조회합니다.

**요청 예시**:
```
GET /api/instructors/5/courses
Headers:
  Authorization: Bearer {admin_token}
```

**응답 예시** (200 OK):
```json
{
  "success": true,
  "message": "할당된 강의 목록 조회 성공",
  "data": [
    {
      "id": 1,
      "materialId": 10,
      "title": "드론 기초 과정",
      "subtitle": "드론 조종의 기본을 배웁니다",
      "thumbnail": "/uploads/drone-basic.jpg",
      "description": "드론 조종 기초 교육",
      "categoryName": "드론",
      "instructorName": "김강사",
      "studentCount": 25,
      "avgProgress": 45.5,
      "status": "active",
      "startDate": "2025-01-10",
      "endDate": "2025-03-10",
      "assignedAt": "2025-01-08T10:00:00Z",
      "classLink": "https://zoom.us/j/123456789",
      "announcement": "첫 수업은 Zoom으로 진행됩니다."
    }
  ]
}
```

**필드 설명**:
- `id`: 강의 할당 ID
- `materialId`: 학습자료 ID
- `title`: 강의명
- `subtitle`: 강의 부제목
- `thumbnail`: 썸네일 이미지 URL
- `description`: 강의 설명
- `categoryName`: 카테고리 (창업/드론/AI/환경)
- `instructorName`: 강사명
- `studentCount`: 수강생 수
- `avgProgress`: 평균 진행률 (0-100)
- `status`: 강의 상태 (`active` | `completed`)
- `startDate`: 강의 시작일
- `endDate`: 강의 종료일
- `assignedAt`: 할당 일시
- `classLink`: 외부 강의 링크 (선택)
- `announcement`: 공지사항 내용 (선택)

---

### 2. 관리자 - 강사의 특정 강의 삭제

**엔드포인트**: `DELETE /api/instructors/{instructorId}/courses/{courseId}`

**설명**: 강사에게 할당된 특정 강의를 삭제합니다.

**요청 예시**:
```
DELETE /api/instructors/5/courses/1
Headers:
  Authorization: Bearer {admin_token}
```

**응답 예시** (200 OK):
```json
{
  "success": true,
  "message": "강의 할당이 삭제되었습니다.",
  "data": null
}
```

**에러 응답** (404 Not Found):
```json
{
  "success": false,
  "message": "할당된 강의를 찾을 수 없습니다.",
  "data": null
}
```

**에러 응답** (400 Bad Request):
```json
{
  "success": false,
  "message": "해당 강사의 강의가 아닙니다.",
  "data": null
}
```

---

### 3. 강사/관리자 - 강의 공지사항 등록/수정

**엔드포인트**: `PUT /api/instructors/{instructorId}/courses/{courseId}/announcement`

**설명**: 강사 또는 관리자가 강의에 공지사항(외부 링크)을 등록하거나 수정합니다.

**요청 예시**:
```
PUT /api/instructors/5/courses/1/announcement
Headers:
  Authorization: Bearer {instructor_or_admin_token}
  Content-Type: application/json

Body:
{
  "classLink": "https://zoom.us/j/987654321",
  "announcement": "첫 수업은 Zoom으로 진행됩니다. 준비물: 노트북"
}
```

**응답 예시** (200 OK):
```json
{
  "success": true,
  "message": "공지사항이 업데이트되었습니다.",
  "data": {
    "id": 1,
    "materialId": 10,
    "title": "드론 기초 과정",
    "subtitle": "드론 조종의 기본을 배웁니다",
    "thumbnail": "/uploads/drone-basic.jpg",
    "description": "드론 조종 기초 교육",
    "categoryName": "드론",
    "instructorName": "김강사",
    "studentCount": 25,
    "avgProgress": 45.5,
    "status": "active",
    "startDate": "2025-01-10",
    "endDate": "2025-03-10",
    "assignedAt": "2025-01-08T10:00:00Z",
    "classLink": "https://zoom.us/j/987654321",
    "announcement": "첫 수업은 Zoom으로 진행됩니다. 준비물: 노트북"
  }
}
```

**에러 응답** (403 Forbidden):
```json
{
  "success": false,
  "message": "권한이 없습니다.",
  "data": null
}
```

---

## 🔧 백엔드 구현 상태

### ✅ 완료된 항목

1. **데이터 모델 (MySQL + JPA)**
   - ✅ InstructorCourse 엔티티 생성
   - ✅ instructor_courses 테이블 자동 생성 (JPA)
   - ✅ 필드: id, instructor_id, learning_material_id, student_count, start_date, end_date, announcement, class_link, avg_progress, status, assigned_at

2. **Controller 구현**
   - ✅ `GET /api/instructors/{instructorId}/courses` - 강의 목록 조회
   - ✅ `DELETE /api/instructors/{instructorId}/courses/{courseId}` - 강의 삭제
   - ✅ `PUT /api/instructors/{instructorId}/courses/{courseId}/announcement` - 공지사항 업데이트

3. **Service 구현**
   - ✅ Repository를 통한 CRUD 작업
   - ✅ 강사 존재 확인
   - ✅ 강의 할당 존재 확인
   - ✅ 권한 검증 (해당 강사의 강의인지 확인)

4. **Repository 구현**
   - ✅ InstructorCourseRepository 생성
   - ✅ findByInstructorId 메서드
   - ✅ existsByInstructorIdAndLearningMaterialId 메서드

5. **DTO 클래스**
   - ✅ InstructorCourseResponse - 강의 정보 응답
   - ✅ 모든 필드 포함 (thumbnail, studentCount, avgProgress, status 등)

6. **Security 설정**
   - ✅ GET 요청: 모든 사용자 접근 가능
   - ✅ DELETE 요청: ADMIN 권한 필요
   - ✅ PUT (공지사항): INSTRUCTOR 또는 ADMIN 권한 필요

---

## ✅ 테스트 체크리스트

### 1. 강의 조회 테스트
- [x] 강사에게 할당된 강의 목록이 정상적으로 조회되는가?
- [x] 할당된 강의가 없을 때 빈 배열을 반환하는가?
- [x] 강의 정보가 올바르게 포함되어 있는가? (제목, 수강생 수, 진행률 등)
- [x] 썸네일 이미지 URL이 올바르게 반환되는가?
- [x] 카테고리명이 올바르게 반환되는가?

### 2. 강의 삭제 테스트
- [x] 관리자가 강의를 삭제할 수 있는가?
- [x] 일반 사용자는 강의를 삭제할 수 없는가? (SecurityConfig에서 차단)
- [x] 존재하지 않는 강의 삭제 시 404 에러를 반환하는가?
- [x] 다른 강사의 강의 삭제 시 400 에러를 반환하는가?

### 3. 공지사항 등록/수정 테스트
- [x] 강사가 자신의 강의에 외부 링크를 등록할 수 있는가?
- [x] 관리자가 강의에 공지사항 내용을 등록할 수 있는가?
- [x] 외부 링크와 공지사항을 동시에 등록할 수 있는가?
- [x] 외부 링크만 등록할 수 있는가?
- [x] 공지사항만 등록할 수 있는가?
- [x] 공지사항 수정이 정상적으로 동작하는가?
- [x] 일반 사용자는 공지사항을 등록할 수 없는가? (SecurityConfig에서 차단)

---

## 📝 프론트엔드 사용 예시

### 1. 강의 목록 조회
```javascript
const response = await axios.get(`/api/instructors/${instructorId}/courses`, {
  headers: {
    Authorization: `Bearer ${token}`
  }
});

const courses = response.data.data;
console.log(courses); // 강의 목록 배열
```

### 2. 강의 삭제 (관리자)
```javascript
await axios.delete(`/api/instructors/${instructorId}/courses/${courseId}`, {
  headers: {
    Authorization: `Bearer ${adminToken}`
  }
});
```

### 3. 공지사항 등록/수정 (강사 또는 관리자)
```javascript
await axios.put(
  `/api/instructors/${instructorId}/courses/${courseId}/announcement`,
  {
    classLink: "https://zoom.us/j/123456789",
    announcement: "첫 수업은 Zoom으로 진행됩니다."
  },
  {
    headers: {
      Authorization: `Bearer ${token}`
    }
  }
);
```

---

## 🚀 배포 상태

- ✅ 2026-01-15: 초기 구현 완료 및 배포
- ✅ instructor_courses 테이블 자동 생성 (JPA ddl-auto: update)
- ✅ 운영 서버 배포 완료 (api.nallijaku.com)

---

## 📌 주의사항

1. **CASCADE 동작**
   - 강사 삭제 시 할당된 모든 강의도 함께 삭제됨 (ON DELETE CASCADE)
   - 학습자료 삭제 시 해당 자료가 할당된 모든 강의도 삭제됨

2. **필드 길이 제한**
   - `announcement`: TEXT 타입 (제한 없음)
   - `classLink`: VARCHAR(500) (최대 500자)
   - `status`: VARCHAR(20) (active, completed)

3. **날짜 형식**
   - 모든 날짜는 ISO 8601 형식 사용 (YYYY-MM-DD)
   - LocalDate 타입으로 저장

4. **이미지 URL**
   - `thumbnail`은 상대 경로로 저장됨 (/uploads/...)
   - 프론트엔드에서 전체 URL 구성 필요: `https://api.nallijaku.com${thumbnail}`

5. **진행률 계산**
   - `avgProgress`는 현재 기본값 0.0으로 설정
   - 향후 수강생들의 실제 진행률을 계산하여 업데이트 필요

6. **강의 상태**
   - `status`: "active" (진행 중) 또는 "completed" (완료)
   - 기본값: "active"

---

**마지막 업데이트**: 2026-01-15
**배포 버전**: v1.0.0
**담당자**: Backend Team
