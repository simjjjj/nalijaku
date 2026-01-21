# 배포 도구 가이드

## 🤔 현재 방식의 문제점

### 지금 사용 중인 방식
```bash
# 1. 로컬에서 빌드
.\mvnw.cmd clean package -DskipTests

# 2. SCP로 업로드
scp -i key.pem backend.jar ubuntu@13.209.55.84:/home/ubuntu/

# 3. SSH 접속
ssh -i key.pem ubuntu@13.209.55.84

# 4. 수동 배포
sudo mv backend.jar /opt/nallijaku/app.jar
sudo systemctl restart nallijaku
```

**문제점**:
- ❌ 매번 수동으로 명령어 입력
- ❌ 실수 가능성 높음
- ❌ 배포 이력 관리 안 됨
- ❌ 롤백 어려움
- ❌ 여러 서버에 배포 시 반복 작업

---

## 🛠️ 실무에서 사용하는 배포 도구

### 1. GUI 기반 SSH 클라이언트

#### 1-1. MobaXterm (Windows 추천 ⭐⭐⭐⭐⭐)
**다운로드**: https://mobaxterm.mobatek.net/

**장점**:
- 무료 (Home Edition)
- SSH, SFTP 통합
- 세션 저장 (서버 정보 저장)
- 파일 드래그 앤 드롭 업로드
- 멀티 탭 지원
- 터미널 분할

**사용법**:
```
1. MobaXterm 실행
2. Session → SSH
3. Remote host: 13.209.55.84
4. Username: ubuntu
5. Advanced SSH settings → Use private key: nallijaku-key.pem
6. OK → 저장
7. 다음부터는 더블클릭으로 접속!
```

**파일 업로드**:
- 왼쪽 SFTP 브라우저에서 드래그 앤 드롭

#### 1-2. PuTTY + WinSCP (Windows)
**PuTTY**: SSH 접속
**WinSCP**: 파일 전송

**장점**:
- 무료
- 가볍고 안정적
- 한글 지원

**단점**:
- 두 개 프로그램 필요
- 통합 환경 아님

#### 1-3. Termius (크로스 플랫폼)
**다운로드**: https://termius.com/

**장점**:
- Windows, Mac, Linux 모두 지원
- 클라우드 동기화 (여러 PC에서 사용)
- 모던한 UI
- SFTP 통합

**단점**:
- 무료 버전 제한 있음

---

### 2. CI/CD 파이프라인 (자동화 ⭐⭐⭐⭐⭐)

#### 2-1. GitHub Actions (추천!)

**설정 파일**: `.github/workflows/deploy.yml`

```yaml
name: Deploy to EC2

on:
  push:
    branches: [ main ]  # main 브랜치에 push 시 자동 배포

jobs:
  deploy:
    runs-on: ubuntu-latest
    
    steps:
    - name: Checkout code
      uses: actions/checkout@v3
    
    - name: Set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
    
    - name: Build with Maven
      run: ./mvnw clean package -DskipTests
    
    - name: Deploy to EC2
      env:
        PRIVATE_KEY: ${{ secrets.EC2_SSH_KEY }}
        HOST: ${{ secrets.EC2_HOST }}
        USER: ubuntu
      run: |
        echo "$PRIVATE_KEY" > private_key.pem
        chmod 600 private_key.pem
        
        # JAR 파일 업로드
        scp -i private_key.pem -o StrictHostKeyChecking=no \
          target/backend-0.0.1-SNAPSHOT.jar ${USER}@${HOST}:/home/ubuntu/
        
        # 배포 스크립트 실행
        ssh -i private_key.pem -o StrictHostKeyChecking=no ${USER}@${HOST} << 'EOF'
          sudo mv /home/ubuntu/backend-0.0.1-SNAPSHOT.jar /opt/nallijaku/app.jar
          sudo systemctl restart nallijaku
          sudo systemctl status nallijaku
        EOF
```

**장점**:
- ✅ Git push만 하면 자동 배포
- ✅ 배포 이력 자동 관리
- ✅ 실패 시 알림
- ✅ 무료 (public repo)

