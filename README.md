# 🎯 Smart Task Scheduler

A comprehensive task management system built with **Java Spring Boot** that features intelligent automatic prioritization based on due dates, RESTful APIs, and a modern web interface.

## ✨ Features

### 🔄 Intelligent Task Management
- **Automatic Prioritization**: Tasks are automatically reprioritized based on due dates
- **CRUD Operations**: Full Create, Read, Update, Delete functionality for tasks
- **Priority Levels**: 5-level priority system (1=High to 5=Low)
- **Due Date Tracking**: Comprehensive due date management with overdue detection
- **Task Status Management**: Mark tasks as complete/incomplete with timestamps

### 🔧 Technical Features
- **RESTful API**: Comprehensive REST endpoints with OpenAPI documentation
- **Real-time Updates**: Automatic data refresh and live statistics
- **Database Integration**: H2 database with JPA/Hibernate
- **Scheduled Processing**: Configurable automatic reprioritization
- **Error Handling**: Robust error handling with detailed responses
- **Data Validation**: Input validation and sanitization
- **Admin Controls**: Administrative features for system management

### 🎨 User Interface
- **Modern Web UI**: Responsive design with intuitive task management
- **Dashboard**: Real-time statistics and task overview
- **Filtering**: Multiple filter options (pending, completed, overdue, priority)
- **Interactive Forms**: Easy task creation and editing
- **Visual Indicators**: Priority badges, overdue warnings, completion status

## 🚀 Quick Start

### Prerequisites
- **Java 17+** (OpenJDK recommended)
- **Maven 3.6+**
- **Git**

### Installation & Running

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd smart-task-scheduler
   ```

2. **Run the application**
   ```bash
   # Using Maven
   mvn spring-boot:run
   
   # Or build and run JAR
   mvn clean package
   java -jar target/smart-task-scheduler-0.1.0.jar
   ```

3. **Access the application**
   - **Web Interface**: http://localhost:8082/
   - **API Documentation**: http://localhost:8082/swagger-ui.html
   - **Database Console**: http://localhost:8082/h2-console
     - JDBC URL: `jdbc:h2:file:./data/tasks-db`
     - Username: `sa`
     - Password: (empty)

## 🏗️ Architecture

### Project Structure
```
smart-task-scheduler/
├── src/main/java/com/portfolio/taskscheduler/
│   ├── controller/         # REST API controllers
│   │   ├── TaskController.java       # Task CRUD operations
│   │   └── AdminController.java      # Admin and statistics
│   ├── service/           # Business logic layer
│   │   ├── TaskService.java          # Task business logic
│   │   ├── SchedulerService.java     # Auto-prioritization
│   │   └── DataLoader.java           # Sample data initialization
│   ├── model/             # JPA entities
│   │   └── Task.java                 # Task entity
│   ├── repo/              # Data access layer
│   │   └── TaskRepository.java       # Task repository
│   ├── dto/               # Data transfer objects
│   │   ├── TaskDTO.java              # Task response DTO
│   │   └── CreateTaskRequest.java    # Task creation DTO
│   ├── mapper/            # Entity-DTO mapping
│   │   └── TaskMapper.java           # Mapping utilities
│   ├── exception/         # Error handling
│   │   └── GlobalExceptionHandler.java
│   ├── Config.java        # Spring configuration
│   └── TaskSchedulerApplication.java # Main application
├── src/main/resources/
│   ├── application.properties        # Application configuration
│   └── static/
│       └── index.html               # Web interface
└── pom.xml                          # Maven dependencies
```

### Technology Stack
- **Backend**: Spring Boot 3.1.4, Spring Data JPA, Spring Web
- **Database**: H2 (file-based for persistence)
- **Documentation**: OpenAPI 3 (Swagger UI)
- **Frontend**: Vanilla JavaScript with modern CSS
- **Build Tool**: Maven
- **Java Version**: 17+

## 📚 API Documentation

### Main Endpoints

#### Task Management
- `GET /api/tasks` - Get all tasks
- `GET /api/tasks/pending` - Get incomplete tasks (prioritized)
- `GET /api/tasks/overdue` - Get overdue tasks
- `GET /api/tasks/{id}` - Get specific task
- `POST /api/tasks` - Create new task
- `PUT /api/tasks/{id}` - Update task
- `DELETE /api/tasks/{id}` - Delete task
- `PATCH /api/tasks/{id}/complete` - Mark task complete
- `PATCH /api/tasks/{id}/incomplete` - Mark task incomplete

#### Administration
- `GET /api/admin/statistics` - Get task statistics
- `GET /api/admin/health` - System health check
- `POST /api/admin/reprioritize` - Trigger manual reprioritization
- `PATCH /api/admin/reprioritization/{enabled}` - Enable/disable auto-scheduler

### Task Model
```json
{
  "id": 1,
  "title": "Complete project documentation",
  "description": "Write comprehensive docs for the project",
  "dueAt": "2024-12-31T23:59:59",
  "priority": 3,
  "completed": false,
  "createdAt": "2024-01-15T10:00:00",
  "updatedAt": "2024-01-15T10:00:00",
  "completedAt": null
}
```

## 🔄 Automatic Prioritization

The system automatically adjusts task priorities based on due dates:

| Time Until Due | Priority Level | Description |
|----------------|----------------|-------------|
| ≤ 24 hours     | 1 (High)      | Critical - due soon or overdue |
| ≤ 72 hours     | 2 (Med-High)  | Important - due within 3 days |
| ≤ 1 week       | 3 (Medium)    | Normal - due within a week |
| ≤ 2 weeks      | 4 (Med-Low)   | Lower priority |
| > 2 weeks      | 5 (Low)       | Lowest priority |

### Scheduler Configuration
- **Default Interval**: Every 60 seconds (configurable)
- **Enable/Disable**: Via API or configuration
- **Manual Trigger**: Available through admin API

## ⚙️ Configuration

### Application Properties
Key configuration options in `application.properties`:

```properties
# Server Configuration
server.port=8082

