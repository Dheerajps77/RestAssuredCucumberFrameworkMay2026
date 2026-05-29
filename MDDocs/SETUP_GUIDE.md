# Setup & Installation Guide

> **Complete Setup Instructions for REST Assured Cucumber Framework**
> Last Updated: May 3, 2026

---

## 📋 Table of Contents

1. [System Requirements](#system-requirements)
2. [Installation Steps](#installation-steps)
3. [Verification](#verification)
4. [IDE Configuration](#ide-configuration)
5. [Troubleshooting](#troubleshooting)

---

## 🖥️ System Requirements

| Component | Version | Notes |
|-----------|---------|-------|
| **Operating System** | Windows 10+ / Mac / Linux | Any modern OS |
| **Java JDK** | 17 or higher | Required for compilation |
| **Maven** | 3.9+ | Build and dependency management |
| **Git** | 2.40+ | Version control |
| **IDE** | IntelliJ IDEA / Eclipse | Optional, but recommended |
| **RAM** | 4GB minimum | 8GB recommended |
| **Disk Space** | 2GB | For Maven dependencies |

---

## 🔧 Installation Steps

### Step 1: Install Java JDK 17

#### Windows

1. Download Java JDK 17 from [Oracle](https://www.oracle.com/java/technologies/downloads/)
   - Click "Download" for Windows x64
   
2. Run the installer and follow the setup wizard
   - Accept the license agreement
   - Choose installation directory (e.g., `C:\Program Files\Java\jdk-17`)
   - Click "Next" through the installation

3. Set Java Environment Variables:
   ```powershell
   # Open Environment Variables
   # Windows Key + Pause → Advanced System Settings → Environment Variables
   
   # Create new system variable:
   # Variable name: JAVA_HOME
   # Variable value: C:\Program Files\Java\jdk-17
   ```

4. Verify installation:
   ```powershell
   java -version
   # Output should show: openjdk version "17.x.x"
   ```

#### macOS

```bash
# Using Homebrew
brew install openjdk@17

# Set JAVA_HOME
echo 'export JAVA_HOME=$(/usr/libexec/java_home -v 17)' >> ~/.zshrc
source ~/.zshrc

# Verify
java -version
```

#### Linux (Ubuntu)

```bash
sudo apt update
sudo apt install openjdk-17-jdk

# Verify
java -version
```

---

### Step 2: Install Maven

#### Windows

1. Download Maven from [maven.apache.org](https://maven.apache.org/download.cgi)
   - Download "Binary zip archive" (not source)

2. Extract to a directory (e.g., `C:\apache-maven-3.9.6`)
   - Extract the downloaded `.zip` file

3. Set Maven Environment Variables:
   ```powershell
   # Add new system variable:
   # Variable name: MAVEN_HOME
   # Variable value: C:\apache-maven-3.9.6
   
   # Edit PATH variable and add:
   # %MAVEN_HOME%\bin
   ```

4. Verify installation:
   ```powershell
   mvn -version
   # Output should show: Apache Maven 3.9.x
   ```

#### macOS

```bash
# Using Homebrew
brew install maven

# Verify
mvn -version
```

#### Linux (Ubuntu)

```bash
sudo apt install maven

# Verify
mvn -version
```

---

### Step 3: Install Git

#### Windows

1. Download Git from [git-scm.com](https://git-scm.com/download/win)
2. Run the installer and click "Next" through the setup
3. Use default options (Git Bash will be installed)

Verify:
```powershell
git --version
# Output should show: git version 2.x.x
```

#### macOS

```bash
brew install git
git --version
```

#### Linux (Ubuntu)

```bash
sudo apt install git
git --version
```

---

### Step 4: Install IDE (Optional but Recommended)

#### IntelliJ IDEA (Recommended)

1. Download from [jetbrains.com/idea](https://www.jetbrains.com/idea/download/)
2. Install Community Edition (free) or Ultimate (paid)
3. Follow the installation wizard
4. On first launch:
   - Select "Open" and choose the framework project folder
   - IntelliJ will auto-detect Maven and import dependencies

#### Eclipse

1. Download from [eclipse.org](https://www.eclipse.org/downloads/)
2. Install Eclipse IDE for Enterprise Java Developers
3. On first launch:
   - File → Open Projects from File System
   - Choose the framework root folder

---

### Step 5: Clone the Repository

```powershell
# Navigate to your projects directory
cd C:\Users\YourUsername\Projects

# Clone the repository
git clone https://github.com/Dheerajps77/RestAssuredCucumberFrameworkMay2026.git

# Navigate to project directory
cd RestAssuredCucumberFrameworkMay2026
```

---

### Step 6: Download Dependencies

```powershell
# Download all Maven dependencies
mvn clean install

# OR skip tests on first run (faster)
mvn clean install -DskipTests
```

**⏱️ Expected time: 5-15 minutes (first time only)**

---

## ✅ Verification

### 1. Check All Tools Are Installed

```powershell
# Check Java
java -version
# Should output: openjdk version "17.x.x"

# Check Maven
mvn -version
# Should output: Apache Maven 3.9.x

# Check Git
git --version
# Should output: git version 2.x.x
```

### 2. Run First Test

```powershell
cd RestAssuredCucumberFrameworkMay2026

# Run smoke tests
mvn clean test -Dcucumber.filter.tags="@smoke"
```

**Expected Result:** Tests should execute and complete with a summary

### 3. View Reports

```powershell
# Open ExtentReport
start reports/extent-reports/ExtentReport_*.html

# OR generate Allure report
mvn allure:report
allure serve target/allure-results
```

---

## 🔨 IDE Configuration

### IntelliJ IDEA Setup

1. **Open Project**
   - File → Open → Select project folder
   - Select "This Window"

2. **Configure JDK**
   - File → Project Structure → Project
   - Set Project SDK: JDK 17
   - Click Apply

3. **Enable Cucumber Plugin**
   - File → Settings → Plugins
   - Search "Cucumber for Java"
   - Click Install and Restart

4. **Maven Integration**
   - Right-click `pom.xml` → Maven → Reload project
   - IntelliJ auto-detects and imports all dependencies

5. **Run Tests from IDE**
   - Right-click test class → Run 'TestClassName'
   - OR right-click `.feature` file → Run

### Eclipse Setup

1. **Import Project**
   - File → Import → Existing Maven Projects
   - Browse to project folder
   - Click Finish

2. **Configure JDK**
   - Right-click Project → Properties
   - Java Build Path → Libraries tab
   - Edit JRE System Library → Select JDK 17

3. **Maven Nature**
   - Right-click Project → Configure → Convert to Maven Project (if needed)

4. **Run Tests**
   - Right-click test class → Run As → TestNG Test
   - OR use Maven via Run → Run Configurations → Maven Build

---

## 🔧 Environment Configuration

### Configure API Endpoints

Edit configuration files in `src/test/resources/config/`:

#### QA Environment (`qa.properties`)
```properties
base.uri=https://qa-api.example.com
request.timeout=30000
logging.enabled=true
```

#### UAT Environment (`uat.properties`)
```properties
base.uri=https://uat-api.example.com
request.timeout=45000
logging.enabled=true
```

#### PROD Environment (`prod.properties`)
```properties
base.uri=https://api.example.com
request.timeout=60000
logging.enabled=false
```

### Update for Your API

Replace the endpoints with your actual API URLs:

```powershell
# Example: For local testing
base.uri=http://localhost:8080

# Example: For staging server
base.uri=https://staging-api.yourcompany.com
```

---

## 🐳 Docker Setup (Optional)

### Install Docker

1. Download from [docker.com](https://www.docker.com/products/docker-desktop)
2. Install Docker Desktop
3. Verify:
   ```powershell
   docker --version
   ```

### Run Tests in Docker

```powershell
# Build Docker image
docker build -t restassured-framework:latest .

# Run tests
docker run --rm -v $(pwd)/reports:/app/reports restassured-framework:latest

# OR use Docker Compose
docker-compose up api-tests
```

---

## 🔄 Maven Repository Configuration (Optional)

If you need to use a private Maven repository (like Nexus or Artifactory):

Edit `C:\Users\YourUsername\.m2\settings.xml`:

```xml
<settings>
    <servers>
        <server>
            <id>your-repo</id>
            <username>your-username</username>
            <password>your-password</password>
        </server>
    </servers>
    
    <profiles>
        <profile>
            <id>your-repo</id>
            <repositories>
                <repository>
                    <id>your-repo</id>
                    <url>https://your-nexus.com/repository/releases</url>
                </repository>
            </repositories>
        </profile>
    </profiles>
    
    <activeProfiles>
        <activeProfile>your-repo</activeProfile>
    </activeProfiles>
</settings>
```

---

## 🆘 Troubleshooting

### ❌ Error: "java: command not found"

**Solution:**
```powershell
# Verify Java is installed
java -version

# If not found, reinstall Java and ensure JAVA_HOME is set
echo $JAVA_HOME  # Should output path to Java installation
```

### ❌ Error: "mvn: command not found"

**Solution:**
```powershell
# Verify Maven is installed
mvn -version

# If not found, ensure M2_HOME is set correctly
echo $MAVEN_HOME
```

### ❌ Error: "Cannot find 'C:\Users\...' directory"

**Solution:** Use forward slashes or escape backslashes in paths:
```powershell
# Instead of:
C:\Users\YourName\Projects\RestAssuredCucumberFrameworkMay2026

# Use:
C:/Users/YourName/Projects/RestAssuredCucumberFrameworkMay2026
```

### ❌ Error: "Tests fail with HTTP errors"

**Solution:** Check your API configuration:
```powershell
# Edit the appropriate config file
# src/test/resources/config/qa.properties
# src/test/resources/config/uat.properties
# src/test/resources/config/prod.properties

# Verify endpoints are correct and servers are running
```

### ❌ Error: "OutOfMemory during test execution"

**Solution:** Increase Maven heap size:
```powershell
$env:MAVEN_OPTS="-Xmx2048m"
mvn clean test
```

Or permanently set in environment variables:
```
MAVEN_OPTS=-Xmx2048m
```

### ❌ Error: "Port already in use" (if running API locally)

**Solution:**
```powershell
# Find process using port (e.g., 8080)
netstat -ano | findstr :8080

# Kill the process
taskkill /PID <PID> /F
```

---

## 🚀 Quick Start After Setup

```powershell
# 1. Navigate to project
cd C:\Path\To\RestAssuredCucumberFrameworkMay2026

# 2. Update configurations if needed
# Edit: src/test/resources/config/qa.properties

# 3. Download dependencies (first time only)
mvn clean install -DskipTests

# 4. Run tests
mvn clean test -Dcucumber.filter.tags="@smoke" -Denv=QA

# 5. View reports
start reports/extent-reports/ExtentReport_*.html
```

---

## 📞 Getting Help

- **Installation Issues:** Check prerequisites and reinstall tools
- **Test Failures:** Check API endpoints in config files
- **Dependency Issues:** Run `mvn clean install` again
- **IDE Issues:** Invalidate cache and restart IDE

---

## ✅ Setup Checklist

- [ ] Java JDK 17 installed and JAVA_HOME set
- [ ] Maven 3.9+ installed and MAVEN_HOME set
- [ ] Git installed
- [ ] Repository cloned to local machine
- [ ] `mvn clean install` completed successfully
- [ ] Smoke tests pass: `mvn clean test -Dcucumber.filter.tags="@smoke"`
- [ ] Reports generated in `reports/` folder
- [ ] IDE configured (optional)
- [ ] API endpoints updated in config files
- [ ] Ready to write tests!

---

**Setup complete! You're ready to start testing. 🎉**

For questions, refer to [EMPLOYEE_QUICKSTART.md](../EMPLOYEE_QUICKSTART.md)


