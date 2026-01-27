@echo off
chcp 65001 > nul
echo ========================================
echo 날리자쿠 백엔드 배포 스크립트
echo ========================================

cd /d "%~dp0.."

echo.
echo [1/4] 빌드 중...
call mvnw.cmd clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] 빌드 실패!
    pause
    exit /b 1
)

echo.
echo [2/4] 서버로 업로드 중...
scp -i "C:\Users\82105\.ssh\nallijaku-key.pem" target\backend-0.0.1-SNAPSHOT.jar ubuntu@13.209.55.84:/home/ubuntu/

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] 업로드 실패!
    pause
    exit /b 1
)

echo.
echo [3/4] 서버에 배포 중...
ssh -i "C:\Users\82105\.ssh\nallijaku-key.pem" ubuntu@13.209.55.84 "sudo mv /home/ubuntu/backend-0.0.1-SNAPSHOT.jar /opt/nallijaku/app.jar && sudo systemctl restart nallijaku"

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] 배포 실패!
    pause
    exit /b 1
)

echo.
echo [4/4] 배포 완료! 상태 확인 중... 
timeout /t 3 /nobreak > nul
ssh -i "C:\Users\82105\.ssh\nallijaku-key.pem" ubuntu@13.209.55.84 "sudo systemctl status nallijaku --no-pager"

echo.
echo ========================================
echo 배포 완료!
echo API: https://api.nallijaku.com/api/health
echo ========================================
pause
