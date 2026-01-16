# Online Examination System

A comprehensive web-based Online Examination System built with Java Spring Boot, MySQL, HTML, CSS, and JavaScript. The system supports two user roles: Students and Admins.

## Features

### Student Features
- User registration and login
- View available exams
- Take exams with timer functionality
- Question and option randomization
- View exam results
- Profile management
- Password reset functionality

### Admin Features
- Create and manage exams
- Add, edit, and delete questions
- Set exam schedules (start/end dates)
- Configure multiple exam attempts
- View student results and analytics
- Export results to PDF/Excel (planned)

## Technology Stack

- **Backend:** Java 17, Spring Boot 3.1.5
- **Frontend:** HTML5, CSS3, JavaScript (ES6+)
- **Database:** MySQL 8.0+
- **Security:** Spring Security with BCrypt password encoding
- **Build Tool:** Maven

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

## Setup Instructions

### 1. Database Setup

1. Start MySQL server
2. Create the database:
   ```sql
   CREATE DATABASE online_exam_system;
   ```
3. Run the schema script:
   ```bash
   mysql -u root -p online_exam_system < database/schema.sql
   ```

### 2. Configuration

Update `src/main/resources/application.properties`:

```properties
# Update database credentials
spring.datasource.username=root
spring.datasource.password=your_password

# Update email configuration (for password reset)
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

### 3. Build and Run

```bash
# Navigate to project directory
cd project

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will be available at: `http://localhost:8080`

## Default Credentials

### Admin
- **Username:** `admin`
- **Password:** `admin123`

### Student
- Register a new account through the registration page

## Project Structure

```
project/
├── src/
│   ├── main/
│   │   ├── java/com/exam/platform/
│   │   │   ├── controller/     # REST Controllers
│   │   │   ├── service/         # Business Logic
│   │   │   ├── repository/      # Data Access Layer
│   │   │   ├── model/           # Entity Models
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── config/          # Configuration Classes
│   │   │   ├── security/        # Security Configuration
│   │   │   ├── exception/       # Exception Handlers
│   │   │   └── util/            # Utility Classes
│   │   └── resources/
│   │       ├── static/          # Frontend Files
│   │       │   ├── css/
│   │       │   ├── js/
│   │       │   └── *.html
│   │       └── application.properties
│   └── test/                    # Test Files
├── database/
│   └── schema.sql              # Database Schema
├── pom.xml                     # Maven Dependencies
└── README.md                   # This File
```

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - User login
- `POST /api/auth/logout` - User logout
- `POST /api/auth/forgot-password` - Request password reset
- `POST /api/auth/reset-password` - Reset password

### User
- `GET /api/user/profile` - Get user profile
- `PUT /api/user/profile` - Update user profile

### Exams (Student)
- `GET /api/exams` - Get available exams
- `GET /api/exams/{id}` - Get exam details
- `GET /api/exams/{id}/questions` - Get exam questions (randomized)
- `GET /api/exams/{id}/attempts` - Get attempt count
- `POST /api/exams/{id}/submit` - Submit exam

### Results
- `GET /api/results` - Get user's results
- `GET /api/results/{id}` - Get result details

### Admin
- `GET /api/admin/exams` - Get all exams
- `POST /api/admin/exams` - Create exam
- `PUT /api/admin/exams/{id}` - Update exam
- `DELETE /api/admin/exams/{id}` - Delete exam
- `GET /api/admin/questions/exam/{examId}` - Get questions by exam
- `POST /api/admin/questions` - Create question
- `PUT /api/admin/questions/{id}` - Update question
- `DELETE /api/admin/questions/{id}` - Delete question
- `GET /api/admin/results` - Get all results
- `GET /api/admin/results/exam/{examId}` - Get results by exam

## Key Features Implementation

### Question Randomization
- Questions are shuffled for each student attempt
- Options (A, B, C, D) are also randomized
- Correct answer mapping is maintained

### Exam Scheduling
- Exams can have start and end dates
- Students can only access exams within the scheduled time
- Countdown timer shows time remaining

### Multiple Attempts
- Admins can set maximum attempts per exam
- System tracks attempt count per student
- Students cannot exceed the maximum attempts

### Timer Functionality
- Countdown timer for exam duration
- Auto-submit when time expires
- Warning alerts at 5 minutes remaining

## Development Notes

- The application uses Spring Security for authentication
- Password encryption uses BCrypt
- Session-based authentication (can be extended to JWT)
- File uploads for profile images and question images are supported
- Email service is configured but requires SMTP setup

## Future Enhancements

- [ ] Email notifications for exam results
- [ ] PDF/Excel export for results
- [ ] Analytics dashboard with charts
- [ ] Question image upload functionality
- [ ] Bulk question import
- [ ] JWT token-based authentication
- [ ] Real-time exam monitoring

## Troubleshooting

### Database Connection Issues
- Verify MySQL is running
- Check database credentials in `application.properties`
- Ensure database `online_exam_system` exists

### Port Already in Use
- Change port in `application.properties`: `server.port=8081`

### Build Errors
- Ensure Java 17+ is installed
- Run `mvn clean install` to rebuild
- Check Maven dependencies are downloaded

## License

This project is created for educational purposes.

## Contact

For issues or questions, please create an issue in the repository.
