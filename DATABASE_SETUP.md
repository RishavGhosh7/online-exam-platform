# Database Setup Instructions

## Quick Setup (Automated)

Run the setup script:

```bash
cd project
./setup-database.sh
```

The script will:
1. Prompt you for your MySQL root password
2. Create the `online_exam_system` database
3. Create all tables and indexes
4. Insert the default admin user

## Manual Setup

If you prefer to set up manually:

### Step 1: Connect to MySQL

```bash
mysql -u root -p
```

### Step 2: Create Database

```sql
CREATE DATABASE online_exam_system;
```

### Step 3: Run Schema Script

Exit MySQL and run:

```bash
mysql -u root -p online_exam_system < database/schema.sql
```

Or from within MySQL:

```sql
USE online_exam_system;
SOURCE database/schema.sql;
```

## Verify Setup

To verify the database was created correctly:

```bash
mysql -u root -p -e "USE online_exam_system; SHOW TABLES;"
```

You should see:
- users
- exams
- questions
- exam_attempts
- results

## Default Admin Account

After setup, you can login with:
- **Username:** `admin`
- **Password:** `admin123`

## Update Application Properties

Make sure your `src/main/resources/application.properties` has the correct database credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/online_exam_system?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

Replace `YOUR_MYSQL_PASSWORD` with your actual MySQL root password.

## Troubleshooting

### Error: Access Denied
- Make sure you're using the correct MySQL root password
- If you don't have root access, create a new MySQL user:
  ```sql
  CREATE USER 'examuser'@'localhost' IDENTIFIED BY 'password';
  GRANT ALL PRIVILEGES ON online_exam_system.* TO 'examuser'@'localhost';
  FLUSH PRIVILEGES;
  ```
  Then update `application.properties` with these credentials.

### Error: Database Already Exists
- The script uses `CREATE DATABASE IF NOT EXISTS`, so it's safe to run multiple times
- If you want to start fresh, drop the database first:
  ```sql
  DROP DATABASE IF EXISTS online_exam_system;
  ```

### Error: Table Already Exists
- The schema uses `CREATE TABLE IF NOT EXISTS`, so it's safe to run multiple times
- If you need to reset, drop the database and recreate it
