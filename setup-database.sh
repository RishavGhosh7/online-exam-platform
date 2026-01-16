#!/bin/bash

# Database Setup Script for Online Exam Platform
# This script will create the database and run the schema

echo "========================================="
echo "Online Exam Platform - Database Setup"
echo "========================================="
echo ""

# Check if MySQL is available
MYSQL_PATH="/usr/local/mysql/bin/mysql"
if [ ! -f "$MYSQL_PATH" ]; then
    MYSQL_PATH="mysql"
fi

# Prompt for MySQL root password
echo "Please enter your MySQL root password:"
read -s MYSQL_PASSWORD

echo ""
echo "Creating database 'online_exam_system'..."
$MYSQL_PATH -u root -p"$MYSQL_PASSWORD" -e "CREATE DATABASE IF NOT EXISTS online_exam_system;" 2>/dev/null

if [ $? -eq 0 ]; then
    echo "✓ Database created successfully!"
    echo ""
    echo "Running schema script..."
    $MYSQL_PATH -u root -p"$MYSQL_PASSWORD" online_exam_system < database/schema.sql 2>/dev/null
    
    if [ $? -eq 0 ]; then
        echo "✓ Schema created successfully!"
        echo "✓ Default admin user created!"
        echo ""
        echo "========================================="
        echo "Database setup completed!"
        echo "========================================="
        echo ""
        echo "Default Admin Credentials:"
        echo "  Username: admin"
        echo "  Password: admin123"
        echo ""
        echo "You can now start the Spring Boot application!"
    else
        echo "✗ Error running schema script. Please check your MySQL password and try again."
        exit 1
    fi
else
    echo "✗ Error creating database. Please check your MySQL password and try again."
    exit 1
fi
