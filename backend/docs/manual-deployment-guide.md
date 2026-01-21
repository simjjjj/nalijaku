# 수동 배포 가이드 - 학습자료 순서 변경 기능

## 📋 배포 순서

### 1단계: DB 스키마 변경 (먼저!)
### 2단계: 백엔드 배포

---

## 1️⃣ DB 스키마 변경

### 방법 1: run-sql.cmd 사용 (추천)

```bash
cd backend\deploy
run-sql.cmd ..\add-display-order-column.sql
```

### 방법 2: MySQL Workbench 사용

1. MySQL Workbench에서 운영 서버 연결
2. `backend/add-display-order-column.sql` 파일 열기
3. 전체 선택 (Ctrl+A)
4. 실행 (Ctrl+Shift+Enter)

### 방법 3: SSH로 직접 실행

```bash
# 로컬에서 파일 업로드
scp backend/add-display-order-column.sql nallijaku:/tmp/

# SSH 접속
ssh nallijaku

# SQL 실행
mysql -u nallijaku -pnallijaku123! nallijaku_db < /tmp/add-display-order-column.sql

# 확인
mysql -u nallijaku -pnallijaku123! nallijaku_db -e "DESCRIBE learning_materials;"
```

### 확인 방법

```sql
-- display_order 컬럼이 추가되었는지 확인
DESCRIBE learning_materials;

-- 기존 데이터에 순서가 부여되었는지 확인
SELECT id, title, display_order 
FROM learning_materials 
ORDER BY display_order 
LIMIT 10;
```

---

## 2️⃣ 백엔드 배포

DB 스키마 변경이 완료된 후에 배포하세요!

```bash
cd backend\deploy
deploy.cmd
```

### 배포 확인

```bash
# 로그 확인
logs.cmd

# API 테스트
curl -X GET https://api.nallijaku.com/api/resources
```

---

## 🔍 배포 후 테스트

### 1. 목록 조회 테스트
```bash
curl https://api.nallijaku.com/api/resources
```

응답에서 `displayOrder` 필드 확인

### 2. 순서 변경 테스트 (Postman)
```
PATCH https://api.nallijaku.com/api/resources/reorder
Authorization: Bearer {admin_token}
Content-Type: application/json

Body:
{
  "orders": [
    { "id": 1, "order": 1 },
    { "id": 2, "order": 2 }
  ]
}
```

---

## ⚠️ 주의사항

1. **반드시 DB 스키마를 먼저 변경하세요!**
   - 순서를 바꾸면 백엔드가 에러 발생

2. **백업 권장**
   ```sql
   -- 테이블 백업
   CREATE TABLE learning_materials_backup AS 
   SELECT * FROM learning_materials;
   ```

3. **롤백 방법**
   ```sql
   -- 컬럼 삭제 (문제 발생 시)
   ALTER TABLE learning_materials DROP COLUMN display_order;
   DROP INDEX idx_learning_materials_display_order ON learning_materials;
   ```

---

## 🐛 문제 해결

### Q: 컬럼 추가 시 에러가 나요
```
Error: Duplicate column name 'display_order'
```
A: 이미 컬럼이 존재합니다. 확인:
```sql
DESCRIBE learning_materials;
```

### Q: 백엔드 배포 후 에러가 나요
A: 
1. 로그 확인: `logs.cmd`
2. DB 컬럼 확인: `DESCRIBE learning_materials;`
3. 컬럼이 없으면 1단계부터 다시

### Q: 순서가 NULL로 표시돼요
A: 3번 단계(기존 데이터 순서 부여)가 실행되지 않았습니다:
```sql
SET @row_number = 0;
UPDATE learning_materials 
SET display_order = (@row_number:=@row_number + 1)
ORDER BY created_at ASC;
```

---

## 📝 체크리스트

배포 전:
- [ ] 로컬에서 빌드 테스트 완료
- [ ] DB 백업 완료 (선택)

배포 중:
- [ ] 1단계: DB 스키마 변경 완료
- [ ] DB 변경 확인 완료
- [ ] 2단계: 백엔드 배포 완료

배포 후:
- [ ] 서비스 정상 작동 확인
- [ ] API 테스트 완료
- [ ] 로그 확인 완료

---

**작성일**: 2026-01-19
**작성자**: 날리자쿠 개발팀
