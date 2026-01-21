@echo off
chcp 65001 > nul
echo ========================================
echo 운영 서버 DB 스키마 추출
echo ========================================
echo.

set SSH_KEY=C:\Users\82105\.ssh\nallijaku-key.pem
set SERVER=ubuntu@13.209.55.84
set DB_NAME=nallijaku_prod_db
set DB_USER=nallijaku_prod_user
set DB_PASS=password123!

echo [1/2] 테이블 목록 조회 중...
ssh -i "%SSH_KEY%" %SERVER% "mysql -u %DB_USER% -p%DB_PASS% %DB_NAME% -e 'SHOW TABLES;'"

echo.
echo [2/2] 전체 스키마 구조 추출 중...
echo.
ssh -i "%SSH_KEY%" %SERVER% "mysqldump -u %DB_USER% -p%DB_PASS% --no-data --skip-add-drop-table %DB_NAME%" > schema-export.sql

echo.
echo ========================================
echo 스키마가 schema-export.sql에 저장되었습니다.
echo ========================================
pause
