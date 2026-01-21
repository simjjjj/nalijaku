@echo off
chcp 65001 > nul
echo ========================================
echo 날리자쿠 실시간 로그 (Ctrl+C로 종료)
echo ========================================
ssh nallijaku "sudo journalctl -u nallijaku.service -f"