**설정 방법**:
```
1. GitHub 저장소 → Settings → Secrets and variables → Actions
2. New repository secret 클릭
3. EC2_SSH_KEY: SSH 키 내용 붙여넣기
4. EC2_HOST: 13.209.55.84
5. .github/workflows/deploy.yml 파일 생성
6. Git push → 자동 배포!
```

#### 2-2. Jenkins

**장점**:
- 강력한 플러그인 생태계
- 복잡한 파이프라인 구성 가능
- 자체 호스팅

**단점**:
- 설치/관리 필요
- 초기 설정 복잡

#### 2-3. GitLab CI/CD

**장점**:
- GitLab 통합
- 무료 (self-hosted)
- Docker 지원 우수

---

### 3. 배포 자동화 스크립트

#### 3-1. 로컬 배포 스크립트 (Windows)

**파일**: `backend/deploy/deploy.cmd`

```batch
@echo off
echo ========================================
echo 날리자쿠 백엔드 배포 스크립트
echo ========================================

echo.
echo [1/4] 빌드 중...
call mvnw.cmd clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo 빌드 실패!
    exit /b 1
)

echo.
echo [2/4] 서버로 업로드 중...
scp -i "C:\Users\82105\.ssh\nallijaku-key.pem" ^
    target\backend-0.0.1-SNAPSHOT.jar ^
    ubuntu@13.209.55.84:/home/ubuntu/

if %ERRORLEVEL% NEQ 0 (
    echo 업로드 실패!
    exit /b 1
)

echo.
echo [3/4] 서버에 배포 중...
ssh -i "C:\Users\82105\.ssh\nallijaku-key.pem" ubuntu@13.209.55.84 ^
    "sudo mv /home/ubuntu/backend-0.0.1-SNAPSHOT.jar /opt/nallijaku/app.jar && sudo systemctl restart nallijaku"

if %ERRORLEVEL% NEQ 0 (
    echo 배포 실패!
    exit /b 1
)

echo.
echo [4/4] 배포 완료! 상태 확인 중...
timeout /t 3 /nobreak > nul
ssh -i "C:\Users\82105\.ssh\nallijaku-key.pem" ubuntu@13.209.55.84 ^
    "sudo systemctl status nallijaku --no-pager"

echo.
echo ========================================
echo 배포 완료!
echo API: https://api.nallijaku.com/api/health
echo ========================================
pause
```

**사용법**:
```bash
# backend 폴더에서
.\deploy\deploy.cmd
```

**장점**:
- 한 번의 명령으로 전체 배포
- 에러 처리 자동화
- 배포 상태 확인

#### 3-2. PowerShell 스크립트

**파일**: `backend/deploy/deploy.ps1`

```powershell
# 날리자쿠 백엔드 배포 스크립트

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "날리자쿠 백엔드 배포 스크립트" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# 설정
$SSH_KEY = "C:\Users\82105\.ssh\nallijaku-key.pem"
$SERVER = "ubuntu@13.209.55.84"
$JAR_NAME = "backend-0.0.1-SNAPSHOT.jar"

# 1. 빌드
Write-Host "`n[1/4] 빌드 중..." -ForegroundColor Yellow
& .\mvnw.cmd clean package -DskipTests
if ($LASTEXITCODE -ne 0) {
    Write-Host "빌드 실패!" -ForegroundColor Red
    exit 1
}

# 2. 업로드
Write-Host "`n[2/4] 서버로 업로드 중..." -ForegroundColor Yellow
scp -i $SSH_KEY "target\$JAR_NAME" "${SERVER}:/home/ubuntu/"
if ($LASTEXITCODE -ne 0) {
    Write-Host "업로드 실패!" -ForegroundColor Red
    exit 1
}

# 3. 배포
Write-Host "`n[3/4] 서버에 배포 중..." -ForegroundColor Yellow
ssh -i $SSH_KEY $SERVER @"
    sudo mv /home/ubuntu/$JAR_NAME /opt/nallijaku/app.jar
    sudo systemctl restart nallijaku
"@
if ($LASTEXITCODE -ne 0) {
    Write-Host "배포 실패!" -ForegroundColor Red
    exit 1
}

