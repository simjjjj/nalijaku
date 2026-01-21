@echo off
REM 운영 서버 재시작 스크립트

echo ========================================
echo 날리자쿠 백엔드 서버 재시작
echo ========================================
echo.

echo 경고: 운영 서버를 재시작합니다!
echo 계속하려면 아무 키나 누르세요...
pause
echo.

echo [1] 서버 접속 및 재시작...
ssh -i C:\Users\82105\.ssh\nallijaku-key.pem ubuntu@13.209.55.84 "sudo systemctl restart nallijaku && sleep 5 && sudo systemctl status nallijaku"
echo.

echo [2] Health Check...
timeout /t 10 /nobreak
curl -s https://api.nallijaku.com/api/health
echo.

echo 완료!
pause
