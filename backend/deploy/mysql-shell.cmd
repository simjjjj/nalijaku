@echo off
chcp 65001 > nul
echo ========================================
echo 날리자쿠 운영 서버 MySQL 접속
echo ========================================
echo.
echo MySQL 쉘에 접속합니다...
echo 종료하려면 'exit' 또는 'quit'를 입력하세요.
echo.
ssh nallijaku "mysql -u nallijaku -pnallijaku123! nallijaku_db"
