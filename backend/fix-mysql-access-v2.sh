#!/bin/bash

# MySQL Workbench 연결을 위한 사용자 권한 설정 스크립트 v2

echo "=== MySQL 사용자 권한 확인 및 수정 ==="

# 1. 현재 root 사용자 권한 확인
echo "1. 현재 root 사용자 권한 확인..."
sudo mysql -e "SELECT user, host, plugin FROM mysql.user WHERE user='root';"

# 2. root@localhost 비밀번호 설정
echo ""
echo "2. root@localhost 비밀번호 설정..."
sudo mysql <<EOF
ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'password123!';
FLUSH PRIVILEGES;
EOF

# 3. 변경 사항 확인
echo ""
echo "3. 변경 후 권한 확인..."
sudo mysql -e "SELECT user, host, plugin FROM mysql.user WHERE user='root';"

# 4. 비밀번호로 로그인 테스트
echo ""
echo "4. 비밀번호로 로그인 테스트..."
mysql -u root -ppassword123! -e "SELECT 'MySQL 로그인 성공!' as status;"

echo ""
echo "=== 완료 ==="
echo "이제 MySQL Workbench에서 다시 연결을 시도해보세요."