# 4. 확인
Write-Host "`n[4/4] 배포 완료! 상태 확인 중..." -ForegroundColor Yellow
Start-Sleep -Seconds 3
ssh -i $SSH_KEY $SERVER "sudo systemctl status nallijaku --no-pager"

Write-Host "`n========================================" -ForegroundColor Green
Write-Host "배포 완료!" -ForegroundColor Green
Write-Host "API: https://api.nallijaku.com/api/health" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
```

**사용법**:
```powershell
# backend 폴더에서
.\deploy\deploy.ps1
```

---

### 4. Docker + Docker Compose (현대적 방식)

#### 4-1. Dockerfile

```dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app

COPY target/backend-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENV SPRING_PROFILES_ACTIVE=prod

ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### 4-2. docker-compose.yml

```yaml
version: '3.8'

services:
  backend:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - PROD_DATABASE_URL=jdbc:mysql://db:3306/nallijaku_prod_db
    depends_on:
      - db
    restart: always

  db:
    image: mysql:8.0
    environment:
      - MYSQL_ROOT_PASSWORD=rootpassword
      - MYSQL_DATABASE=nallijaku_prod_db
      - MYSQL_USER=nallijaku_user
      - MYSQL_PASSWORD=password123!
    volumes:
      - mysql-data:/var/lib/mysql
    restart: always

volumes:
  mysql-data:
```

**배포**:
```bash
# 한 번만 실행
docker-compose up -d

# 업데이트 시
docker-compose down
docker-compose up -d --build
```

---

### 5. AWS 관리 도구

#### 5-1. AWS Systems Manager Session Manager

**장점**:
- SSH 키 불필요
- 브라우저에서 접속
- 세션 로그 자동 기록
- IAM 권한 관리

**설정**:
```bash
# EC2에 SSM Agent 설치 (Ubuntu는 기본 설치됨)
# IAM Role 연결
# AWS Console → Systems Manager → Session Manager → Start session
```

#### 5-2. AWS CodeDeploy

**장점**:
- AWS 네이티브 배포 서비스
- 블루/그린 배포 지원
- 자동 롤백

---

## 🎯 실무에서 많이 사용하는 방식

### 스타트업/소규모
1. **GitHub Actions** (가장 많이 사용)
2. **MobaXterm** + 수동 배포
3. **배포 스크립트** (deploy.sh)

### 중규모 기업
1. **Jenkins** + **Docker**
2. **GitLab CI/CD**
3. **AWS CodeDeploy**

### 대기업
1. **Kubernetes** (k8s)
2. **ArgoCD** (GitOps)
3. **Spinnaker**
4. **Jenkins X**

---

## 💡 날리자쿠 프로젝트 추천

### 단기 (지금 바로 적용)
**MobaXterm + 배포 스크립트**

1. MobaXterm 설치
2. `deploy.cmd` 스크립트 생성
3. 배포 시: `.\deploy\deploy.cmd` 실행

**장점**:
- 설정 간단
- 즉시 사용 가능
- 실수 방지

### 중기 (프로젝트 성장 시)
**GitHub Actions**

1. `.github/workflows/deploy.yml` 생성
2. GitHub Secrets 설정
3. Git push만 하면 자동 배포

**장점**:
- 완전 자동화
- 배포 이력 관리
- 팀 협업 용이

### 장기 (서비스 확장 시)
**Docker + Kubernetes**

**장점**:
- 확장성
- 무중단 배포
- 멀티 서버 관리

---

## 📝 결론

### 현재 상황
- ✅ CMD/PowerShell로 배포 가능
- ✅ 실무에서도 CLI 많이 사용
- ⚠️ 하지만 자동화가 더 좋음

### 추천 순서
1. **지금**: MobaXterm 설치 (GUI로 편하게)
2. **다음 주**: 배포 스크립트 작성 (자동화)
3. **다음 달**: GitHub Actions 설정 (완전 자동화)

### 실무 현실
- **신입/주니어**: GUI 도구 + 수동 배포
- **시니어**: CLI + 자동화 스크립트
- **DevOps**: CI/CD 파이프라인 구축

**결론**: CLI도 중요하지만, 도구를 활용하는 것이 더 효율적입니다!
