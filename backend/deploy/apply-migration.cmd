@echo off
REM 수동 마이그레이션 적용 스크립트

echo ========================================
echo 날리자쿠 DB 수동 마이그레이션
echo ========================================
echo.

echo 경고: 운영 DB를 변경합니다!
echo 반드시 백업을 먼저 수행하세요!
echo.
echo 계속하려면 아무 키나 누르세요...
pause
echo.

echo [1] DB 백업 중...
ssh -i C:\Users\82105\.ssh\nallijaku-key.pem ubuntu@13.209.55.84 "mysqldump -u nallijaku_prod_user -p'password123!' nallijaku_prod_db > ~/backup_before_migration_$(date +%%Y%%m%%d_%%H%%M%%S).sql"
echo 백업 완료!
echo.

echo [2] 마이그레이션 파일 업로드...
scp -i C:\Users\82105\.ssh\nallijaku-key.pem backend\deploy\manual-migration.sql ubuntu@13.209.55.84:~/
echo.

echo [3] 마이그레이션 실행...
ssh -i C:\Users\82105\.ssh\nallijaku-key.pem ubuntu@13.209.55.84 "mysql -u nallijaku_prod_user -p'password123!' nallijaku_prod_db < ~/manual-migration.sql"
echo.

echo [4] 마이그레이션 완료!
echo 이제 서버를 재배포하세요.
echo.

pause
