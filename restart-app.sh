#!/bin/bash

echo "Stopping the application..."
pkill -f "OnlineExamPlatformApplication" || echo "No running instance found"

echo "Waiting 2 seconds..."
sleep 2

echo "Starting the application..."
cd "/Users/rishavghosh/Desktop/Online Exam Platform/project"
mvn spring-boot:run > /dev/null 2>&1 &

echo "Application is starting in the background..."
echo "Wait a few seconds and then try logging in again."
echo ""
echo "Login credentials:"
echo "  Username: admin"
echo "  Password: admin123"
