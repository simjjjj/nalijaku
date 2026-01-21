# Flyway 마이그레이션 가이드

## 개요
Flyway는 데이터베이스 스키마 버전 관리 도구입니다. SQL 파일을 통해 데이터베이스 변경사항을 추적하고 자동으로 적용합니다.

## 설정 완료 사항

### 1. 의존성 추가 (pom.xml)
```xml
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-mysql</artifactId>
</dependency>
```

### 2. 설정 파일 (application-dev.yml, application-prod.yml)
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate  # Flyway 사용으로 validate로 변경
  
  flyway:
    enabled: true
    baseline-on-migrate: true  # 기존 DB에 Flyway 적용
    baseline-version: 0
    locations: classpath:db/migration
    validate-on-migrate: true
    out-of-order: false
    clean-disabled: true  # 프로덕션에서는 clean 비활성화
```

## 마이그레이션 파일 구조

```
backend/src/main/resources/db/migration/
├── V1__initial_schema.sql              # 초기 스키마
├── V2__initial_data.sql                # 초기 데이터
├── V3__add_display_order_to_learning_materials.sql
├── V4__add_courses_table.sql           # 코스 테이블 추가
└── V5__remove_category_hierarchy.sql   # 카테고리 계층 제거
```

## 파일 명명 규칙

### 버전 마이그레이션
- 형식: `V{버전}__{설명}.sql`
- 예시: `V1__initial_schema.sql`
- 규칙:
  - `V` (대문자) + 버전 번호 + `__` (언더스코어 2개) + 설명
  - 버전은 숫자로 시작 (1, 2, 3... 또는 1.0, 1.1, 2.0...)
  - 설명은 영문 소문자, 언더스코어로 단어 구분
  - 한 번 실행된 파일은 절대 수정 금지!

### 반복 마이그레이션 (선택적)
- 형식: `R__{설명}.sql`
- 예시: `R__update_views.sql`
- 파일이 변경될 때마다 실행됨

## 현재 마이그레이션 상태

### V1: 초기 스키마
- users, categories, learning_materials, lessons
- instructors, instructor_courses
- cart_items, education_inquiries, partner_applications

### V2: 초기 데이터
- 관리자 계정 (admin/admin123)
- 기본 카테고리 (전체, 창업, 드론, AI, 환경)
- 서브카테고리 (배송, 물류, 기초, 조종 등)
- 강사 초기 데이터

### V3: display_order 추가
- learning_materials 테이블에 display_order 컬럼 추가
- 드래그 앤 드롭 순서 변경 기능 지원

### V4: courses 테이블 추가 (신규)
- courses 테이블 생성
- learning_materials에 course_id, order_in_course 추가
- 여러 학습자료를 하나의 코스로 묶는 기능

### V5: 카테고리 계층 제거 (신규)
- categories 테이블에서 parent_id 제거
- 서브카테고리 삭제
- 평면 구조로 변경

## 사용 방법

### 1. 새로운 마이그레이션 추가
```bash
# 1. 파일 생성
backend/src/main/resources/db/migration/V6__add_new_feature.sql

# 2. SQL 작성
CREATE TABLE new_table (...);

# 3. 애플리케이션 재시작 시 자동 실행
```

### 2. 마이그레이션 상태 확인
Flyway는 `flyway_schema_history` 테이블에 실행 이력을 저장합니다.

```sql
SELECT * FROM flyway_schema_history ORDER BY installed_rank;
```

### 3. 로컬 개발 환경 초기화
```bash
# 1. 데이터베이스 삭제 후 재생성
DROP DATABASE nallijaku_dev_db;
CREATE DATABASE nallijaku_dev_db;

# 2. 애플리케이션 재시작
# Flyway가 자동으로 모든 마이그레이션 실행
```

### 4. 운영 서버 배포
```bash
# 1. 새로운 마이그레이션 파일 추가
# 2. 애플리케이션 배포
# 3. 시작 시 Flyway가 자동으로 새 마이그레이션 실행
```

## 주의사항

### ⚠️ 절대 금지
1. **실행된 마이그레이션 파일 수정 금지**
   - 체크섬 불일치로 실행 실패
   - 새로운 버전으로 추가해야 함

2. **버전 번호 중복 금지**
   - V1, V2, V3... 순차적으로 증가

3. **프로덕션에서 clean 사용 금지**
   - 모든 데이터 삭제됨
   - clean-disabled: true 설정됨

### ✅ 권장사항
1. **마이그레이션 파일은 작게 유지**
   - 하나의 파일에 하나의 변경사항
   - 롤백이 쉬워짐

2. **테스트 환경에서 먼저 실행**
   - 로컬 → 개발 → 운영 순서

3. **롤백 스크립트 준비**
   - 문제 발생 시 수동 롤백 가능하도록

4. **주석 작성**
   - 각 마이그레이션의 목적과 영향 명시

## 문제 해결

### 체크섬 불일치 에러
```
Validate failed: Migration checksum mismatch
```

**해결방법:**
```sql
-- 1. 문제가 되는 마이그레이션 확인
SELECT * FROM flyway_schema_history WHERE success = 0;

-- 2. 해당 레코드 삭제 (주의!)
DELETE FROM flyway_schema_history WHERE version = '1';

-- 3. 애플리케이션 재시작
```

### 기존 DB에 Flyway 적용
```yaml
# baseline-on-migrate: true 설정으로 해결
# 기존 스키마를 V0으로 간주하고 이후 마이그레이션만 실행
```

### 마이그레이션 실패 시
```sql
-- 1. 실패한 마이그레이션 확인
SELECT * FROM flyway_schema_history WHERE success = 0;

-- 2. 수동으로 문제 해결 후 레코드 삭제
DELETE FROM flyway_schema_history WHERE version = 'X' AND success = 0;

-- 3. 애플리케이션 재시작
```

## 배포 체크리스트

### 로컬 개발
- [ ] 새 마이그레이션 파일 작성
- [ ] 로컬 DB에서 테스트
- [ ] Git 커밋

### 개발 서버
- [ ] 코드 배포
- [ ] 애플리케이션 재시작
- [ ] 마이그레이션 성공 확인
- [ ] 기능 테스트

### 운영 서버
- [ ] DB 백업
- [ ] 코드 배포
- [ ] 애플리케이션 재시작
- [ ] 마이그레이션 성공 확인
- [ ] 서비스 정상 동작 확인

## 참고 자료
- [Flyway 공식 문서](https://flywaydb.org/documentation/)
- [Spring Boot Flyway 통합](https://docs.spring.io/spring-boot/docs/current/reference/html/howto.html#howto.data-initialization.migration-tool.flyway)
