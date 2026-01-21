# Course API 가이드

## 개요
여러 학습자료를 하나로 묶는 "코스(Course)" 개념이 추가되었습니다.

## 데이터 구조

### Course
```typescript
interface Course {
  id: number;
  title: string;              // 코스 제목
  description: string;        // 코스 설명
  category: string;           // 카테고리 (창업/드론/AI/환경)
  thumbnail: string;          // 썸네일 이미지 URL
  instructor: string;         // 강사명
  difficulty: string;         // 난이도 (초급/중급/고급)
  duration: string;           // 총 차시 (예: "8차시")
  displayOrder: number;       // 표시 순서
  learningMaterials: LearningMaterial[];  // 포함된 학습자료 목록
  createdAt: string;
  updatedAt: string;
}
```

### LearningMaterial (업데이트)
```typescript
interface LearningMaterial {
  id: number;
  category: string;           // 카테고리 이름만 (subCategory 제거됨)
  courseId?: number;          // 코스 ID (선택적)
  orderInCourse?: number;     // 코스 내 순서 (선택적)
  image: string;
  alt: string;
  instructor: string;
  title: string;
  subtitle: string;
  description: string;
  price: number;
  duration: string;
  level: string;
  lessons: Lesson[];
  createdAt: string;
  updatedAt: string;
}
```

## API 엔드포인트

### 1. 코스 목록 조회 (공개)
```
GET /api/courses
GET /api/courses?category=드론
```

**응답:**
```json
{
  "success": true,
  "message": "코스 목록을 조회했습니다",
  "data": {
    "courses": [
      {
        "id": 1,
        "title": "드론 기초 완성 과정",
        "description": "드론의 기초부터 실전까지",
        "category": "드론",
        "thumbnail": "/uploads/course-thumbnail.jpg",
        "instructor": "김드론",
        "difficulty": "초급",
        "duration": "8차시",
        "displayOrder": 0,
        "learningMaterials": [...],
        "createdAt": "2026-01-21T14:00:00",
        "updatedAt": "2026-01-21T14:00:00"
      }
    ]
  }
}
```

### 2. 코스 상세 조회 (공개)
```
GET /api/courses/{id}
```

**응답:**
```json
{
  "success": true,
  "message": "코스를 조회했습니다",
  "data": {
    "id": 1,
    "title": "드론 기초 완성 과정",
    "description": "드론의 기초부터 실전까지",
    "category": "드론",
    "thumbnail": "/uploads/course-thumbnail.jpg",
    "instructor": "김드론",
    "difficulty": "초급",
    "duration": "8차시",
    "displayOrder": 0,
    "learningMaterials": [
      {
        "id": 1,
        "title": "드론의 이해",
        "orderInCourse": 1,
        ...
      },
      {
        "id": 2,
        "title": "드론 조종 실습",
        "orderInCourse": 2,
        ...
      }
    ],
    "createdAt": "2026-01-21T14:00:00",
    "updatedAt": "2026-01-21T14:00:00"
  }
}
```

### 3. 코스 생성 (관리자)
```
POST /api/admin/courses
Authorization: Bearer {token}
```

**요청 본문:**
```json
{
  "title": "드론 기초 완성 과정",
  "description": "드론의 기초부터 실전까지",
  "category": "드론",
  "thumbnail": "/uploads/course-thumbnail.jpg",
  "instructor": "김드론",
  "difficulty": "초급",
  "duration": "8차시"
}
```

**응답:**
```json
{
  "success": true,
  "message": "코스가 생성되었습니다",
  "data": {
    "id": 1,
    "title": "드론 기초 완성 과정",
    ...
  }
}
```

### 4. 코스 수정 (관리자)
```
PUT /api/admin/courses/{id}
Authorization: Bearer {token}
```

**요청 본문:** (생성과 동일)

### 5. 코스 삭제 (관리자)
```
DELETE /api/admin/courses/{id}
Authorization: Bearer {token}
```

**응답:**
```json
{
  "success": true,
  "message": "코스가 삭제되었습니다",
  "data": null
}
```

## 변경 사항 요약

### 1. 서브카테고리 완전 제거
- `LearningMaterial`의 `subCategory` 필드 제거
- 카테고리는 단순 평면 구조 (전체, 창업, 드론, AI, 환경)

### 2. Course 개념 도입
- 여러 학습자료를 하나의 코스로 묶을 수 있음
- 학습자료는 코스에 속할 수도 있고, 독립적일 수도 있음 (선택적)
- 코스 내에서 학습자료의 순서 지정 가능 (`orderInCourse`)

### 3. 데이터 구조
```
카테고리 (창업, 드론, AI, 환경)
├─ 코스 (선택적)
│  └─ 학습자료 1
│  └─ 학습자료 2
│  └─ 학습자료 3
└─ 독립 학습자료
```

## 사용 예시

### 코스 목록 페이지
```typescript
// 드론 카테고리의 코스 목록 조회
const response = await fetch('/api/courses?category=드론');
const { data } = await response.json();
const courses = data.courses;

// 코스 카드 렌더링
courses.map(course => (
  <CourseCard
    title={course.title}
    description={course.description}
    thumbnail={course.thumbnail}
    instructor={course.instructor}
    difficulty={course.difficulty}
    duration={course.duration}
    materialCount={course.learningMaterials.length}
  />
));
```

### 코스 상세 페이지
```typescript
// 코스 상세 정보 및 포함된 학습자료 조회
const response = await fetch(`/api/courses/${courseId}`);
const { data: course } = await response.json();

// 코스 정보 표시
<CourseHeader
  title={course.title}
  description={course.description}
  instructor={course.instructor}
/>

// 포함된 학습자료 목록 (순서대로)
course.learningMaterials
  .sort((a, b) => a.orderInCourse - b.orderInCourse)
  .map(material => (
    <MaterialCard {...material} />
  ));
```

## 배포 정보
- 배포 일시: 2026-01-21 14:23 (KST)
- 서버: https://api.nallijaku.com
- 상태: ✅ 배포 완료

## 주의사항
1. 기존 학습자료는 코스에 속하지 않음 (`courseId: null`)
2. 코스는 선택적 기능이므로, 기존 학습자료 API는 그대로 사용 가능
3. 관리자 페이지에서 코스 생성 후, 학습자료를 코스에 할당하는 기능 필요
