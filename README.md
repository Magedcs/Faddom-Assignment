# AWS Performance Monitor

A web-based application to monitor AWS EC2 instance performance using CloudWatch metrics.

## Overview

This application provides a backend server and web UI to:
- Extract performance information for AWS instances
- Display CPU usage over time with interactive charts
- Query performance data by IP address, time period, and sample interval

## Architecture

### Backend (Spring Boot)
- **Technology**: Java 17, Spring Boot 3.2.0, AWS SDK 2.21.29
- **Features**:
  - REST API endpoints for performance data
  - AWS CloudWatch integration for CPU metrics
  - EC2 service integration for instance management

### Frontend (Web UI)
- **Technology**: HTML5, Bootstrap 5, Chart.js
- **Features**:
  - Interactive form for performance queries
  - Real-time chart visualization
  - Status and instance information display
  - Responsive design