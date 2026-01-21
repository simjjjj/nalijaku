@echo off
chcp 65001 > nul
setlocal

echo ========================================
echo SQL 실행 스크립트
echo ========================================
echo.

set SQL_FILE=%1
if "%SQL_FILE%"=="" (
    set SQL_FILE=..\link-user-to-instructor.sql
)

if not exist "%SQL_FILE%" (
    echo 오류: SQL 파일을 찾을 수 없습니다: %SQL_FILE%
    pause
    exit /b 1
)

set SSH_KEY=C:\Users\82105\.ssh\nallijaku-key.pem
set SERVER=ubuntu@13.209.55.84
set REMOTE_PATH=/tmp/temp.sql
set DB_NAME=nallijaku_prod_db

echo [1/3] SQL 파일 업로드 중...
scp -i "%SSH_KEY%" "%SQL_FILE%" %SERVER%:%REMOTE_PATH%
if errorlevel 1 (
    echo 오류: 파일 업로드 실패
    pause
    exit /b 1
)

echo.
echo [2/3] SQL 실행 중...
ssh -i "%SSH_KEY%" %SERVER% "mysql -u nallijaku -pnallijaku123! %DB_NAME% < %REMOTE_PATH%"
if errorlevel 1 (
    echo 오류: SQL 실행 실패
    pause
    exit /b 1
)

echo.
echo [3/3] 임시 파일 삭제 중...
ssh -i "%SSH_KEY%" %SERVER% "rm %REMOTE_PATH%"

echo.
echo ========================================
echo SQL 실행 완료!
echo ========================================
pause
