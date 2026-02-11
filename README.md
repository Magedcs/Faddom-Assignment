# AWS Performance Monitor

A web-based application to monitor AWS EC2 instance performance using CloudWatch metrics.

## Overview

This application provides a backend server and web UI to:
- Extract performance information for AWS instances
- Display CPU usage over time with interactive charts
- Protect instances from accidental termination
- Query performance data by IP address, time period, and sample interval

## Architecture

### Backend (Spring Boot)
- **Technology**: Java 17, Spring Boot 3.2.0, AWS SDK 2.21.29
- **Features**:
  - REST API endpoints for performance data
  - AWS CloudWatch integration for CPU metrics
  - EC2 service integration for instance management
  - Instance protection functionality

### Frontend (Web UI)
- **Technology**: HTML5, Bootstrap 5, Chart.js
- **Features**:
  - Interactive form for performance queries
  - Real-time chart visualization
  - Status and instance information display
  - Responsive design

## Project Structure

```
Faddom_Assignment/
├── backend/
│   ├── pom.xml                                    # Maven dependencies
│   └── src/
│       └── main/
│           ├── java/com/faddom/performance/
│           │   ├── PerformanceMonitorApplication.java  # Main application
│           │   ├── config/
│           │   │   └── AwsConfig.java            # AWS configuration
│           │   ├── controller/
│           │   │   ├── PerformanceController.java # REST API
│           │   │   └── WebController.java       # Web pages
│           │   ├── dto/
│           │   │   ├── PerformanceRequest.java  # Request DTO
│           │   │   └── PerformanceResponse.java # Response DTO
│           │   └── service/
│           │       ├── CloudWatchService.java   # CloudWatch integration
│           │       └── EC2Service.java          # EC2 integration
│           └── resources/
│               ├── application.properties        # Configuration
│               ├── static/js/performance.js      # Frontend JavaScript
│               └── templates/index.html          # Main web page
└── README.md
```

## Configuration

### AWS Credentials

Update `backend/src/main/resources/application.properties` with your AWS credentials:

```properties
aws.access.key=YOUR_ACCESS_KEY
aws.secret.key=YOUR_SECRET_KEY
aws.region=us-east-1
```

### Instance Protection

Instance protection is enabled by default. Set the following property to disable:

```properties
aws.instance.protection.enabled=false
```

## API Endpoints

### Performance Data
- **POST** `/api/performance/cpu` - Get CPU utilization data
- **GET** `/api/performance/instance/{ipAddress}` - Get instance details
- **POST** `/api/performance/instance/{instanceId}/protect` - Enable instance protection
- **DELETE** `/api/performance/instance/{instanceId}/protect` - Disable instance protection

### Web Interface
- **GET** `/` - Main web interface

## Usage

1. **Start the Application**:
   ```bash
   cd backend
   mvn spring-boot:run
   ```

2. **Access the Web UI**:
   Open http://localhost:8080 in your browser

3. **Query Performance Data**:
   - Enter the instance IP address (default: 172.31.88.161)
   - Select time period and sample interval
   - Choose whether to enable instance protection
   - Click "Get Performance Data"

4. **View Results**:
   - Status and instance information
   - Interactive CPU utilization chart
   - Instance protection status

## Features

### Instance Protection
- **Important**: Prevents accidental instance termination
- **Enabled by default** for safety
- **Configurable** via application properties
- **Manual control** via API endpoints

### Performance Monitoring
- **Real-time CPU utilization** data from CloudWatch
- **Flexible time periods**: 1 hour to 7 days
- **Configurable intervals**: 1 minute to 1 hour
- **Interactive charts** with Chart.js

### Error Handling
- **Comprehensive error messages** for troubleshooting
- **Network error handling** in frontend
- **Graceful fallbacks** for missing data

## Dependencies

### Backend
- Spring Boot Starter Web
- Spring Boot Starter Thymeleaf
- AWS SDK for CloudWatch
- AWS SDK for EC2
- AWS SDK for STS
- Jackson for JSON processing

### Frontend
- Bootstrap 5 for UI components
- Chart.js for data visualization
- Vanilla JavaScript for interactions

## Security Notes

- **Never commit AWS credentials** to version control
- **Use environment variables** for production deployments
- **Instance protection** is enabled by default to prevent accidental termination
- **CORS is enabled** for development (restrict in production)

## Testing

The application includes test endpoints and can be tested with:
- The provided test environment credentials
- Your own AWS instances
- Unit tests for service classes

## Future Enhancements

- Additional metrics (Memory, Disk I/O, Network)
- Historical data comparison
- Alerting and notifications
- Multi-instance monitoring
- Authentication and authorization
- Docker containerization
