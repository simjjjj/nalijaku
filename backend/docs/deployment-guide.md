# 날리자쿠 백엔드 배포 가이드

## 📋 배포 환경 개요

### 로컬 개발 환경
- **OS**: Windows
- **포트**: 9090
- **프로필**: `local`
- **DB**: MySQL 8.0 (localhost:3306)
- **DB명**: `nallijaku_db`
- **DB 사용자**: `nallijaku_user` / `password123`

### 실제 운영 환경 (AWS EC2)
- **서버**: AWS EC2 (Ubuntu)
- **IP**: 13.209.55.84
- **도메인**: api.nallijaku.com
- **포트**: 8080 (내부), 443 (외부 HTTPS)
- **프로필**: `local` (현재 설정)
- **DB**: MySQL 8.0 (localhost)
- **DB명**: `nallijaku_prod_db`
- **DB 사용자**: `nallijaku_user` / `password123!`

---

## 🔧 로컬 개발 환경 설정

### 1. 사전 요구사항
- Java 17
- MySQL 8.0
- Maven (또는 내장 mvnw 사용)

### 2. MySQL 데이터베이스 설정
```sql
-- MySQL Workbench 또는 CLI에서 실행
CREATE DATABASE nallijaku_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER 'nallijaku_user'@'localhost' IDENTIFIED BY 'password123';
GRANT ALL PRIVILEGES ON nallijaku_db.* TO 'nallijaku_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. 애플리케이션 실행
```bash
# backend 폴더에서
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local

# 또는
.\mvnw.cmd clean package -DskipTests
java -jar -Dspring.profiles.active=local target/backend-0.0.1-SNAPSHOT.jar
```

### 4. 접속 확인
```
http://localhost:9090/api/health
http://localhost:9090/api/resources/categories
```

### 5. 로컬 설정 파일
**파일**: `src/main/resources/application-local.yml`

**주요 설정**:
- 포트: 9090
- Context Path: /api
- DB URL: jdbc:mysql://localhost:3306/nallijaku_db
- JPA ddl-auto: update (자동 스키마 업데이트)
- 로그 레벨: DEBUG
- 파일 저장: ./uploads/local

---

## 🚀 실제 배포 (AWS EC2)

### 1. 서버 구조
```
AWS EC2 (Ubuntu)
├── Java 17
├── MySQL 8.0 (localhost)
├── Nginx (리버스 프록시)
│   ├── HTTP (80) → HTTPS (443) 리다이렉트
│   └── HTTPS (443) → Spring Boot (8080)
├── Let's Encrypt SSL 인증서
└── systemd 서비스 (nallijaku.service)
```

### 2. 배포 프로세스

#### Step 1: 로컬에서 빌드
```bash
# backend 폴더에서
.\mvnw.cmd clean package -DskipTests
```
**결과**: `target/backend-0.0.1-SNAPSHOT.jar` 생성

#### Step 2: 서버로 업로드
```bash
scp -i "C:\Users\82105\.ssh\nallijaku-key.pem" ^
    backend/target/backend-0.0.1-SNAPSHOT.jar ^
    ubuntu@13.209.55.84:/home/ubuntu/
```

#### Step 3: 서버에서 배포
```bash
# SSH 접속
ssh -i "C:\Users\82105\.ssh\nallijaku-key.pem" ubuntu@13.209.55.84

# JAR 파일 이동
sudo mv /home/ubuntu/backend-0.0.1-SNAPSHOT.jar /opt/nallijaku/app.jar

# 서비스 재시작
sudo systemctl restart nallijaku

# 상태 확인
sudo systemctl status nallijaku

# 로그 확인
sudo journalctl -u nallijaku -f
```

### 3. systemd 서비스 설정
**파일**: `/etc/systemd/system/nallijaku.service`

```ini
[Unit]
Description=Nallijaku Backend Application
After=network.target mysql.service

[Service]
Type=simple
User=nallijaku
Group=nallijaku
WorkingDirectory=/opt/nallijaku
EnvironmentFile=/opt/nallijaku/app.env
ExecStart=/usr/bin/java -jar -Dspring.profiles.active=local -Dserver.port=8080 /opt/nallijaku/app.jar
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

