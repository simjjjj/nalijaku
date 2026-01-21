@echo off
chcp 65001 > nul
echo ========================================
echo 날리자쿠 최근 로그 (100줄)
echo ========================================
ssh nallijaku "sudo journalctl -u nallijaku.service -n 100 --no-pager"
pause
