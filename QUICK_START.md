# Quick Start Guide - Online Exam Platform

Follow these steps to get your application running:

## Step 1: Set Up Database

### Option A: Automated Setup (Recommended)
```bash
cd project
./setup-database.sh
```
Enter your MySQL root password when prompted.

### Option B: Manual Setup
```bash
mysql -u root -p
```
Then in MySQL:
```sql
CREATE DATABASE online_exam_system;
exit;
```

Then run:
```bash
mysql -u root -p online_exam_system < database/schema.sql
```

## Step 2: Configure Database Connection

Edit `src/main/resources/application.properties` and update:
```properties
spring.datasource.password=YOUR_MYSQL_ROOT_PASSWORD
```

Replace `YOUR_MYSQL_ROOT_PASSWORD` with your actual MySQL password.

## Step 3: Build the Project

```bash
cd project
mvn clean install
```

This will download all dependencies and compile the project.

## Step 4: Run the Application

```bash
mvn spring-boot:run
```

Or if you prefer to run the JAR:
```bash
mvn package
java -jar target/online-exam-platform-1.0.0.jar
```

## Step 5: Access the Application

Open your browser and go to:
```
http://localhost:8080
```

## Step 6: Login

### Admin Login:
- **Username:** `admin`
- **Password:** `admin123`

### Student Registration:
- Click "Register" to create a new student account
- Fill in the registration form
- Login with your new credentials

## What You Can Do Now

### As Admin:
1. Create new exams
2. Add questions to exams
3. Set exam schedules (start/end dates)
4. Configure maximum attempts
5. View all student results
6. View analytics

### As Student:
1. View available exams
2. Take exams (with timer)
3. View your results
4. Update your profile

## Troubleshooting

### Port 8080 Already in Use
Edit `src/main/resources/application.properties`:
```properties
server.port=8081
```

### Database Connection Error
- Verify MySQL is running: `ps aux | grep mysql`
- Check your password in `application.properties`
- Ensure database exists: `mysql -u root -p -e "SHOW DATABASES;"`

### Build Errors
- Ensure Java 17+ is installed: `java -version`
- Clean and rebuild: `mvn clean install -U`

## Next Steps

1. Create your first exam as admin
2. Add questions to the exam
3. Register as a student and take the exam
4. View results

Enjoy your Online Exam Platform! 🎓