**주의**: 현재 프로필이 `local`로 설정되어 있습니다!

### 4. Nginx 설정
**파일**: `/etc/nginx/sites-available/nallijaku`

```nginx
server {
    listen 80;
    server_name api.nallijaku.com;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl;
    server_name api.nallijaku.com;

    ssl_certificate /etc/letsencrypt/live/api.nallijaku.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/api.nallijaku.com/privkey.pem;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

### 5. 데이터베이스 관리

#### 스키마 변경 시
```bash
# 1. SQL 파일 업로드
scp -i "C:\Users\82105\.ssh\nallijaku-key.pem" ^
    backend/alter-xxx.sql ^
    ubuntu@13.209.55.84:/home/ubuntu/

# 2. SSH 접속 후 실행
ssh -i "C:\Users\82105\.ssh\nallijaku-key.pem" ubuntu@13.209.55.84
sudo mysql nallijaku_prod_db < /home/ubuntu/alter-xxx.sql
```

#### 백업
```bash
# 백업 생성
sudo mysqldump -u root -p nallijaku_prod_db > backup_$(date +%Y%m%d).sql

# 복원
sudo mysql -u root -p nallijaku_prod_db < backup_20260108.sql
```

---

## 🔍 현재 설정 상태

### ⚠️ 주의사항

**1. 프로필 불일치**
- systemd 서비스: `local` 프로필 사용 중
- 실제 DB: `nallijaku_prod_db` (프로덕션 DB)
- **권장**: 프로필을 `prod`로 변경하거나, DB를 `nallijaku_db`로 통일

**2. DB 비밀번호**
- 로컬: `password123`
- 서버: `password123!`
- 설정 파일에서 일치하는지 확인 필요

**3. JPA ddl-auto**
- 로컬: `update` (자동 스키마 변경)
- 프로덕션: `validate` (변경 금지, 검증만)
- 현재 서버는 `local` 프로필이므로 `update` 사용 중

---

## 📊 환경별 비교

| 항목 | 로컬 개발 | 실제 운영 |
|------|----------|----------|
| **프로필** | local | local (⚠️ prod 권장) |
| **포트** | 9090 | 8080 |
| **Context Path** | /api | /api |
| **DB 호스트** | localhost | localhost |
| **DB 이름** | nallijaku_db | nallijaku_prod_db |
| **DB 사용자** | nallijaku_user | nallijaku_user |
| **DB 비밀번호** | password123 | password123! |
| **JPA ddl-auto** | update | update (⚠️ validate 권장) |
| **로그 레벨** | DEBUG | DEBUG (⚠️ INFO 권장) |
| **SSL** | 없음 | Let's Encrypt |
| **도메인** | localhost | api.nallijaku.com |
| **파일 저장** | ./uploads/local | /opt/nallijaku/uploads |

---

## 🛠️ 유용한 명령어

### 서버 관리
```bash
# 서비스 상태 확인
sudo systemctl status nallijaku

# 서비스 재시작
sudo systemctl restart nallijaku

# 로그 실시간 확인
sudo journalctl -u nallijaku -f

# 최근 100줄 로그
sudo journalctl -u nallijaku -n 100

# MySQL 접속
sudo mysql nallijaku_prod_db

# Nginx 재시작
sudo systemctl restart nginx

# SSL 인증서 갱신
sudo certbot renew
```

### 로컬 개발
```bash
# 빌드
.\mvnw.cmd clean package -DskipTests

# 실행
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local

# 테스트
.\mvnw.cmd test
```

---

## 🔐 보안 권장사항

1. **프로필 변경**: systemd 서비스에서 `prod` 프로필 사용
2. **JPA 설정**: 프로덕션에서 `ddl-auto: validate` 사용
3. **로그 레벨**: 프로덕션에서 `INFO` 레벨 사용
4. **환경 변수**: 민감 정보는 환경 변수로 관리
5. **정기 백업**: 데이터베이스 자동 백업 설정
6. **SSL 갱신**: Let's Encrypt 인증서 자동 갱신 확인

---

## 📞 문의

배포 관련 문의: 백엔드 개발팀
