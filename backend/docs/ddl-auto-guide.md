# JPA ddl-auto 설정 가이드

## 📚 ddl-auto 옵션 설명

### 1. create
```yaml
ddl-auto: create
```
- **동작**: 애플리케이션 시작 시 기존 테이블 삭제 후 새로 생성
- **사용 시기**: 절대 사용 금지 (데이터 전부 삭제됨)
- **위험도**: ⚠️⚠️⚠️⚠️⚠️

### 2. create-drop
```yaml
ddl-auto: create-drop
```
- **동작**: 시작 시 테이블 생성, 종료 시 테이블 삭제
- **사용 시기**: 테스트 환경에서만
- **위험도**: ⚠️⚠️⚠️⚠️⚠️

### 3. update
```yaml
ddl-auto: update
```
- **동작**: 엔티티 변경사항을 자동으로 ALTER TABLE 실행
- **사용 시기**: 로컬 개발 환경에서만
- **위험도**: ⚠️⚠️⚠️ (운영 환경 절대 금지)ㅎ

**문제점**:
- NOT NULL 컬럼 추가 시 기존 데이터 때문에 실패
- 컬럼 이름 변경 시 새 컬럼 생성 (기존 데이터 유실)
- 데이터 타입 변경 시 예상치 못한 변환
- 롤백 불가능

### 4. validate
```yaml
ddl-auto: validate
```
- **동작**: 엔티티와 테이블 구조가 일치하는지만 검증
- **사용 시기**: 운영 환경 (권장)
- **위험도**: ✅ 안전

**장점**:
- 스키마 변경 없음
- 불일치 시 애플리케이션 시작 실패 (안전장치)
- 수동 마이그레이션 강제

### 5. none
```yaml
ddl-auto: none
```
- **동작**: 아무것도 하지 않음
- **사용 시기**: 운영 환경 (validate와 함께 권장)
- **위험도**: ✅ 안전

---

## 🔥 update의 실제 문제 사례

### 사례 1: NOT NULL 컬럼 추가

**상황**:
```java
// 기존 엔티티
@Entity
public class Lesson {
    private Long id;
    private String materials;
    private String description;
}

// 변경된 엔티티
@Entity
public class Lesson {
    private Long id;
    private String materials;
    private String description;
    
    @Column(nullable = false)  // ⚠️ NOT NULL 추가
    private String type;  // 새 필드
}
```

**기존 DB 상태**:
```sql
-- lessons 테이블에 이미 데이터 존재
id | materials | description
1  | 드론      | 기초 이론
2  | 배터리    | 중급 실습
```

**ddl-auto: update 실행 시**:
```sql
-- Hibernate가 자동 실행 시도
ALTER TABLE lessons ADD COLUMN type VARCHAR(20) NOT NULL;

-- ❌ 에러 발생!
-- ERROR: Cannot add NOT NULL column because existing rows have NULL values
```

**결과**: 
- 애플리케이션 시작 실패
- 또는 데이터 손실

**올바른 방법**:
```sql
-- 1. 먼저 NULL 허용으로 컬럼 추가
ALTER TABLE lessons ADD COLUMN type VARCHAR(20);

-- 2. 기존 데이터에 기본값 설정
UPDATE lessons SET type = '이론' WHERE type IS NULL;

-- 3. 이제 NOT NULL 제약조건 추가
ALTER TABLE lessons MODIFY COLUMN type VARCHAR(20) NOT NULL;
```

### 사례 2: 컬럼 이름 변경

**상황**:
```java
// 기존
private String userName;  // DB: user_name

// 변경
private String username;  // DB: username
```

**ddl-auto: update 실행 시**:
```sql
-- Hibernate는 이름 변경을 인식하지 못함
-- 새 컬럼 추가로 인식!
ALTER TABLE users ADD COLUMN username VARCHAR(255);

-- 결과:
-- user_name 컬럼: 기존 데이터 유지 (접근 불가)
-- username 컬럼: 새로 생성 (NULL 값)
```

**올바른 방법**:
```sql
-- 컬럼 이름 변경
ALTER TABLE users RENAME COLUMN user_name TO username;
```

### 사례 3: 데이터 타입 변경

**상황**:
```java
// 기존
private Integer price;  // DB: INT

// 변경
private String price;  // DB: VARCHAR
```

**ddl-auto: update 실행 시**:
```sql
-- Hibernate가 자동 변환 시도
ALTER TABLE products MODIFY COLUMN price VARCHAR(255);

-- 기존 데이터: 10000 (숫자)
-- 변환 후: "10000" (문자열)
-- 문제: 숫자 연산 불가, 정렬 오류
```

---

## ✅ 권장 설정

### 로컬 개발 환경
```yaml
# application-local.yml
spring:
  jpa:
    hibernate:
      ddl-auto: update  # 로컬에서만 허용
    show-sql: true
```

**이유**: 
- 빠른 개발을 위해 자동 스키마 변경 허용
- 데이터 손실 위험 낮음 (테스트 데이터)

