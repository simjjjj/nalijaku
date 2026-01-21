# 데이터베이스 마이그레이션 가이드

## 📁 디렉토리 구조
```
db/migration/
├── V1__initial_schema.sql      # 초기 스키마 (모든 테이블)
├── V2__initial_data.sql         # 초기 데이터 (관리자, 카테고리, 강사)
└── README.md                    # 이 파일
```

## 🔄 마이그레이션 버전 관리

### 버전 명명 규칙
- `V{버전}__설명.sql` 형식 사용
- 버전은 숫자로 증가 (V1, V2, V3...)
- 설명은 snake_case 사용
- 예: `V3__add_user_profile_fields.sql`

### 현재 버전
- **V1**: 초기 스키마 (2026-01-15)
  - 모든 테이블 생성
  - FK 제약조건 설정
  - 인덱스 추가

- **V2**: 초기 데이터 (2026-01-15)
  - 관리자 계정
  - 카테고리 데이터
  - 강사 초기 데이터

## 🚀 적용 방법

### 방법 1: JPA Auto DDL (현재 사용 중)
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update  # 자동으로 스키마 업데이트
```

**장점:**
- 엔티티 변경 시 자동 반영
- 개발 속도 빠름

**단점:**
- 프로덕션에서 위험
- 마이그레이션 이력 추적 어려움

### 방법 2: Flyway (권장 - 프로덕션)
```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-mysql</artifactId>
</dependency>
```

```yaml
# application.yml
spring:
  jpa:
    hibernate:
      ddl-auto: validate  # 스키마 검증만
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true
```

**장점:**
- 버전 관리 명확
- 롤백 가능
- 프로덕션 안전

## 📊 현재 스키마 구조

### 테이블 목록
1. **users** - 사용자 (회원)
2. **categories** - 카테고리 (계층형)
3. **learning_materials** - 학습자료 (강의)
4. **lessons** - 차시
5. **instructors** - 강사
6. **instructor_courses** - 강사-강의 할당
7. **cart_items** - 장바구니
8. **education_inquiries** - 교육 문의
9. **partner_applications** - 파트너 신청

### 관계도
```
users (1) ─────< (N) cart_items (N) ─────> (1) learning_materials
                                                      │
categories (1) ─────< (N) learning_materials         │
    │                         │                       │
    └─ (self reference)       └─────< (N) lessons    │
                                                      │
instructors (1) ─────< (N) instructor_courses (N) ───┘
```

## 🔧 새 마이그레이션 추가 방법

### 1. 새 파일 생성
```bash
# 예: 사용자 프로필 필드 추가
touch V3__add_user_profile_fields.sql
```

### 2. SQL 작성
```sql
-- V3__add_user_profile_fields.sql
ALTER TABLE users 
ADD COLUMN profile_image VARCHAR(500),
ADD COLUMN bio TEXT;
```

### 3. 적용
- **JPA Auto DDL**: 서버 재시작 시 자동 적용
- **Flyway**: 서버 시작 시 자동 실행

## ⚠️ 주의사항

### 프로덕션 배포 전
1. 로컬에서 마이그레이션 테스트
2. 백업 생성
3. 롤백 계획 수립

### 데이터 손실 방지
- `DROP TABLE` 사용 금지
- `ALTER TABLE ... DROP COLUMN` 신중히 사용
- 데이터 마이그레이션 스크립트 작성

### 롤백 스크립트
각 마이그레이션에 대한 롤백 스크립트 준비:
```sql
-- V3__add_user_profile_fields.sql (UP)
ALTER TABLE users ADD COLUMN profile_image VARCHAR(500);

-- U3__rollback_user_profile_fields.sql (DOWN)
ALTER TABLE users DROP COLUMN profile_image;
```

## 📝 변경 이력

| 버전 | 날짜 | 설명 | 작성자 |
|------|------|------|--------|
| V1 | 2026-01-15 | 초기 스키마 생성 | 개발팀 |
| V2 | 2026-01-15 | 초기 데이터 삽입 | 개발팀 |

## 🔍 스키마 확인 명령어

```sql
-- 모든 테이블 목록
SHOW TABLES;

-- 특정 테이블 구조
DESCRIBE users;

-- 테이블 생성 DDL
SHOW CREATE TABLE users;

-- 인덱스 확인
SHOW INDEX FROM users;

-- FK 제약조건 확인
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'nallijaku_db'
AND REFERENCED_TABLE_NAME IS NOT NULL;
```
