#!/usr/bin/env powershell
# ════════════════════════════════════════════════════════════════
# REST Assured Cucumber Framework - Test Execution Script
# ════════════════════════════════════════════════════════════════
#
# Usage Examples:
#   .\run-tests.ps1 -type smoke -env QA
#   .\run-tests.ps1 -type regression -threads 16
#   .\run-tests.ps1 -type specific -class UserAPITests
#
# ════════════════════════════════════════════════════════════════

param(
    [Parameter(Mandatory=$false)]
    [ValidateSet("all", "smoke", "regression", "specific", "docker")]
    [string]$type = "all",

    [Parameter(Mandatory=$false)]
    [ValidateSet("QA", "UAT", "PROD")]
    [string]$env = "QA",

    [Parameter(Mandatory=$false)]
    [int]$threads = 4,

    [Parameter(Mandatory=$false)]
    [string]$class = "",

    [Parameter(Mandatory=$false)]
    [string]$tags = "",

    [Parameter(Mandatory=$false)]
    [switch]$report = $false,

    [Parameter(Mandatory=$false)]
    [switch]$skipTests = $false
)

# ════════════════════════════════════════════════════════════════
# Helper Functions
# ════════════════════════════════════════════════════════════════

function Show-Banner {
    Write-Host "╔════════════════════════════════════════════════════════════════╗"
    Write-Host "║  REST Assured Cucumber Framework - Test Execution             ║"
    Write-Host "║  Generated: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')                        ║"
    Write-Host "╚════════════════════════════════════════════════════════════════╝"
    Write-Host ""
}

function Show-Config {
    Write-Host "╌╌ Configuration ╌╌"
    Write-Host "Type            : $type"
    Write-Host "Environment     : $env"
    Write-Host "Threads         : $threads"
    if ($class) { Write-Host "Test Class      : $class" }
    if ($tags) { Write-Host "Tags            : $tags" }
    Write-Host "Skip Tests      : $skipTests"
    Write-Host "Generate Report : $report"
    Write-Host ""
}

function Show-Help {
    Write-Host "Available Test Types:"
    Write-Host "  all         - Run all tests (TestNG + Cucumber)"
    Write-Host "  smoke       - Run smoke tests only (@smoke tag)"
    Write-Host "  regression  - Run regression tests (@regression tag)"
    Write-Host "  specific    - Run specific test class"
    Write-Host "  docker      - Run tests in Docker container"
    Write-Host ""
    Write-Host "Examples:"
    Write-Host "  .\run-tests.ps1 -type smoke -env QA"
    Write-Host "  .\run-tests.ps1 -type specific -class UserAPITests -env UAT"
    Write-Host "  .\run-tests.ps1 -type regression -threads 16 -report"
    Write-Host "  .\run-tests.ps1 -type docker"
    Write-Host ""
}

function Invoke-MavenTest {
    param(
        [string]$command
    )

    Write-Host "╌╌ Executing Command ╌╌"
    Write-Host "Command: $command" -ForegroundColor Cyan
    Write-Host ""

    $startTime = Get-Date

    # Execute the command
    Invoke-Expression $command
    $exitCode = $LASTEXITCODE

    $endTime = Get-Date
    $duration = ($endTime - $startTime).TotalSeconds

    Write-Host ""
    Write-Host "╌╌ Execution Summary ╌╌"
    Write-Host "Status          : $(if ($exitCode -eq 0) { 'PASSED ✓' } else { 'FAILED ✗' })"
    Write-Host "Duration        : $([Math]::Round($duration, 2)) seconds"
    Write-Host "Exit Code       : $exitCode"
    Write-Host ""

    return $exitCode
}

function Show-ReportLocations {
    Write-Host "╌╌ Test Reports ╌╌"
    Write-Host "ExtentReport    : reports\extent-reports\ExtentReport_*.html"
    Write-Host "Allure Report   : target\site\allure-maven-plugin\index.html"
    Write-Host "Surefire Report : target\surefire-reports\index.html"
    Write-Host "Application Log : target\logs\automation.log"
    Write-Host "Error Log       : target\logs\errors.log"
    Write-Host ""
}

function Generate-Allure-Report {
    Write-Host "╌╌ Generating Allure Report ╌╌" -ForegroundColor Yellow
    mvn allure:report
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Allure report generated successfully!" -ForegroundColor Green
    } else {
        Write-Host "Failed to generate Allure report" -ForegroundColor Red
    }
}

# ════════════════════════════════════════════════════════════════
# Main Execution Logic
# ════════════════════════════════════════════════════════════════

Show-Banner

if ($type -eq "help") {
    Show-Help
    exit 0
}

Show-Config

$command = "mvn"
$params = @("clean", "test")

# Build Maven parameters based on type
switch ($type) {
    "all" {
        # Run all tests
        $params += "-Denv=$env"
        $params += "-DthreadCount=$threads"
        if ($skipTests) { $params += "-DskipTests" }
    }

    "smoke" {
        # Run smoke tests
        $params += "-Denv=$env"
        $params += "-Dtest=CucumberTestRunner"
        $params += "-Dcucumber.filter.tags=@smoke"
        $params += "-DthreadCount=$threads"
    }

    "regression" {
        # Run regression tests
        $params += "-Denv=$env"
        $params += "-Dtest=CucumberTestRunner"
        $params += "-Dcucumber.filter.tags=@regression"
        $params += "-DthreadCount=$threads"
    }

    "specific" {
        if (-not $class) {
            Write-Host "ERROR: Must provide -class parameter for specific test type" -ForegroundColor Red
            Show-Help
            exit 1
        }
        $params += "-Denv=$env"
        $params += "-Dtest=$class"
        $params += "-DthreadCount=$threads"
    }

    "docker" {
        Write-Host "╌╌ Running Tests in Docker ╌╌" -ForegroundColor Yellow
        Write-Host ""

        # Build Docker image
        Write-Host "Building Docker image..." -ForegroundColor Cyan
        docker build -t restassured-framework:latest .
        if ($LASTEXITCODE -ne 0) {
            Write-Host "Failed to build Docker image" -ForegroundColor Red
            exit 1
        }

        # Run Docker container
        Write-Host "Running tests in Docker..." -ForegroundColor Cyan
        docker run --rm `
            -v $(pwd)/reports:/app/reports `
            restassured-framework:latest `
            -Denv=$env

        $exitCode = $LASTEXITCODE
        Write-Host ""
        Write-Host "Docker execution completed with exit code: $exitCode"
        exit $exitCode
    }
}

# Build final command
$command += " " + ($params -join " ")

# Execute Maven command
$exitCode = Invoke-MavenTest -command $command

# Generate report if requested
if ($report -and $exitCode -eq 0) {
    Generate-Allure-Report
}

# Display report locations
Show-ReportLocations

# Exit with the Maven exit code
exit $exitCode

