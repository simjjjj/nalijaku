# Flyway 데이터베이스 마이그레이션 가이드

## 목차
1. [Flyway란?](#flyway란)
2. [현재 프로젝트 설정](#현재-프로젝트-설정)
3. [마이그레이션 파일 작성 규칙](#마이그레이션-파일-작성-규칙)
4. [로컬 개발 환경에서 사용하기](#로컬-개발-환경에서-사용하기)
5. [운영 환경 배포 가이드](#운영-환경-배포-가이드)
6. [문제 해결](#문제-해결)

---

## Flyway란?

Flyway는 데이터베이스 스키마 버전 관리 도구입니다. Git이 코드를 관리하듯이, Flyway는 데이터베이스 스키마 변경 이력을 관리합니다.

### 주요 장점
- ✅ 데이터베이스 변경 이력 추적
- ✅ 팀원 간 스키마 동기화
- ✅ 운영 환경 배포 자동화
- ✅ 롤백 및 버전 관리

---

## 현재 프로젝트 설정

### 1. 의존성 (pom.xml)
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

### 2. 설정 파일

#### application-local.yml (로컬 개발)
```yaml
spring:
  flyway:
    enabled: true  # Flyway 활성화
    baseline-on-migrate: true
    baseline-version: 0
    locations: classpath:db/migration
```

#### application-prod.yml (운영 환경)
```yaml
spring:
  flyway:
    enabled: false  # 현재는 수동 마이그레이션 사용
    baseline-on-migrate: true
    baseline-version: 0
    locations: classpath:db/migration
    clean-disabled: true  # 운영 환경 안전장치
```

### 3. 마이그레이션 파일 위치
```
backend/src/main/resources/db/migration/
├── V1__initial_schema.sql
├── V2__initial_data.sql
├── V3__add_display_order_to_learning_materials.sql
├── V4__add_courses_table.sql
├── V5__remove_category_hierarchy.sql
└── V6__add_inquiries_tables.sql
```

---

## 마이그레이션 파일 작성 규칙

### 1. 파일명 규칙
```
V{버전}__{설명}.sql
```

**예시**:
- `V1__initial_schema.sql` ✅
- `V2__add_user_table.sql` ✅
- `V10__update_course_fields.sql` ✅
- `v1__test.sql` ❌ (소문자 v)
- `V1_test.sql` ❌ (언더스코어 1개)
- `V1.1__test.sql` ❌ (소수점 사용 불가)

### 2. 버전 번호 규칙
- 정수만 사용 (1, 2, 3, ...)
- 순차적으로 증가
- 건너뛰기 가능 (V1, V5, V10 가능)
- 같은 버전 번호 중복 불가

### 3. SQL 작성 규칙

#### ✅ 좋은 예시
```sql
-- V7__add_user_profile_table.sql

-- 사용자 프로필 테이블 생성
CREATE TABLE IF NOT EXISTS user_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    bio TEXT,
    avatar_url VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 기존 테이블에 컬럼 추가
ALTER TABLE users 
ADD COLUMN last_login_at TIMESTAMP NULL COMMENT '마지막 로그인 시간';
```

#### ❌ 피해야 할 패턴
```sql
-- DROP TABLE 사용 (데이터 손실 위험)
DROP TABLE users;

-- IF NOT EXISTS 없이 CREATE (이미 존재하면 에러)
CREATE TABLE users (...);

-- 트랜잭션 명시 (Flyway가 자동 처리)
START TRANSACTION;
...
COMMIT;
```

### 4. 안전한 마이그레이션 작성 팁

```sql
-- 1. 테이블 생성 시 항상 IF NOT EXISTS 사용
CREATE TABLE IF NOT EXISTS new_table (...);

-- 2. 컬럼 추가 전 존재 여부 확인 (MySQL 동적 SQL)
SET @col_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 'users' 
    AND COLUMN_NAME = 'new_column'
);

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE users ADD COLUMN new_column VARCHAR(100)',
    'SELECT "Column already exists" AS message'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 인덱스 추가 전 존재 여부 확인
SET @idx_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 'users' 
    AND INDEX_NAME = 'idx_email'
);

SET @sql = IF(@idx_exists = 0,
    'CREATE INDEX idx_email ON users(email)',
    'SELECT "Index already exists" AS message'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
```

---

## 로컬 개발 환경에서 사용하기

### 1. Flyway 활성화

**application-local.yml**:
```yaml
spring:
  flyway:
    enabled: true
```

### 2. 새 마이그레이션 파일 생성

```bash
# 1. 파일 생성
cd backend/src/main/resources/db/migration
touch V7__add_new_feature.sql

# 2. SQL 작성
# V7__add_new_feature.sql
CREATE TABLE IF NOT EXISTS new_feature (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);
```

### 3. 애플리케이션 실행

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Flyway가 자동으로:
1. `flyway_schema_history` 테이블 확인
2. 실행되지 않은 마이그레이션 파일 탐색
3. 순차적으로 실행
4. 실행 이력 기록

### 4. 마이그레이션 이력 확인

```sql
-- MySQL 접속
mysql -u root -p nallijaku_local_db

-- 마이그레이션 이력 조회
SELECT * FROM flyway_schema_history ORDER BY installed_rank;
```

**결과 예시**:
```
+----------------+---------+---------------------+------+------------------+-------------+
| installed_rank | version | description         | type | script           | success     |
+----------------+---------+---------------------+------+------------------+-------------+
|              1 | 1       | initial schema      | SQL  | V1__initial...   | 1           |
|              2 | 2       | initial data        | SQL  | V2__initial...   | 1           |
|              3 | 7       | add new feature     | SQL  | V7__add_new...   | 1           |
+----------------+---------+---------------------+------+------------------+-------------+
```

---

## 운영 환경 배포 가이드

### 현재 상황
- 운영 환경에서는 Flyway가 **비활성화** 상태
- 이유: 기존 DB에 테이블이 존재하지만 `flyway_schema_history`가 없어서 충돌 발생
- 해결: 수동 마이그레이션 스크립트 사용

### 방법 1: 수동 마이그레이션 (현재 방식)

#### 1단계: 마이그레이션 파일 작성
```bash
# backend/deploy/manual-migration.sql 수정
```

#### 2단계: 배포 스크립트 실행
```bash
cd backend/deploy
./apply-migration.cmd
```

스크립트가 자동으로:
1. DB 백업
2. 마이그레이션 파일 업로드
3. SQL 실행
4. 결과 확인

### 방법 2: Flyway 활성화 (권장 - 향후)

#### 1단계: Baseline 설정

운영 DB에 현재 상태를 Flyway baseline으로 설정:

```bash
# SSH 접속
ssh -i ~/.ssh/nallijaku-key.pem ubuntu@13.209.55.84

# MySQL 접속
mysql -u nallijaku_prod_user -p nallijaku_prod_db

# Flyway 히스토리 테이블 수동 생성
CREATE TABLE IF NOT EXISTS flyway_schema_history (
    installed_rank INT NOT NULL,
    version VARCHAR(50),
    description VARCHAR(200) NOT NULL,
    type VARCHAR(20) NOT NULL,
    script VARCHAR(1000) NOT NULL,
    checksum INT,
    installed_by VARCHAR(100) NOT NULL,
    installed_on TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    execution_time INT NOT NULL,
    success BOOLEAN NOT NULL,
    PRIMARY KEY (installed_rank)
);

-- 현재까지의 마이그레이션을 이미 실행된 것으로 표시
INSERT INTO flyway_schema_history 
(installed_rank, version, description, type, script, checksum, installed_by, execution_time, success)
VALUES
(1, '1', 'initial schema', 'SQL', 'V1__initial_schema.sql', NULL, 'manual', 0, 1),
(2, '2', 'initial data', 'SQL', 'V2__initial_data.sql', NULL, 'manual', 0, 1),
(3, '3', 'add display order', 'SQL', 'V3__add_display_order_to_learning_materials.sql', NULL, 'manual', 0, 1),
(4, '4', 'add courses table', 'SQL', 'V4__add_courses_table.sql', NULL, 'manual', 0, 1),
(5, '5', 'remove category hierarchy', 'SQL', 'V5__remove_category_hierarchy.sql', NULL, 'manual', 0, 1),
(6, '6', 'add inquiries tables', 'SQL', 'V6__add_inquiries_tables.sql', NULL, 'manual', 0, 1);
```

#### 2단계: Flyway 활성화

**application-prod.yml** 수정:
```yaml
spring:
  flyway:
    enabled: true  # false → true로 변경
    baseline-on-migrate: true
    baseline-version: 0
```

#### 3단계: 재배포

```bash
cd backend/deploy
./deploy.cmd
```

이제부터 새로운 마이그레이션 파일(V7, V8, ...)은 자동으로 실행됩니다!

---

## 문제 해결

### 문제 1: "Flyway failed to initialize"

**원인**: 기존 DB에 테이블이 있지만 `flyway_schema_history`가 없음

**해결**:
```yaml
# application.yml
spring:
  flyway:
    baseline-on-migrate: true
    baseline-version: 0
```

### 문제 2: "Checksum mismatch"

**원인**: 이미 실행된 마이그레이션 파일을 수정함

**해결**:
```bash
# 방법 1: 체크섬 무시 (권장하지 않음)
spring.flyway.validate-on-migrate=false

# 방법 2: 히스토리 테이블에서 해당 버전 삭제 후 재실행
DELETE FROM flyway_schema_history WHERE version = '7';

# 방법 3: 새 버전으로 수정 파일 생성 (권장)
# V7 수정 대신 V8로 새 파일 생성
```

### 문제 3: "Migration failed"

**원인**: SQL 문법 오류 또는 제약조건 위반

**해결**:
```bash
# 1. 로그 확인
sudo journalctl -u nallijaku -n 100

# 2. 실패한 마이그레이션 이력 확인
SELECT * FROM flyway_schema_history WHERE success = 0;

# 3. 실패한 마이그레이션 삭제
DELETE FROM flyway_schema_history WHERE version = '7' AND success = 0;

# 4. SQL 수정 후 재실행
```

### 문제 4: "Out of order migration"

**원인**: 이미 V10이 실행된 상태에서 V8을 추가함

**해결**:
```yaml
# application.yml
spring:
  flyway:
    out-of-order: true  # 순서 무시하고 실행
```

---

## 베스트 프랙티스

### 1. 마이그레이션 파일은 절대 수정하지 않기
```bash
# ❌ 나쁜 예
V7__add_table.sql 수정

# ✅ 좋은 예
V8__fix_table.sql 새로 생성
```

### 2. 롤백 계획 준비
```sql
-- V7__add_user_status.sql
ALTER TABLE users ADD COLUMN status VARCHAR(20) DEFAULT 'ACTIVE';

-- 롤백이 필요하면 V8로 생성
-- V8__rollback_user_status.sql
ALTER TABLE users DROP COLUMN status;
```

### 3. 대용량 데이터 마이그레이션은 배치로
```sql
-- ❌ 나쁜 예: 한 번에 100만 건 업데이트
UPDATE users SET status = 'ACTIVE';

-- ✅ 좋은 예: 배치 처리
UPDATE users SET status = 'ACTIVE' WHERE id BETWEEN 1 AND 10000;
UPDATE users SET status = 'ACTIVE' WHERE id BETWEEN 10001 AND 20000;
-- ...
```

### 4. 운영 배포 전 로컬에서 테스트
```bash
# 1. 로컬 DB 백업
mysqldump -u root -p nallijaku_local_db > backup.sql

# 2. 마이그레이션 테스트
./mvnw spring-boot:run -Dspring-boot.run.profiles=local

# 3. 문제 없으면 운영 배포
```

### 5. 주석 작성
```sql
-- V7__add_user_verification.sql
-- 작성자: 홍길동
-- 작성일: 2026-01-26
-- 목적: 사용자 이메일 인증 기능 추가
-- 관련 이슈: #123

-- 이메일 인증 테이블 생성
CREATE TABLE IF NOT EXISTS email_verifications (
    ...
);
```

---

## 참고 자료

- [Flyway 공식 문서](https://flywaydb.org/documentation/)
- [Spring Boot Flyway 통합](https://docs.spring.io/spring-boot/docs/current/reference/html/howto.html#howto.data-initialization.migration-tool.flyway)
- 프로젝트 내 예시: `backend/src/main/resources/db/migration/`
