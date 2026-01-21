@echo off
chcp 65001 > nul
echo ========================================
echo 운영 서버 데이터베이스 확인
echo ========================================
echo.

echo === 1. 데이터베이스 목록 ===
ssh nallijaku "mysql -u nallijaku -pnallijaku123! -e 'SHOW DATABASES;' 2>/dev/null"

echo.
echo === 2. nallijaku_db 테이블 목록 ===
ssh nallijaku "mysql -u nallijaku -pnallijaku123! nallijaku_db -e 'SHOW TABLES;' 2>/dev/null"

echo.
echo === 3. user 테이블 구조 ===
ssh nallijaku "mysql -u nallijaku -pnallijaku123! nallijaku_db -e 'DESCRIBE user;' 2>/dev/null"

echo.
pause
