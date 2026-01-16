#!/bin/bash

# Script to update MySQL password in application.properties

echo "========================================="
echo "Update MySQL Password in application.properties"
echo "========================================="
echo ""
echo "Please enter your MySQL root password:"
read -s MYSQL_PASSWORD

if [ -z "$MYSQL_PASSWORD" ]; then
    echo "Error: Password cannot be empty!"
    exit 1
fi

# Update the password in application.properties
PROPERTIES_FILE="src/main/resources/application.properties"

# Use sed to replace the password line
if [[ "$OSTYPE" == "darwin"* ]]; then
    # macOS
    sed -i '' "s/spring.datasource.password=.*/spring.datasource.password=$MYSQL_PASSWORD/" "$PROPERTIES_FILE"
else
    # Linux
    sed -i "s/spring.datasource.password=.*/spring.datasource.password=$MYSQL_PASSWORD/" "$PROPERTIES_FILE"
fi

echo ""
echo "✓ Password updated successfully in application.properties!"
echo ""
echo "You can now run: mvn spring-boot:run"
