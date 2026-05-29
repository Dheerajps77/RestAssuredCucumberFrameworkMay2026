# Security and Logging Configuration Guide

## Overview

This document provides comprehensive guidance on:
1. **Secure Credential Management** - How to securely manage sensitive information
2. **Environment Variables** - Setting up environment-specific configurations
3. **Logging Configuration** - Controlling logging levels and outputs
4. **CI/CD Integration** - Using credentials in Jenkins, GitHub Actions, and Docker

---

## Part 1: Secure Credential Management

### ⚠️ CRITICAL: Never Hardcode Credentials

**DO NOT COMMIT:**
- API keys, tokens, or secrets
- Database credentials
- OAuth2 client secrets
- Usernames/passwords
- SSL certificates with private keys

### File Structure

```
RestAssuredCucumberFrameworkMay2026/
├── .env.example                          # Template (COMMITTED to repo)
├── .env                                  # Local overrides (IGNORED - .gitignore)
├── .env.local                            # Environment-specific (IGNORED)
├── src/test/resources/config/
│   ├── qa.properties                     # QA config (COMMITTED - placeholders only)
│   ├── uat.properties                    # UAT config (COMMITTED - placeholders only)
│   └── prod.properties                   # PROD config (COMMITTED - placeholders only)
```

### Step 1: Create Your .env File

```bash
# Copy the template
cp .env.example .env

# Edit with your actual credentials
# Edit .env file with your specific environment credentials
# (Never commit this file)
```

### Step 2: Use SecureConfigReader in Code

```java
import com.automation.config.SecureConfigReader;

public class MyAPI {
    private final SecureConfigReader secureConfig = SecureConfigReader.getInstance();
    
    public void authenticate() {
        // Get bearer token from environment variable
        String token = secureConfig.getBearerToken();
        
        // Get OAuth2 credentials
        String clientId = secureConfig.getOAuth2ClientId();
        String clientSecret = secureConfig.getOAuth2ClientSecret();
        
        // Get generic secret
        String databasePassword = secureConfig.getSecret("DB_PASSWORD");
    }
}
```

### Environment Variables Reference

| Variable Name | Purpose | Example |
|---------------|---------|---------|
| `AUTH_BEARER_TOKEN` | Bearer token for API authentication | `Bearer xyz123abc` |
| `AUTH_CLIENT_ID` | OAuth2 client ID | `my-client-id` |
| `AUTH_CLIENT_SECRET` | OAuth2 client secret | `super-secret-key` |
| `AUTH_API_KEY` | API Key for API Key authentication | `sk-12345` |
| `AUTH_USERNAME` | Username for basic auth | `testuser` |
| `AUTH_PASSWORD` | Password for basic auth | `p@ssw0rd` |
| `AUTH_BASIC` | Credentials in format `username:password` | `user:pass` |
| `AUTH_TOKEN_ENDPOINT` | OAuth2 token endpoint URL | `https://auth.example.com/token` |
| `AUTH_OAUTH2_SCOPE` | OAuth2 scope | `read,write` |
| `DB_USERNAME` | Database username | `db_user` |
| `DB_PASSWORD` | Database password | `db_pass` |

---

## Part 2: Configuration Files

### QA Environment (qa.properties)

```properties
# Base Configuration (Committed to repo)
base.uri=https://qa-api.example.com
base.path=/api
request.timeout=30000
response.timeout=30000

# Authentication (Placeholders - use environment variables)
auth.type=bearer
auth.oauth2.client.id=PLACEHOLDER_USE_ENV_VAR_AUTH_CLIENT_ID
auth.oauth2.client.secret=PLACEHOLDER_USE_ENV_VAR_AUTH_CLIENT_SECRET

# Logging
logging.enabled=true
logging.request.body=true
logging.response.body=true
```

### UAT Environment (uat.properties)

```properties
# More strict SSL verification for UAT
ssl.enabled=true
ssl.relaxed=false

# OAuth2 enabled for UAT
auth.oauth2.enabled=true
auth.oauth2.token.endpoint=PLACEHOLDER_USE_ENV_VAR_AUTH_TOKEN_ENDPOINT
```

