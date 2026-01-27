@echo off
REM 서버 프로파일을 prod로 변경하는 스크립트

echo ========================================
echo 서버 프로파일 수정 (local -> prod)
echo ========================================
echo.

echo [1] 서버 접속 및 systemd 서비스 파일 수정...
ssh -i C:\Users\82105\.ssh\nallijaku-key.pem ubuntu@13.209.55.84 "sudo sed -i 's/SPRING_PROFILES_ACTIVE=local/SPRING_PROFILES_ACTIVE=prod/g' /etc/systemd/system/nallijaku.service && sudo systemctl daemon-reload"
echo.

echo [2] 최신 코드 pull...
ssh -i C:\Users\82105\.ssh\nallijaku-key.pem ubuntu@13.209.55.84 "cd /opt/nallijaku && sudo git pull origin backend"
echo.

echo [3] 서비스 재시작...
ssh -i C:\Users\82105\.ssh\nallijaku-key.pem ubuntu@13.209.55.84 "sudo systemctl restart nallijaku"
echo.

echo [4] 서비스 상태 확인...
timeout /t 5 /nobreak
ssh -i C:\Users\82105\.ssh\nallijaku-key.pem ubuntu@13.209.55.84 "sudo systemctl status nallijaku"
echo.

echo 완료!
pause
