#!/bin/bash

# MySQL Workbench 연결을 위한 사용자 권한 설정 스크립트

echo "=== MySQL 사용자 권한 확인 및 수정 ==="

# 1. 현재 root 사용자 권한 확인
echo "1. 현재 root 사용자 권한 확인..."
sudo mysql -e "SELECT user, host FROM mysql.user WHERE user='root';"

# 2. root@localhost 권한이 없으면 생성
echo ""
echo "2. root@localhost 권한 설정..."
sudo mysql -e "
ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'password123!';
GRANT ALL PRIVILEGES ON *.* TO 'root'@'localhost' WITH GRANT OPTION;
FLUSH PRIVILEGES;
"

# 3. 변경 사항 확인
echo ""
echo "3. 변경 후 권한 확인..."
sudo mysql -e "SELECT user, host FROM mysql.user WHERE user='root';"

echo ""
echo "=== 완료 ==="
echo "이제 MySQL Workbench에서 다시 연결을 시도해보세요."