### 개발 서버
```yaml
# application-dev.yml
spring:
  jpa:
    hibernate:
      ddl-auto: validate  # 검증만
    show-sql: true
```

**이유**:
- 팀원들과 공유하는 DB
- 스키마 변경은 협의 후 수동 실행

### 운영 서버
```yaml
# application-prod.yml
spring:
  jpa:
    hibernate:
      ddl-auto: validate  # 검증만 (필수!)
    show-sql: false
```

**이유**:
- 실제 사용자 데이터 보호
- 예상치 못한 스키마 변경 방지
- 마이그레이션 이력 관리

---

## 🛠️ 올바른 스키마 변경 프로세스

### Step 1: 마이그레이션 SQL 작성
```sql
-- migrations/V1_add_type_to_lessons.sql
-- 1. 컬럼 추가 (NULL 허용)
ALTER TABLE lessons 
ADD COLUMN type VARCHAR(20);

-- 2. 기존 데이터 업데이트
UPDATE lessons 
SET type = '이론' 
WHERE type IS NULL;

-- 3. NOT NULL 제약조건 추가
ALTER TABLE lessons 
MODIFY COLUMN type VARCHAR(20) NOT NULL;

-- 4. 인덱스 추가 (필요시)
CREATE INDEX idx_lessons_type ON lessons(type);
```

### Step 2: 엔티티 수정
```java
@Entity
public class Lesson {
    // ... 기존 필드
    
    @Column(nullable = false)
    private String type = "이론";  // 기본값 설정
}
```

### Step 3: 배포 순서
```bash
# 1. DB 마이그레이션 먼저 실행
mysql -u user -p database < migrations/V1_add_type_to_lessons.sql

# 2. 애플리케이션 배포
sudo systemctl restart nallijaku

# 3. 검증
curl https://api.nallijaku.com/api/resources/1/lessons
```

---

## 🔍 현재 프로젝트 상태

### ⚠️ 문제점
```yaml
# nallijaku.service
ExecStart=/usr/bin/java -jar -Dspring.profiles.active=local ...
```

**현재**: `local` 프로필 사용 중
- ddl-auto: update
- show-sql: true
- 로그 레벨: DEBUG

**위험**:
- 엔티티 변경 시 자동으로 ALTER TABLE 실행
- 데이터 손실 가능성
- 성능 저하 (SQL 로그)

### ✅ 개선 방안

**1. 프로필 변경**
```bash
# /etc/systemd/system/nallijaku.service
ExecStart=/usr/bin/java -jar -Dspring.profiles.active=prod ...
```

**2. application-prod.yml 확인**
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate  # ✅ 이미 설정됨
    show-sql: false
```

**3. 적용**
```bash
sudo systemctl daemon-reload
sudo systemctl restart nallijaku
```

---

## 📋 체크리스트

### 배포 전 확인사항
- [ ] ddl-auto가 validate 또는 none인지 확인
- [ ] 마이그레이션 SQL 작성 완료
- [ ] 마이그레이션 SQL 로컬에서 테스트
- [ ] 백업 생성
- [ ] 마이그레이션 실행
- [ ] 애플리케이션 배포
- [ ] API 테스트

### 엔티티 변경 시
- [ ] NOT NULL 필드는 기본값 설정
- [ ] 마이그레이션 SQL 작성
- [ ] 기존 데이터 처리 방법 결정
- [ ] 롤백 계획 수립

---

## 🚨 긴급 상황 대응

### 문제: update로 인한 데이터 손실
```bash
# 1. 즉시 서비스 중지
sudo systemctl stop nallijaku

# 2. 백업에서 복원
sudo mysql nallijaku_prod_db < backup_20260108.sql

# 3. ddl-auto를 validate로 변경
# 4. 마이그레이션 SQL 수동 실행
# 5. 서비스 재시작
```

### 문제: validate로 인한 시작 실패
```bash
# 에러 로그 확인
sudo journalctl -u nallijaku -n 100

# 에러 예시:
# Schema-validation: missing column [type] in table [lessons]

# 해결: 누락된 컬럼 추가
sudo mysql nallijaku_prod_db
ALTER TABLE lessons ADD COLUMN type VARCHAR(20) DEFAULT '이론';
```

---

## 📚 참고 자료

- [Hibernate ddl-auto 공식 문서](https://docs.jboss.org/hibernate/orm/5.4/userguide/html_single/Hibernate_User_Guide.html#configurations-hbmddl)
- [Spring Boot Database Initialization](https://docs.spring.io/spring-boot/docs/current/reference/html/howto.html#howto.data-initialization)
- [Flyway Migration Tool](https://flywaydb.org/)
- [Liquibase](https://www.liquibase.org/)

---

## 💡 결론

**운영 환경에서는 절대 update 사용 금지!**

1. **로컬**: update (빠른 개발)
2. **개발 서버**: validate (협업)
3. **운영 서버**: validate (안전)

**스키마 변경은 항상 수동으로!**
- 마이그레이션 SQL 작성
- 백업 생성
- 수동 실행
- 검증