### PROD Environment (prod.properties)

```properties
# High security for PROD
ssl.enabled=true
ssl.relaxed=false
request.timeout=60000
response.timeout=60000

# Minimal logging for PROD
logging.enabled=false
logging.request.body=false
logging.response.body=false
```

---

## Part 3: Logging Configuration

### Log4j2 Configuration (log4j2.xml)

The logging is configured in `src/test/resources/log4j2.xml`. Key settings:

```xml
<Configuration>
    <Loggers>
        <!-- REST Assured and framework logging -->
        <Logger name="com.automation" level="INFO"/>
        
        <!-- Suppress verbose third-party logging -->
        <Logger name="org.apache.http" level="WARN"/>
        <Logger name="org.springframework" level="WARN"/>
        
        <!-- File appender for test logs -->
        <Logger name="com.automation.api" level="DEBUG" 
                additivity="false">
            <AppenderRef ref="TestLogFile"/>
        </Logger>
    </Loggers>
</Configuration>
```

### Log Levels

- **DEBUG**: Detailed information, including request/response bodies, sensitive data is masked
- **INFO**: General flow information, important events
- **WARN**: Warning messages, deprecated features
- **ERROR**: Error messages and stack traces
- **FATAL**: Critical errors that stop execution

### Enabling/Disabling Logging in Code

```java
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MyTest {
    private static final Logger logger = LogManager.getLogger(MyTest.class);
    
    public void test() {
        logger.debug("Detailed debug information");
        logger.info("Informational message");
        logger.warn("Warning message");
        logger.error("Error message", exception);
    }
}
```

### Configuration Property-Based Logging

```properties
# Control logging via properties file
logging.enabled=true
logging.request.body=true
logging.response.body=true
logging.response.headers=true
logging.request.headers=true
logging.mask.sensitive.headers=true
```

---

## Part 4: Running Tests with Credentials

### Local Development

#### Option 1: Using .env file

```bash
# Load environment variables and run tests
export $(cat .env | xargs)
mvn clean test -Denv=QA
```

#### Option 2: Using individual variables

```bash
mvn clean test \
  -Denv=QA \
  -e AUTH_BEARER_TOKEN="your-token" \
  -e AUTH_CLIENT_ID="client-id" \
  -e AUTH_CLIENT_SECRET="secret"
```

#### Option 3: Using System Properties

```bash
mvn clean test \
  -DAUTH_BEARER_TOKEN="token" \
  -DAUTH_CLIENT_ID="id" \
  -DAUTH_CLIENT_SECRET="secret"
```

### Jenkins Pipeline

```groovy
pipeline {
    agent any
    
    environment {
        // Load from Jenkins credentials store
        AUTH_BEARER_TOKEN = credentials('api-bearer-token')
        AUTH_CLIENT_ID = credentials('oauth-client-id')
        AUTH_CLIENT_SECRET = credentials('oauth-client-secret')
    }
    
    stages {
        stage('Run Tests') {
            steps {
                sh '''
                    mvn clean test \
                      -Denv=${ENVIRONMENT} \
                      -Dorg.slf4j.simpleLogger.defaultLogLevel=info
                '''
            }
        }
    }
}
```

**Configure credentials in Jenkins:**
1. Manage Jenkins → Manage Credentials
2. Add credentials for `api-bearer-token`, `oauth-client-id`, `oauth-client-secret`
3. Reference in Jenkinsfile using `credentials('name')`

### GitHub Actions

```yaml
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - name: Run tests
        env:
          AUTH_BEARER_TOKEN: ${{ secrets.API_BEARER_TOKEN }}
          AUTH_CLIENT_ID: ${{ secrets.OAUTH_CLIENT_ID }}
          AUTH_CLIENT_SECRET: ${{ secrets.OAUTH_CLIENT_SECRET }}
        run: mvn clean test -Denv=QA
```

