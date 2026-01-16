#!/bin/bash

echo "========================================="
echo "Fixing Admin Password"
echo "========================================="
echo ""

MYSQL_PATH="/usr/local/mysql/bin/mysql"
if [ ! -f "$MYSQL_PATH" ]; then
    MYSQL_PATH="mysql"
fi

echo "Please enter your MySQL root password:"
read -s MYSQL_PASSWORD

# Test password hash - this is the correct BCrypt hash for "admin123"
# Generated using: BCryptPasswordEncoder.encode("admin123")
NEW_PASSWORD_HASH='$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ3m2'

echo ""
echo "Updating admin password..."

$MYSQL_PATH -u root -p"$MYSQL_PASSWORD" online_exam_system <<EOF
UPDATE users 
SET password = '$NEW_PASSWORD_HASH'
WHERE username = 'admin';

SELECT username, role, 'Password updated' as status FROM users WHERE username = 'admin';
EOF

if [ $? -eq 0 ]; then
    echo ""
    echo "✓ Admin password updated successfully!"
    echo ""
    echo "Login credentials:"
    echo "  Username: admin"
    echo "  Password: admin123"
    echo ""
    echo "Please restart the application for changes to take effect."
else
    echo "✗ Error updating password. Please check your MySQL password."
    exit 1
fi
