@echo off
chcp 65001 > nul
setlocal

echo ========================================
echo 날리자쿠 백엔드 로그 확인
echo ========================================
echo.

:menu
echo [1] 실시간 로그 보기 (Ctrl+C로 종료)
echo [2] 최근 50줄 보기
echo [3] 최근 100줄 보기
echo [4] 최근 200줄 보기
echo [5] 에러 로그만 보기
echo [6] 서비스 상태 확인
echo [0] 종료
echo.
set /p choice="선택하세요 (0-6): "

if "%choice%"=="1" goto realtime
if "%choice%"=="2" goto tail50
if "%choice%"=="3" goto tail100
if "%choice%"=="4" goto tail200
if "%choice%"=="5" goto errors
if "%choice%"=="6" goto status
if "%choice%"=="0" goto end
goto menu

:realtime
echo.
echo 실시간 로그를 표시합니다... (Ctrl+C로 종료)
echo ========================================
ssh nallijaku "sudo journalctl -u nallijaku.service -f"
goto menu

:tail50
echo.
echo 최근 50줄 로그:
echo ========================================
ssh nallijaku "sudo journalctl -u nallijaku.service -n 50 --no-pager"
echo.
pause
goto menu

:tail100
echo.
echo 최근 100줄 로그:
echo ========================================
ssh nallijaku "sudo journalctl -u nallijaku.service -n 100 --no-pager"
echo.
pause
goto menu

:tail200
echo.
echo 최근 200줄 로그:
echo ========================================
ssh nallijaku "sudo journalctl -u nallijaku.service -n 200 --no-pager"
echo.
pause
goto menu

:errors
echo.
echo 에러 로그만 표시:
echo ========================================
ssh nallijaku "sudo journalctl -u nallijaku.service -p err --no-pager -n 100"
echo.
pause
goto menu

:status
echo.
echo 서비스 상태:
echo ========================================
ssh nallijaku "sudo systemctl status nallijaku.service"
echo.
pause
goto menu

:end
echo.
echo 종료합니다.
endlocal