**Configure secrets in GitHub:**
1. Go to Repository → Settings → Secrets and variables → Actions
2. Add repository secrets: `API_BEARER_TOKEN`, `OAUTH_CLIENT_ID`, etc.
3. Reference in workflow using `${{ secrets.VARIABLE_NAME }}`

### Docker

#### Using .env file

```bash
# Build image
docker build -t restassured-framework:latest .

# Run with .env file
docker run --env-file .env \
  -v $(pwd)/reports:/app/reports \
  restassured-framework:latest \
  -Denv=QA
```

#### Using docker-compose

```bash
# Run with environment variables from .env
docker-compose up api-tests

# Run with specific environment file
docker-compose --env-file .env.qa up api-tests
```

#### Passing individual variables to Docker

```bash
docker run -e AUTH_BEARER_TOKEN="token" \
  -e AUTH_CLIENT_ID="id" \
  -e AUTH_CLIENT_SECRET="secret" \
  -v $(pwd)/reports:/app/reports \
  restassured-framework:latest \
  -Denv=QA
```

---

## Part 5: Best Practices

### ✅ DO

- ✅ Use environment variables for all sensitive data
- ✅ Store credentials in Jenkins Credentials Store, GitHub Secrets, or environment files
- ✅ Use `.env.example` as a template
- ✅ Add `.env*` to `.gitignore`
- ✅ Use SecureConfigReader for accessing credentials
- ✅ Enable detailed logging in DEV/QA environments
- ✅ Mask sensitive information in logs
- ✅ Rotate credentials regularly
- ✅ Use HTTPS for all API endpoints
- ✅ Review logs for exposed credentials before committing

### ❌ DON'T

- ❌ Hardcode credentials in Java code
- ❌ Store credentials in property files (use placeholders)
- ❌ Commit `.env` or credential files
- ❌ Log passwords, tokens, or API keys
- ❌ Use the same credentials across all environments
- ❌ Share credentials via email or chat
- ❌ Disable SSL verification in PROD
- ❌ Commit credential files to version control
- ❌ Use weak or default passwords
- ❌ Leave debug logging enabled in PROD

---

## Part 6: Troubleshooting

### Issue: "Environment variable not found"

**Solution:**
```bash
# Check if variable is set
echo $AUTH_BEARER_TOKEN

# If empty, load from .env first
source .env

# Or pass directly to Maven
mvn test -DAUTH_BEARER_TOKEN="value"
```

### Issue: Credentials logged in output

**Solution:**
1. Check log levels in `log4j2.xml`
2. Enable `logging.mask.sensitive.headers=true` in properties
3. Update code to use logger with sensitive masking

### Issue: 401 Unauthorized in tests

**Solution:**
1. Verify environment variable is set
2. Check token hasn't expired
3. Verify correct environment being used
4. Check SecureConfigReader is being called correctly

### Issue: Different behavior in Jenkins vs local

**Solution:**
1. Verify environment variables are loaded in Jenkins
2. Check Jenkins Log Console for variable values
3. Compare Java versions
4. Compare Maven versions
5. Check if credentials changed between runs

---

## Part 7: Documentation Links

- [RestAssured Security](https://rest-assured.io/)
- [Log4j2 Configuration](https://logging.apache.org/log4j/2.x/)
- [Cucumber Configuration](https://cucumber.io/docs/cucumber/)
- [Git Secrets Prevention](https://git-scm.com/book/en/v2/Git-Tools-Signing-Your-Work)

---

## Summary

### Quick Checklist

- [ ] Copy `.env.example` to `.env`
- [ ] Update `.env` with your credentials
- [ ] Verify `.env` is in `.gitignore`
- [ ] Use `SecureConfigReader.getInstance()` to access credentials
- [ ] Test locally with `export $(cat .env | xargs) && mvn test`
- [ ] Configure credentials in Jenkins/GitHub Actions
- [ ] Review logs don't contain sensitive data
- [ ] Test in all environments before deploying

---

**Last Updated:** April 2026  
**Framework Version:** 1.0  
**Maintainer:** Automation Team

