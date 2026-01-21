# 강사 강의 관리 API 명세

## 개요
강사에게 할당된 강의를 관리하는 API입니다. 강의 조회, 삭제, 공지사항 등록/수정 기능을 제공합니다.

## API 엔드포인트

### 1. 강사별 할당된 강의 조회
**GET** `/api/instructors/{instructorId}/courses`

강사에게 할당된 모든 강의 목록을 조회합니다.

#### 요청
- **Path Parameters**
  - `instructorId` (Long, required): 강사 ID

#### 응답
```json
{
  "success": true,
  "message": "할당된 강의 목록 조회 성공",
  "data": [
    {
      "id": 1,
      "materialId": 5,
      "title": "드론 기초 교육",
      "subtitle": "드론의 기본 원리",
      "thumbnail": "/uploads/drone-basic.jpg",
      "description": "드론의 기본 원리를 배웁니다",
      "categoryName": "드론 교육",
      "instructorName": "김강사",
      "studentCount": 30,
      "startDate": "2025-02-01",
      "endDate": "2025-03-31",
      "announcement": "첫 수업은 Zoom으로 진행됩니다.",
      "classLink": "https://zoom.us/j/123456789",
      "assignedAt": "2026-01-15T07:19:52"
    }
  ]
}
```

#### 응답 필드 설명
- `id`: 강의 할당 ID (InstructorCourse ID)
- `materialId`: 학습자료 ID
- `title`: 강의 제목
- `subtitle`: 강의 부제목
- `thumbnail`: 썸네일 이미지 URL
- `description`: 강의 설명
- `categoryName`: 카테고리명
- `instructorName`: 강사명
- `studentCount`: 수강 인원
- `startDate`: 강의 시작일
- `endDate`: 강의 종료일
- `announcement`: 공지사항 (nullable)
- `classLink`: 외부 강의 링크 (nullable)
- `assignedAt`: 할당 일시

---

### 2. 강의 할당 삭제
**DELETE** `/api/instructors/{instructorId}/courses/{courseId}`

강사에게 할당된 특정 강의를 삭제합니다.

#### 요청
- **Path Parameters**
  - `instructorId` (Long, required): 강사 ID
  - `courseId` (Long, required): 강의 할당 ID (InstructorCourse ID)

#### 응답
```json
{
  "success": true,
  "message": "강의 할당이 삭제되었습니다.",
  "data": null
}
```

#### 에러 응답
- **404 Not Found**: 강사 또는 강의를 찾을 수 없음
- **400 Bad Request**: 해당 강사의 강의가 아님
```json
{
  "success": false,
  "message": "해당 강사의 강의가 아닙니다.",
  "data": null
}
```

---

### 3. 공지사항 및 강의 링크 등록/수정
**PUT** `/api/instructors/{instructorId}/courses/{courseId}/announcement`

강의의 공지사항과 외부 강의 링크를 등록하거나 수정합니다.

#### 요청
- **Path Parameters**
  - `instructorId` (Long, required): 강사 ID
  - `courseId` (Long, required): 강의 할당 ID (InstructorCourse ID)

- **Request Body**
```json
{
  "announcement": "첫 수업은 Zoom으로 진행됩니다. 준비물: 노트북",
  "classLink": "https://zoom.us/j/123456789"
}
```

#### 요청 필드 설명
- `announcement` (String, optional): 공지사항 내용 (TEXT 타입)
- `classLink` (String, optional): 외부 강의 링크 (최대 500자)
  - Zoom, Google Meet, YouTube 등의 링크

#### 응답
```json
{
  "success": true,
  "message": "공지사항이 업데이트되었습니다.",
  "data": {
    "id": 1,
    "materialId": 5,
    "title": "드론 기초 교육",
    "subtitle": "드론의 기본 원리",
    "thumbnail": "/uploads/drone-basic.jpg",
    "description": "드론의 기본 원리를 배웁니다",
    "categoryName": "드론 교육",
    "instructorName": "김강사",
    "studentCount": 30,
    "startDate": "2025-02-01",
    "endDate": "2025-03-31",
    "announcement": "첫 수업은 Zoom으로 진행됩니다. 준비물: 노트북",
    "classLink": "https://zoom.us/j/123456789",
    "assignedAt": "2026-01-15T07:19:52"
  }
}
```

#### 에러 응답
- **404 Not Found**: 강사 또는 강의를 찾을 수 없음
- **400 Bad Request**: 해당 강사의 강의가 아님

---

## 데이터베이스 스키마

### instructor_courses 테이블
```sql
CREATE TABLE instructor_courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    instructor_id BIGINT NOT NULL,
    learning_material_id BIGINT NOT NULL,
    student_count INT,
    start_date DATE,
    end_date DATE,
    announcement TEXT,
    class_link VARCHAR(500),
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (instructor_id) REFERENCES instructors(id) ON DELETE CASCADE,
    FOREIGN KEY (learning_material_id) REFERENCES learning_materials(id) ON DELETE CASCADE
);
```

---

## 사용 예시

### 1. 관리자 페이지 - 강사 관리
```javascript
// 강의 목록 조회
const response = await axios.get(`/api/instructors/${instructorId}/courses`);
const courses = response.data.data;

// 강의 삭제
await axios.delete(`/api/instructors/${instructorId}/courses/${courseId}`);
```

### 2. 강사 마이페이지 - 공지사항 등록
```javascript
// 공지사항 및 링크 업데이트
await axios.put(
  `/api/instructors/${instructorId}/courses/${courseId}/announcement`,
  {
    announcement: "첫 수업은 Zoom으로 진행됩니다.",
    classLink: "https://zoom.us/j/123456789"
  }
);
```

---

## 권한 관리

### SecurityConfig 설정 필요
```java
.requestMatchers(HttpMethod.GET, "/api/instructors/*/courses").permitAll()
.requestMatchers(HttpMethod.DELETE, "/api/instructors/*/courses/*").hasRole("ADMIN")
.requestMatchers(HttpMethod.PUT, "/api/instructors/*/courses/*/announcement").hasAnyRole("INSTRUCTOR", "ADMIN")
```

- **GET**: 모든 사용자 접근 가능
- **DELETE**: 관리자만 가능
- **PUT (공지사항)**: 강사 및 관리자만 가능

---

## 주의사항

1. **강의 삭제 시 CASCADE 동작**
   - 강사 삭제 시 할당된 모든 강의도 함께 삭제됨
   - 학습자료 삭제 시 해당 자료가 할당된 모든 강의도 삭제됨

2. **공지사항 길이 제한**
   - `announcement`: TEXT 타입 (제한 없음)
   - `classLink`: VARCHAR(500) (최대 500자)

3. **날짜 형식**
   - 모든 날짜는 ISO 8601 형식 사용 (YYYY-MM-DD)

4. **이미지 URL**
   - `thumbnail`은 상대 경로로 저장됨
   - 프론트엔드에서 전체 URL 구성 필요: `https://api.nallijaku.com${thumbnail}`
