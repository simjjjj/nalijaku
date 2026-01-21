@echo off
REM 운영 서버 상태 확인 스크립트

echo ========================================
echo 날리자쿠 백엔드 서버 상태 확인
echo ========================================
echo.

echo [1] API 서버 Health Check...
curl -s https://api.nallijaku.com/api/health
echo.
echo.

echo [2] 서버 프로세스 확인...
ssh -i C:\Users\82105\.ssh\nallijaku-key.pem ubuntu@13.209.55.84 "ps aux | grep java"
echo.

echo [3] 서버 로그 확인 (최근 50줄)...
ssh -i C:\Users\82105\.ssh\nallijaku-key.pem ubuntu@13.209.55.84 "sudo journalctl -u nallijaku -n 50 --no-pager"
echo.

echo [4] 서버 재시작이 필요한 경우...
echo ssh -i C:\Users\82105\.ssh\nallijaku-key.pem ubuntu@13.209.55.84
echo sudo systemctl restart nallijaku
echo sudo systemctl status nallijaku
echo.

pause
