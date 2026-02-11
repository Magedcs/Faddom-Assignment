#!/bin/bash

# AWS Performance Monitor - Startup Script

echo "=== AWS Performance Monitor Startup ==="
echo ""

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed or not in PATH"
    echo "Please install Java 17 or higher"
    exit 1
fi

echo "Java version:"
java -version
echo ""

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "Maven not found. Installing Maven..."
    
    # Download Maven if not present
    if [ ! -d "apache-maven-3.9.4" ]; then
        echo "Downloading Apache Maven..."
        curl -O https://archive.apache.org/dist/maven/maven-3/3.9.4/binaries/apache-maven-3.9.4-bin.tar.gz
        tar -xzf apache-maven-3.9.4-bin.tar.gz
        rm apache-maven-3.9.4-bin.tar.gz
    fi
    
    export MAVEN_HOME="$(pwd)/apache-maven-3.9.4"
    export PATH="$MAVEN_HOME/bin:$PATH"
    
    if ! command -v mvn &> /dev/null; then
        echo "Error: Failed to setup Maven"
        exit 1
    fi
fi

echo "Maven version:"
mvn -version
echo ""

# Navigate to backend directory
cd backend

echo "Compiling the application..."
mvn clean compile

if [ $? -ne 0 ]; then
    echo "Error: Compilation failed"
    exit 1
fi

echo ""
echo "Starting the application..."
echo "The web interface will be available at: http://localhost:8080"
echo "Press Ctrl+C to stop the application"
echo ""

# Start the Spring Boot application
mvn spring-boot:run
