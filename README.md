# User Management Service

A Spring Boot microservice for user data management with basic password encoding and integration capabilities for external authentication services.

## Features

### User Data Management
- User registration and profile management
- User search and filtering capabilities
- Account activation/deactivation by administrators
- Password reset functionality with secure workflows

### Security Features
- BCrypt password hashing (independent of Spring Security framework)
- Comprehensive input validation
- Audit logging for all user actions
- Secure password policies and validation

### Integration Capabilities
- RESTful APIs for external authentication services
- Internal service-to-service communication endpoints
- Header-based authorization for service integration
- User credential verification endpoints

### Data Management
- MySQL database with optimized schema
- Flyway database migrations
- Connection pooling with HikariCP
- JPA/Hibernate ORM with query optimization
- Comprehensive error handling and logging

## Technology Stack

### Core Framework
- **Spring Boot 3.2.0** - Main application framework
- **Java 17** - Programming language
- **Maven** - Build and dependency management

### Security
- **BCrypt** - Password hashing algorithm (standalone, no Spring Security)
- **Manual authorization** - Header-based access control

### Database
- **MySQL 8.0** - Primary database
- **Spring Data JPA** - Data access layer
- **Hibernate 6.x** - ORM framework
- **Flyway** - Database migration tool
- **HikariCP** - Connection pooling

### Documentation & Testing
- **SpringDoc OpenAPI 3** - API documentation (Swagger)
- **SLF4J + Logback** - Logging framework
- **Spring Boot Actuator** - Production monitoring

### Development Tools
- **Lombok** - Reduce boilerplate code
- **Spring Boot DevTools** - Development utilities

## Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.8+
- MySQL 8.0
- IDE (IntelliJ IDEA, Eclipse, VS Code)

### Database Setup
```sql
CREATE DATABASE user_management_db;
CREATE USER 'userservice'@'localhost' IDENTIFIED BY 'password123';
GRANT ALL PRIVILEGES ON user_management_db.* TO 'userservice'@'localhost';
FLUSH PRIVILEGES;
```

### Environment Variables
Create a `.env` file or set the following environment variables:

```env
# Database Configuration
DB_HOST=localhost
DB_PORT=3306
DB_NAME=user_management_db
DB_USERNAME=userservice
DB_PASSWORD=password123

# Email Configuration (for password reset)
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_USERNAME=your-email@gmail.com
SMTP_PASSWORD=your-app-password
```

### Running the Application

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd user-management-service
   ```

2. **Install dependencies**:
   ```bash
   mvn clean install
   ```

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

The application will start on `http://localhost:8080`

### API Documentation
Once the application is running, you can access:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs

## API Endpoints

### Public Endpoints
```
POST /api/users/register              # User registration
POST /api/users/password-reset/request  # Password reset request
POST /api/users/password-reset/confirm  # Password reset confirmation
```

### User Management Endpoints (Require X-User-ID header)
```
GET    /api/users/profile             # Get current user profile
GET    /api/users/profile/{id}        # Get user profile by ID
PUT    /api/users/profile/{id}        # Update user profile
PUT    /api/users/{id}/password       # Change password
DELETE /api/users/{id}                # Delete user account
```

### Admin Endpoints (Require X-User-Roles: ADMIN header)
```
GET    /api/users                     # List all users
GET    /api/users/search              # Search users
PUT    /api/users/{id}/activate       # Activate user account
PUT    /api/users/{id}/deactivate     # Deactivate user account
```

### Internal Service Endpoints
```
GET    /internal/users/by-username/{username}    # Get user by username
GET    /internal/users/by-email/{email}          # Get user by email
GET    /internal/users/{id}/credentials          # Get user credentials
GET    /internal/users/validate-user/{usernameOrEmail} # Validate user exists
PUT    /internal/users/{id}/last-login           # Update last login
PUT    /internal/users/{id}/email-verified       # Mark email verified
PUT    /internal/users/{id}/failed-login-attempts # Update failed attempts
```

### Health Check
```
GET    /actuator/health         # Application health status
GET    /actuator/info          # Application information
```

## Database Schema

### Users Table
- Primary user information and authentication data
- Relationships with roles and audit logs
- Optimized indexes for performance

### Roles Table
- Role definitions (USER, ADMIN, MODERATOR)
- Role-based access control implementation

### Audit Logs Table
- Comprehensive audit trail
- User action tracking and compliance

## Authorization Model

This service is designed to integrate with external authentication services and uses a header-based authorization model:

### Authorization Headers
- **X-User-ID**: Current user ID (for user identification)
- **X-User-Roles**: Comma-separated user roles (for authorization)

### Access Levels
- **PUBLIC**: Registration, password reset
- **USER**: Profile management (requires X-User-ID header)
- **ADMIN**: User management (requires X-User-Roles: ADMIN header)
- **INTERNAL**: Service-to-service communication

### Integration Pattern
1. External auth service authenticates users
2. Auth service passes user context via headers
3. This service validates headers and processes requests
4. Internal endpoints provide user data to other services

## Configuration

### Application Properties
Key configuration options in `application.yml`:

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/user_management_db
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
```

## Development

### Project Structure
```
src/
├── main/java/com/userservice/
│   ├── config/          # Configuration classes
│   ├── controller/      # REST controllers
│   ├── dto/            # Data Transfer Objects
│   ├── entity/         # JPA entities
│   ├── exception/      # Custom exceptions
│   ├── repository/     # Data repositories
│   └── service/        # Business logic
└── resources/
    ├── db/migration/   # Flyway migrations
    └── application.yml # Configuration
```

### Code Quality
- Follow Spring Boot best practices
- Comprehensive input validation
- Proper exception handling
- Detailed logging and monitoring

### Testing
```bash
# Run all tests
mvn test

# Run with coverage
mvn test jacoco:report
```

## Deployment

### Docker Support
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/user-management-service-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Production Checklist
- [ ] Configure production database
- [ ] Set environment-specific properties
- [ ] Enable SSL/TLS encryption
- [ ] Configure monitoring and logging
- [ ] Set up backup strategies
- [ ] Implement CI/CD pipeline

## Service Integration

### External Authentication Service Integration
This service is designed to work with external authentication services:

1. **User Registration**: Public endpoint for new user creation
2. **Credential Verification**: Internal endpoints for auth service integration
3. **User Data Access**: Header-based authorization for user operations
4. **Admin Operations**: Role-based access for administrative functions

### Sample Integration Flow
```
1. User registers → POST /api/users/register
2. Auth service validates credentials → GET /internal/users/{id}/credentials
3. User operations → Headers: X-User-ID, X-User-Roles
4. Admin operations → Header: X-User-Roles: ADMIN
```

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the documentation wiki

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.