# CI/CD Pipeline Configuration Guide

> **Jenkins & GitHub Actions Setup & Management**
> Last Updated: May 3, 2026
> Project: REST Assured Cucumber Framework

---

## 📋 Table of Contents

1. [Overview](#overview)
2. [Jenkins Setup](#jenkins-setup)
3. [GitHub Actions Setup](#github-actions-setup)
4. [Pipeline Execution](#pipeline-execution)
5. [Monitoring & Troubleshooting](#monitoring--troubleshooting)

---

## 🔍 Overview

This project includes two CI/CD pipeline configurations:

| Pipeline | File | Trigger | Best For |
|----------|------|---------|----------|
| **Jenkins** | `Jenkinsfile` | Manual + Webhook | Enterprise, Self-hosted |
| **GitHub Actions** | `.github/workflows/api-tests.yml` | Push, PR, Manual | GitHub-hosted, Cloud |

---

## 🔨 Jenkins Setup

### Prerequisites

- Jenkins server running (version 2.346+)
- Java 17+ installed on Jenkins
- Maven installed on Jenkins
- Git plugin installed
- TestNG plugin installed (optional)
- Allure plugin installed (optional)

### Step 1: Create Jenkins Job

1. **Open Jenkins Dashboard**
   - Go to `http://your-jenkins-server:8080`
   - Click "New Item"

2. **Configure Job**
   - Enter job name: `RestAssured-API-Tests`
   - Select "Pipeline"
   - Click "OK"

3. **Configure Pipeline Source**
   - Under "Pipeline" section:
   - Definition: `Pipeline script from SCM`
   - SCM: `Git`
   - Repository URL: `https://github.com/Dheerajps77/RestAssuredCucumberFrameworkMay2026.git`
   - Branch: `*/main`
   - Script Path: `Jenkinsfile`
   - Click "Save"

### Step 2: Configure Build Parameters

1. Go to Job → Configure
2. Check "This project is parameterized"
3. Add Parameters:

   ```
   Choice Parameter:
   Name: ENVIRONMENT
   Choices: QA
              UAT
              PROD
   Default: QA
   Description: Target environment
   
   String Parameter:
   Name: TAGS
   Default: 
   Description: Cucumber tags (e.g. @smoke)
   
   String Parameter:
   Name: THREAD_COUNT
   Default: 4
   Description: Parallel thread count
   ```

4. Click "Save"

### Step 3: Configure Credentials

1. Manage Jenkins → Manage Credentials
2. Add credentials for:
   - Git repository (SSH key or username/password)
   - Docker registry (if using Docker builds)
   - API authentication (if needed)

### Step 4: Set Up Webhooks (Optional)

For automatic triggers on repository push:

1. **GitHub:**
   - Repository → Settings → Webhooks
   - Add Webhook:
     - Payload URL: `http://your-jenkins-server:8080/github-webhook/`
     - Content type: `application/json`
     - Events: Push events
     - Click "Add webhook"

2. **Jenkins:**
   - Job → Configure → Build Triggers
   - Check "GitHub hook trigger for GITScm polling"
   - Click "Save"

### Step 5: Run Pipeline

1. Click "Build with Parameters"
2. Select environment and tags
3. Click "Build"
4. Monitor execution in real-time

### Jenkins Pipeline File Reference

```groovy
// Jenkinsfile - Key Sections

pipeline {
    agent any
    
    // Tool versions
    tools {
        maven 'Maven-3.9'
        jdk   'JDK-17'
    }
    
    // Build parameters
    parameters {
        choice(name: 'ENVIRONMENT', choices: ['QA', 'UAT', 'PROD'])
        string(name: 'TAGS', defaultValue: '')
        string(name: 'THREAD_COUNT', defaultValue: '4')
    }
    
    // Pipeline stages
    stages {
        stage('Checkout')       // Get code from Git
        stage('Compile')        // Compile code
        stage('Run Tests')       // Run tests (parallel)
    }
    
    // Post-build actions
    post {
        always {
            // Archive artifacts
            // Publish reports
        }
    }
}
```

### Access Jenkins Reports

After build completes:

1. **ExtentReport**
   - Artifacts → `reports/extent-reports/*.html`

2. **Allure Report**
   - Allure Report link (if Allure plugin installed)

3. **Build Log**
   - Console Output shows full execution logs

---

## 🐙 GitHub Actions Setup

### Prerequisites

- GitHub repository with `.github/workflows/api-tests.yml`
- JDK 17+ runtime available in GitHub Actions

### Step 1: Verify Workflow File

File: `.github/workflows/api-tests.yml`

```yaml
name: API Test Suite

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]
  workflow_dispatch:  # Allow manual trigger
    inputs:
      environment:
        description: "Target environment"
        required: true
        default: "QA"
      tags:
        description: "Cucumber tags"
        required: false

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      # Build steps...
  
  test:
    runs-on: ubuntu-latest
    needs: build
    steps:
      # Test steps...
  
  report:
    runs-on: ubuntu-latest
    steps:
      # Report generation...
```

### Step 2: Enable GitHub Actions

1. Repository → Settings → Actions
2. Ensure "Actions" is enabled
3. Grant necessary permissions to workflows

### Step 3: Run Workflow

#### Automatic Trigger (on push)
- Push to `main` or `develop` branch
- Workflow starts automatically

#### Manual Trigger
1. Go to Repository → Actions
2. Select "API Test Suite" workflow
3. Click "Run workflow"
4. Select environment and tags
5. Click "Run workflow"

### Step 4: Monitor Execution

1. Go to Repository → Actions
2. Click on the workflow run
3. View real-time logs for each job
4. Download artifacts after completion

### Step 5: Access Reports

1. Click on workflow run
2. Click "Artifacts" section
3. Download report files:
   - `test-reports-testng`
   - `test-reports-cucumber`
   - `allure-results-*`

---

## 🚀 Pipeline Execution

### Manual Test Run in Jenkins

```groovy
// Example: Run smoke tests
ENVIRONMENT: QA
TAGS: @smoke
THREAD_COUNT: 8
```

### Manual Test Run in GitHub Actions

```yaml
Environment: QA
Tags: @smoke
Thread Count: 8
```

### Common Execution Scenarios

#### 1. Smoke Tests on Every Development Commit
```groovy
// Jenkins
- Trigger: GitHub webhook on push to develop
- Parameters: ENVIRONMENT=QA, TAGS=@smoke, THREAD_COUNT=4
- Frequency: On every commit
```

#### 2. Regression Tests on Pull Requests
```yaml
# GitHub Actions
on:
  pull_request:
    branches: [ main ]

# Runs: @regression tests on PR creation
```

#### 3. Full Suite on Release
```groovy
// Jenkins manual trigger
- ENVIRONMENT=PROD
- TAGS= (all tests)
- THREAD_COUNT=16
```

#### 4. Nightly Builds
```groovy
// Jenkins cron schedule (every night at 2 AM)
triggers {
    cron('0 2 * * *')  // 2 AM daily
    parameters {
        choice(name: 'ENVIRONMENT', choices: ['QA', 'UAT'])
        string(name: 'TAGS', defaultValue: '@regression')
    }
}
```

---

## 📊 Monitoring & Troubleshooting

### Jenkins Monitoring

1. **Dashboard**
   - Job status: Green (passed), Red (failed), Blue (running)
   - Last build result visible at a glance

2. **Detailed View**
   - Job → Build History
   - Select build number to view details
   - Console Output shows detailed logs

3. **Trend Analysis**
   - Job → Trends (if plugins installed)
   - View test pass/fail trends over time

### GitHub Actions Monitoring

1. **Workflow Status**
   - Repository → Actions → Workflow status with checkmark/X
   - Summary shows passed/failed jobs

2. **Job Details**
   - Click on workflow run
   - View individual job statuses
   - Expand step logs for debugging

3. **Artifact History**
   - Actions → Select workflow
   - View all past runs and artifacts

### Common Issues & Solutions

#### ❌ Pipeline Fails: "Command not found: mvn"

**Solution:**
- Jenkins: Ensure Maven is installed on agent
- GitHub: Maven is pre-installed; check `$JAVA_HOME`

#### ❌ Tests Timeout

**Solution:**
```groovy
// Increase timeout in Jenkinsfile
timeout(time: 30, unit: 'MINUTES') {
    sh 'mvn clean test ...'
}
```

#### ❌ Reports Not Archived

**Solution:**
```groovy
// Ensure reports directory exists
post {
    always {
        archiveArtifacts artifacts: 'reports/**', allowEmptyArchive: false
    }
}
```

#### ❌ Credentials Error

**Solution:**
1. Verify credentials are added to Jenkins
2. Use credential ID in Jenkinsfile: `credentialsId: 'github-creds'`
3. For GitHub Actions, use secrets: `secrets.GITHUB_TOKEN`

---

## 🔒 Security Best Practices

### Secrets Management

#### Jenkins
```groovy
// Use credentials plugin
withCredentials([
    string(credentialsId: 'api-token', variable: 'API_TOKEN'),
    usernamePassword(credentialsId: 'db-creds', 
                     usernameVariable: 'DB_USER',
                     passwordVariable: 'DB_PASS')
]) {
    sh 'mvn test -Dapi.token=$API_TOKEN'
}
```

#### GitHub Actions
```yaml
jobs:
  test:
    runs-on: ubuntu-latest
    env:
      API_TOKEN: ${{ secrets.API_TOKEN }}
      DB_USER: ${{ secrets.DB_USER }}
    steps:
      - run: mvn test
```

### Repository Protection

1. **Branch Protection Rules**
   - Repository → Settings → Branches
   - Require status checks to pass before merging
   - Require PR reviews
   - Dismiss stale PR approvals

2. **Secret Scanning**
   - Repository → Settings → Security → Secret scanning
   - Enable to detect accidentally committed secrets

---

## 📈 Performance Optimization

### Parallel Execution

```groovy
// Jenkins: Parallel stages
stages {
    stage('Tests') {
        parallel {
            stage('TestNG') {
                steps {
                    sh 'mvn test -Dtest=com.automation.tests.*'
                }
            }
            stage('Cucumber') {
                steps {
                    sh 'mvn test -Dtest=CucumberTestRunner'
                }
            }
        }
    }
}
```

### Caching Dependencies

```yaml
# GitHub Actions: Cache Maven dependencies
- uses: actions/cache@v3
  with:
    path: ~/.m2/repository
    key: ${{ runner.os }}-maven-${{ hashFiles('**/pom.xml') }}
    restore-keys: |
      ${{ runner.os }}-maven-
```

### Thread Count Optimization

```groovy
// Increase threads for faster execution
THREAD_COUNT: 16  // Based on available CPU cores
```

---

## 📝 Pipeline Maintenance

### Regular Tasks

- **Weekly:** Review failed builds and update tests
- **Monthly:** Review pipeline performance metrics
- **Quarterly:** Update dependencies and tools

### Cleanup

```groovy
// Delete old builds (keep last 30)
job {
    buildDiscarder(logRotator(
        daysToKeepStr: '30',
        numToKeepStr: '50',
        artifactDaysToKeepStr: '7'
    ))
}
```

---

## 📚 Additional Resources

- [Jenkins Documentation](https://www.jenkins.io/doc/)
- [GitHub Actions Documentation](https://docs.github.com/en/actions)
- [Pipeline Best Practices](https://www.jenkins.io/solutions/pipeline/)

---

**Pipeline setup complete! Your CI/CD is ready to automate testing. 🚀**

For questions, contact your DevOps team or refer to the framework documentation.


