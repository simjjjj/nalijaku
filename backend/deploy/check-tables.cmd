@echo off
chcp 65001 > nul
echo ========================================
echo 운영 서버 테이블 목록 확인
echo ========================================
echo.
echo 데이터베이스: nallijaku_prod_db
echo.
ssh nallijaku "mysql -u nallijaku -pnallijaku123! nallijaku_prod_db -e 'SHOW TABLES;' 2>/dev/null"
echo.
pause
