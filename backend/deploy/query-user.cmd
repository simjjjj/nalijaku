@echo off
chcp 65001 > nul
setlocal

echo ========================================
echo 날리자쿠 운영 서버 - 사용자 조회
echo ========================================
echo.

if "%1"=="" (
    set /p username="조회할 사용자명을 입력하세요: "
) else (
    set username=%1
)

echo.
echo [%username%] 사용자 정보를 조회합니다...
echo ========================================
echo.

echo === 1. 기본 사용자 정보 ===
ssh nallijaku "mysql -u nallijaku -pnallijaku123! nallijaku_db -e \"SELECT id, username, email, phone, organization, role, account_enabled, account_locked, email_verified, created_at FROM user WHERE username = '%username%';\" 2>/dev/null"

echo.
echo === 2. 강사 정보 (강사인 경우) ===
ssh nallijaku "mysql -u nallijaku -pnallijaku123! nallijaku_db -e \"SELECT i.id AS instructor_id, i.user_id, i.name AS instructor_name, i.region, i.subtitle, i.is_featured FROM instructor i JOIN user u ON i.user_id = u.id WHERE u.username = '%username%';\" 2>/dev/null"

echo.
echo === 3. 강의 그룹 목록 ===
ssh nallijaku "mysql -u nallijaku -pnallijaku123! nallijaku_db -e \"SELECT icg.id AS group_id, icg.school_name, icg.student_count, icg.start_date, icg.end_date, COUNT(icgc.id) AS course_count FROM instructor_class_group icg JOIN instructor i ON icg.instructor_id = i.id JOIN user u ON i.user_id = u.id LEFT JOIN instructor_class_group_course icgc ON icg.id = icgc.class_group_id WHERE u.username = '%username%' GROUP BY icg.id ORDER BY icg.created_at DESC;\" 2>/dev/null"

echo.
echo === 4. 장바구니 ===
ssh nallijaku "mysql -u nallijaku -pnallijaku123! nallijaku_db -e \"SELECT ci.id AS cart_item_id, lm.title, lm.price, ci.added_at FROM cart_item ci JOIN user u ON ci.user_id = u.id JOIN learning_material lm ON ci.learning_material_id = lm.id WHERE u.username = '%username%' ORDER BY ci.added_at DESC;\" 2>/dev/null"

echo.
echo ========================================
echo 조회 완료!
echo ========================================
pause
endlocal