# Database
spring.datasource.url=jdbc:h2:file:./data/tasks-db

# Scheduler Settings
task.scheduler.reprioritize.enabled=true
task.scheduler.reprioritize.interval=60000

# Logging
logging.level.com.portfolio.taskscheduler=INFO
```

### Environment Variables
You can override properties using environment variables:
- `SERVER_PORT` - Server port (default: 8082)
- `SCHEDULER_ENABLED` - Enable/disable auto-prioritization
- `SCHEDULER_INTERVAL` - Reprioritization interval in milliseconds

## 🧪 Sample Data

The application automatically loads sample tasks on first startup, including:
- High priority tasks (due soon)
- Medium priority tasks
- Overdue tasks (for demonstration)
- Completed tasks
- Tasks without due dates

## 🔍 Features in Detail

### Task Management
- **Priority System**: 5-level priority with automatic adjustment
- **Due Date Handling**: Full datetime support with timezone handling
- **Completion Tracking**: Automatic timestamp recording
- **Validation**: Comprehensive input validation and error handling

### Web Interface
- **Responsive Design**: Works on desktop and mobile devices
- **Real-time Updates**: Automatic refresh every 30 seconds
- **Interactive Filtering**: Multiple filter options
- **Visual Feedback**: Priority colors, overdue indicators
- **Form Validation**: Client-side and server-side validation

### Administrative Features
- **Statistics Dashboard**: Task counts and system metrics
- **Manual Controls**: Trigger reprioritization manually
- **System Health**: Health check endpoints
- **Configuration Management**: Runtime configuration changes

## 🚀 Deployment

### Development
```bash
# Run in development mode
mvn spring-boot:run

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Production
```bash
# Build production JAR
mvn clean package -Dmaven.test.skip=true

# Run production JAR
java -jar target/smart-task-scheduler-0.1.0.jar

# Run with production profile
java -jar -Dspring.profiles.active=prod target/smart-task-scheduler-0.1.0.jar
```

### Docker (Optional)
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/smart-task-scheduler-0.1.0.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java","-jar","/app.jar"]
```

## 🧪 Testing

### Manual Testing
1. **Create Tasks**: Use the web interface to create various tasks
2. **Test Prioritization**: Create tasks with different due dates
3. **Admin Functions**: Use admin panel to trigger reprioritization
4. **API Testing**: Use Swagger UI for API testing

### API Testing with curl
```bash
# Get all tasks
curl -X GET http://localhost:8082/api/tasks

# Create a task
curl -X POST http://localhost:8082/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Test Task","priority":3}'

# Get statistics
curl -X GET http://localhost:8082/api/admin/statistics
```

