# 카테고리 구조 변경 및 Course 도입 완료

## 작업 일시
2026-01-21 14:23 (KST)

## 작업 내용

### 1단계: 서브카테고리 완전 제거 ✅

#### 백엔드 코드 변경
- ✅ `Category` 엔티티: parent, subCategories 필드 제거
- ✅ `CategoryResponse`: subCategory 관련 필드 제거
- ✅ `CategoryService`: 서브카테고리 메서드 제거
- ✅ `CategoryRepository`: 서브카테고리 쿼리 제거
- ✅ `LearningMaterialResponse`: subCategory 필드 제거
- ✅ `LearningMaterialUpdateRequest`: subCategory 필드 제거
- ✅ `LearningMaterialService`: 서브카테고리 처리 로직 단순화

#### 데이터베이스 변경
- ✅ categories 테이블에서 parent_id 컬럼 삭제 (이미 완료됨)
- ✅ 서브카테고리 데이터 정리 (이미 완료됨)

### 2단계: Course 개념 도입 ✅

#### 새로운 엔티티 및 테이블
- ✅ `Course` 엔티티 생성
- ✅ `courses` 테이블 생성
- ✅ `LearningMaterial` 엔티티에 course 관계 추가
  - `course_id` 컬럼 추가
  - `order_in_course` 컬럼 추가

#### 새로운 DTO
- ✅ `CourseCreateRequest`: 코스 생성/수정 요청
- ✅ `CourseResponse`: 코스 응답 (학습자료 목록 포함)

#### 새로운 Repository
- ✅ `CourseRepository`: 코스 조회 메서드

#### 새로운 Service
- ✅ `CourseService`: 코스 CRUD 로직

#### 새로운 Controller
- ✅ `CourseController`: 공개 코스 조회 API
- ✅ `AdminCourseController`: 관리자 코스 관리 API

### 3단계: 빌드 및 배포 ✅

#### 로컬 빌드
```bash
./mvnw.cmd clean package -DskipTests
```
결과: ✅ BUILD SUCCESS

#### 데이터베이스 마이그레이션
```sql
-- courses 테이블 생성
-- learning_materials에 course_id, order_in_course 컬럼 추가
```
결과: ✅ 성공

#### 백엔드 배포
- ✅ JAR 파일 업로드
- ✅ 서비스 재시작
- ✅ 서비스 정상 작동 확인

## 새로운 데이터 구조

```
카테고리 (창업, 드론, AI, 환경)
├─ 코스 (선택적)
│  └─ 학습자료 1 (orderInCourse: 1)
│  └─ 학습자료 2 (orderInCourse: 2)
│  └─ 학습자료 3 (orderInCourse: 3)
└─ 독립 학습자료 (courseId: null)
```

## API 엔드포인트

### 공개 API
- `GET /api/courses` - 코스 목록 조회
- `GET /api/courses?category=드론` - 카테고리별 코스 조회
- `GET /api/courses/{id}` - 코스 상세 조회 (학습자료 포함)

### 관리자 API
- `POST /api/admin/courses` - 코스 생성
- `PUT /api/admin/courses/{id}` - 코스 수정
- `DELETE /api/admin/courses/{id}` - 코스 삭제

## 프론트엔드 수정 필요 사항

### 1. 타입 정의 수정
```typescript
// LearningMaterial 타입에서 subCategory 제거
interface LearningMaterial {
  id: number;
  category: string;  // subCategory 제거됨
  courseId?: number;  // 추가
  orderInCourse?: number;  // 추가
  // ... 기타 필드
}

// Course 타입 추가
interface Course {
  id: number;
  title: string;
  description: string;
  category: string;
  thumbnail: string;
  instructor: string;
  difficulty: string;
  duration: string;
  displayOrder: number;
  learningMaterials: LearningMaterial[];
  createdAt: string;
  updatedAt: string;
}
```

### 2. 카테고리 선택 UI 단순화
- 서브카테고리 선택 UI 제거
- 단일 카테고리 선택만 지원

### 3. 코스 관련 페이지 추가 (선택적)
- 코스 목록 페이지
- 코스 상세 페이지
- 관리자: 코스 생성/수정 페이지

### 4. 기존 학습자료 페이지
- 기존 API는 그대로 사용 가능
- 코스에 속한 학습자료는 `courseId` 필드로 구분 가능

## 파일 목록

### 새로 생성된 파일
```
backend/src/main/java/com/nallijaku/backend/entity/Course.java
backend/src/main/java/com/nallijaku/backend/dto/CourseCreateRequest.java
backend/src/main/java/com/nallijaku/backend/dto/CourseResponse.java
backend/src/main/java/com/nallijaku/backend/repository/CourseRepository.java
backend/src/main/java/com/nallijaku/backend/service/CourseService.java
backend/src/main/java/com/nallijaku/backend/controller/CourseController.java
backend/src/main/java/com/nallijaku/backend/controller/AdminCourseController.java
backend/create-course-table-simple.sql
backend/docs/course-api-guide.md
```

### 수정된 파일
```
backend/src/main/java/com/nallijaku/backend/entity/LearningMaterial.java
backend/src/main/java/com/nallijaku/backend/dto/LearningMaterialResponse.java
backend/src/main/java/com/nallijaku/backend/dto/LearningMaterialUpdateRequest.java
backend/src/main/java/com/nallijaku/backend/service/LearningMaterialService.java
```

## 데이터베이스 스키마

### courses 테이블
```sql
CREATE TABLE courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(50) NOT NULL,
    thumbnail VARCHAR(255),
    instructor VARCHAR(50),
    difficulty VARCHAR(20),
    duration VARCHAR(20),
    display_order INT DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_instructor (instructor),
    INDEX idx_difficulty (difficulty),
    INDEX idx_display_order (display_order)
);
```

### learning_materials 테이블 (추가된 컬럼)
```sql
ALTER TABLE learning_materials 
ADD COLUMN course_id BIGINT,
ADD COLUMN order_in_course INT,
ADD INDEX idx_course_id (course_id),
ADD CONSTRAINT fk_learning_materials_course 
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE SET NULL;
```

## 배포 정보
- 서버: https://api.nallijaku.com
- 배포 시간: 2026-01-21 14:23 (KST)
- 상태: ✅ 정상 작동 중

## 다음 단계 (선택적)

### 관리자 기능 추가
1. 코스 생성/수정/삭제 UI
2. 학습자료를 코스에 할당하는 기능
3. 코스 내 학습자료 순서 변경 기능

### 사용자 기능 추가
1. 코스 목록 페이지
2. 코스 상세 페이지
3. 코스 진행률 추적 (향후)

## 참고 문서
- [Course API 가이드](./course-api-guide.md)
- [카테고리 API 가이드](./category-api-guide.md)
