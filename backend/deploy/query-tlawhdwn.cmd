@echo off
chcp 65001 > nul
echo ========================================
echo tlawhdwn 사용자 정보 조회 (운영 서버)
echo ========================================
echo.

echo === 기본 정보 ===
ssh nallijaku "mysql -u nallijaku -pnallijaku123! nallijaku_db -e \"SELECT * FROM user WHERE username = 'tlawhdwn'\G\" 2>/dev/null"

echo.
echo === 강사 정보 ===
ssh nallijaku "mysql -u nallijaku -pnallijaku123! nallijaku_db -e \"SELECT i.* FROM instructor i JOIN user u ON i.user_id = u.id WHERE u.username = 'tlawhdwn'\G\" 2>/dev/null"

echo.
echo === 강의 그룹 ===
ssh nallijaku "mysql -u nallijaku -pnallijaku123! nallijaku_db -e \"SELECT icg.id, icg.school_name, icg.student_count, icg.start_date, icg.end_date, icg.class_link, icg.announcement FROM instructor_class_group icg JOIN instructor i ON icg.instructor_id = i.id JOIN user u ON i.user_id = u.id WHERE u.username = 'tlawhdwn';\" 2>/dev/null"

echo.
pause
