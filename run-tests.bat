@echo off
REM ════════════════════════════════════════════════════════════════
REM REST Assured Cucumber Framework - Test Execution Script (Batch)
REM ════════════════════════════════════════════════════════════════
REM
REM Usage Examples:
REM   run-tests.bat all QA 4
REM   run-tests.bat smoke QA 8
REM   run-tests.bat regression UAT 16
REM   run-tests.bat specific QA UserAPITests 4
REM
REM ════════════════════════════════════════════════════════════════

setlocal enabledelayedexpansion

REM Parse command line arguments
set TEST_TYPE=%1
set ENVIRONMENT=%2
set THREADS=%3
set CLASS_NAME=%4

REM Set defaults
if "!TEST_TYPE!"=="" set TEST_TYPE=all
if "!ENVIRONMENT!"=="" set ENVIRONMENT=QA
if "!THREADS!"=="" set THREADS=4

REM Display banner
cls
echo.
echo ════════════════════════════════════════════════════════════════
echo REST Assured Cucumber Framework - Test Execution
echo ════════════════════════════════════════════════════════════════
echo.

echo Configuration:
echo   Test Type     : !TEST_TYPE!
echo   Environment   : !ENVIRONMENT!
echo   Threads       : !THREADS!
if not "!CLASS_NAME!"=="" echo   Test Class    : !CLASS_NAME!
echo.

REM Validate test type
if not "!TEST_TYPE!"=="all" if not "!TEST_TYPE!"=="smoke" if not "!TEST_TYPE!"=="regression" if not "!TEST_TYPE!"=="specific" if not "!TEST_TYPE!"=="docker" (
    echo ERROR: Invalid test type. Use: all, smoke, regression, specific, or docker
    call :show_help
    exit /b 1
)

REM Validate environment
if not "!ENVIRONMENT!"=="QA" if not "!ENVIRONMENT!"=="UAT" if not "!ENVIRONMENT!"=="PROD" (
    echo ERROR: Invalid environment. Use: QA, UAT, or PROD
    exit /b 1
)

REM Execute based on test type
if "!TEST_TYPE!"=="all" (
    echo Running all tests...
    call :run_all_tests
) else if "!TEST_TYPE!"=="smoke" (
    echo Running smoke tests...
    call :run_smoke_tests
) else if "!TEST_TYPE!"=="regression" (
    echo Running regression tests...
    call :run_regression_tests
) else if "!TEST_TYPE!"=="specific" (
    echo Running specific test...
    call :run_specific_test
) else if "!TEST_TYPE!"=="docker" (
    echo Running tests in Docker...
    call :run_docker_tests
)

set MVN_EXIT_CODE=!ERRORLEVEL!

echo.
echo ════════════════════════════════════════════════════════════════
if !MVN_EXIT_CODE! equ 0 (
    echo Result: PASSED [OK]
) else (
    echo Result: FAILED [ERROR CODE: !MVN_EXIT_CODE!]
)
echo ════════════════════════════════════════════════════════════════
echo.

call :show_report_locations

exit /b !MVN_EXIT_CODE!

REM ════════════════════════════════════════════════════════════════
REM Functions
REM ════════════════════════════════════════════════════════════════

:run_all_tests
    echo.
    title Running All Tests - %ENVIRONMENT%
    mvn clean test -Denv=!ENVIRONMENT! -DthreadCount=!THREADS!
    exit /b !ERRORLEVEL!

:run_smoke_tests
    echo.
    title Running Smoke Tests - %ENVIRONMENT%
    mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@smoke" -Denv=!ENVIRONMENT! -DthreadCount=!THREADS!
    exit /b !ERRORLEVEL!

:run_regression_tests
    echo.
    title Running Regression Tests - %ENVIRONMENT%
    mvn clean test -Dtest=CucumberTestRunner -Dcucumber.filter.tags="@regression" -Denv=!ENVIRONMENT! -DthreadCount=!THREADS!
    exit /b !ERRORLEVEL!

:run_specific_test
    if "!CLASS_NAME!"=="" (
        echo ERROR: Class name is required for specific test type
        echo Usage: run-tests.bat specific QA UserAPITests 4
        exit /b 1
    )
    echo.
    title Running Specific Test - %CLASS_NAME% %ENVIRONMENT%
    mvn clean test -Dtest=!CLASS_NAME! -Denv=!ENVIRONMENT! -DthreadCount=!THREADS!
    exit /b !ERRORLEVEL!

:run_docker_tests
    echo.
    echo Building Docker image...
    docker build -t restassured-framework:latest .
    if !ERRORLEVEL! neq 0 (
        echo Failed to build Docker image
        exit /b 1
    )
    echo.
    echo Running tests in Docker...
    docker run --rm -v %cd%\reports:/app/reports restassured-framework:latest -Denv=!ENVIRONMENT!
    exit /b !ERRORLEVEL!

:show_report_locations
    echo.
    echo Report Locations:
    echo   ExtentReport    : reports\extent-reports\ExtentReport_*.html
    echo   Allure Report   : target\site\allure-maven-plugin\index.html
    echo   Surefire Report : target\surefire-reports\index.html
    echo   Application Log : target\logs\automation.log
    echo   Error Log       : target\logs\errors.log
    echo.
    exit /b 0

:show_help
    echo.
    echo Available Test Types:
    echo   all         - Run all tests (TestNG + Cucumber)
    echo   smoke       - Run smoke tests only (@smoke tag)
    echo   regression  - Run regression tests (@regression tag)
    echo   specific    - Run specific test class
    echo   docker      - Run tests in Docker container
    echo.
    echo Examples:
    echo   run-tests.bat all QA 4
    echo   run-tests.bat smoke QA 8
    echo   run-tests.bat regression UAT 16
    echo   run-tests.bat specific QA UserAPITests 4
    echo   run-tests.bat docker PROD 4
    echo.
    exit /b 0

