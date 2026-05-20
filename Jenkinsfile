// ═══════════════════════════════════════════════════════════════════════════
// Jenkins Declarative Pipeline – REST Assured API Automation Framework
// Daily Regression Test Suite - Scheduled at 11:00 AM UTC (Daily)
// ═══════════════════════════════════════════════════════════════════════════
pipeline {
    agent any

    tools {
        maven 'Maven-3.9'
        jdk   'JDK-17'
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // TRIGGERS - Daily Regression at 11:00 AM + Manual Trigger Option
    // ═══════════════════════════════════════════════════════════════════════════
    triggers {
        // Daily regression trigger at 11:00 AM UTC
        // Cron format: minute (0-59) hour (0-23) day (1-31) month (1-12) dow (0-7, Sun-Sat)
        // 0 11 * * * = Every day at 11:00 AM UTC
        cron('0 11 * * *')
    }

    parameters {
        choice(name: 'ENVIRONMENT', choices: ['QA', 'UAT', 'PROD'], description: 'Target environment for regression tests')
        string(name: 'TAGS',        defaultValue: '@regression',   description: 'Cucumber tags (e.g., @regression, @smoke)')
        string(name: 'THREAD_COUNT', defaultValue: '8',            description: 'Parallel thread count for test execution')
        booleanParam(name: 'SKIP_TESTS', defaultValue: false,      description: 'Skip test execution and only build')
        booleanParam(name: 'SEND_EMAIL', defaultValue: true,       description: 'Send email notification on completion')
    }

    environment {
        ENV          = "${params.ENVIRONMENT ?: 'QA'}"
        TAGS         = "${params.TAGS ?: '@regression'}"
        THREAD_COUNT = "${params.THREAD_COUNT ?: '8'}"
        BUILD_DIR    = "${WORKSPACE}/target"
        LOG_DIR      = "${WORKSPACE}/target/logs"
        REPORT_DIR   = "${WORKSPACE}/reports"
        TEST_TIMESTAMP = sh(script: 'date +%Y%m%d_%H%M%S', returnStdout: true).trim()
    }

    options {
        // Keep last 30 builds
        buildDiscarder(logRotator(numToKeepStr: '30'))

        // Add timestamps to console output
        timestamps()

        // Timeout after 3 hours for regression suite
        timeout(time: 3, unit: 'HOURS')

        // Disable concurrent builds
        disableConcurrentBuilds()

        // Log rotation to manage disk space
        logRotator(daysToKeepStr: '30', numToKeepStr: '50')
    }

    stages {
        stage('Pre-Build - Initialize') {
            steps {
                script {
                    echo "╔════════════════════════════════════════════════════════════════════════╗"
                    echo "║        DAILY REGRESSION TEST SUITE - BUILD INITIALIZATION              ║"
                    echo "╚════════════════════════════════════════════════════════════════════════╝"
                    echo ""
                    echo "Build Configuration:"
                    echo "  ├─ Build Number      : ${BUILD_NUMBER}"
                    echo "  ├─ Build ID          : ${BUILD_ID}"
                    echo "  ├─ Environment       : ${ENV}"
                    echo "  ├─ Test Tags         : ${TAGS}"
                    echo "  ├─ Thread Count      : ${THREAD_COUNT}"
                    echo "  ├─ Test Timestamp    : ${TEST_TIMESTAMP}"
                    echo "  └─ Workspace         : ${WORKSPACE}"
                    echo ""
                }

                // Clean previous artifacts
                deleteDir()

                // Log system information
                sh '''
                    echo "System Information:"
                    echo "  ├─ Java Version:"
                    java -version 2>&1
                    echo "  ├─ Maven Version:"
                    mvn -version 2>&1
                    echo "  └─ OS Information:"
                    uname -a
                '''
            }
        }

        stage('SCM Checkout') {
            steps {
                script {
                    echo "╔════════════════════════════════════════════════════════════════════════╗"
                    echo "║                    STAGE: SOURCE CODE CHECKOUT                         ║"
                    echo "╚════════════════════════════════════════════════════════════════════════╝"
                }
                checkout scm
                script {
                    env.GIT_COMMIT_MSG = sh(script: "git log -1 --pretty=%B", returnStdout: true).trim()
                    env.GIT_COMMIT_ID = sh(script: "git rev-parse --short HEAD", returnStdout: true).trim()
                    env.GIT_BRANCH = sh(script: "git rev-parse --abbrev-ref HEAD", returnStdout: true).trim()
                    echo "Git Information:"
                    echo "  ├─ Branch           : ${GIT_BRANCH}"
                    echo "  ├─ Commit ID        : ${GIT_COMMIT_ID}"
                    echo "  └─ Commit Message   : ${GIT_COMMIT_MSG}"
                }
            }
        }

        stage('Compile & Build') {
            steps {
                script {
                    echo "╔════════════════════════════════════════════════════════════════════════╗"
                    echo "║                    STAGE: PROJECT COMPILATION                         ║"
                    echo "╚════════════════════════════════════════════════════════════════════════╝"
                }
                sh '''
                    echo "Compiling and building project..."
                    mvn clean test-compile -DskipTests -q
                    echo "✓ Compilation completed successfully"
                '''
            }
        }

        stage('Validate Configuration') {
            when {
                expression { return !params.SKIP_TESTS }
            }
            steps {
                script {
                    echo "╔════════════════════════════════════════════════════════════════════════╗"
                    echo "║                 STAGE: CONFIGURATION VALIDATION                        ║"
                    echo "╚════════════════════════════════════════════════════════════════════════╝"
                    echo "Validating configuration for environment: ${ENV}"
                    echo "Required properties file: config/${ENV.toLowerCase()}.properties"
                }
                sh '''
                    if [ ! -f "src/test/resources/config/${ENV,,}.properties" ]; then
                        echo "ERROR: Configuration file not found for environment: ${ENV}"
                        exit 1
                    fi
                    echo "✓ Configuration validation passed"
                '''
            }
        }

        stage('Execute Regression Tests') {
            when {
                expression { return !params.SKIP_TESTS }
            }
            parallel {
                stage('TestNG Regression Suite') {
                    steps {
                        script {
                            echo "╔════════════════════════════════════════════════════════════════════════╗"
                            echo "║              RUNNING: TestNG Regression Test Suite                    ║"
                            echo "╚════════════════════════════════════════════════════════════════════════╝"
                            try {
                                sh """
                                    mvn clean test \
                                        -Denv=${ENV} \
                                        -DthreadCount=${THREAD_COUNT} \
                                        -Dtest='com.automation.tests.*' \
                                        -DfailIfNoTests=false \
                                        -Dorg.slf4j.simpleLogger.defaultLogLevel=info
                                """
                                echo "✓ TestNG regression tests completed successfully"
                            } catch (Exception e) {
                                echo "⚠ TestNG tests encountered issues: ${e.message}"
                                currentBuild.result = 'UNSTABLE'
                            }
                        }
                    }
                }

                stage('Cucumber BDD Regression') {
                    steps {
                        script {
                            echo "╔════════════════════════════════════════════════════════════════════════╗"
                            echo "║            RUNNING: Cucumber BDD Regression Tests (${TAGS})           ║"
                            echo "╚════════════════════════════════════════════════════════════════════════╝"
                            try {
                                sh """
                                    mvn clean test \
                                        -Denv=${ENV} \
                                        -Dcucumber.filter.tags='${TAGS}' \
                                        -Dtest=CucumberTestRunner \
                                        -DthreadCount=${THREAD_COUNT} \
                                        -DfailIfNoTests=false \
                                        -Dorg.slf4j.simpleLogger.defaultLogLevel=info
                                """
                                echo "✓ Cucumber regression tests completed successfully"
                            } catch (Exception e) {
                                echo "⚠ Cucumber tests encountered issues: ${e.message}"
                                currentBuild.result = 'UNSTABLE'
                            }
                        }
                    }
                }
            }
        }

        stage('Generate Test Reports') {
            when {
                expression { return !params.SKIP_TESTS }
            }
            steps {
                script {
                    echo "╔════════════════════════════════════════════════════════════════════════╗"
                    echo "║                 STAGE: REPORT GENERATION & PUBLISHING                  ║"
                    echo "╚════════════════════════════════════════════════════════════════════════╝"
                }

                // Allure Report Generation
                script {
                    try {
                        echo "Generating Allure Report..."
                        sh 'mvn allure:report -q'
                        echo "✓ Allure report generated successfully"
                        echo "Location: ${BUILD_DIR}/allure-results"
                    } catch (Exception e) {
                        echo "⚠ Warning: Allure report generation failed: ${e.message}"
                    }
                }

                // Surefire Report
                script {
                    try {
                        echo "Generating Surefire Report..."
                        sh 'mvn surefire-report:report -q'
                        echo "✓ Surefire report generated successfully"
                    } catch (Exception e) {
                        echo "⚠ Warning: Surefire report generation failed: ${e.message}"
                    }
                }
            }
        }
    }

    post {
        always {
            script {
                echo "═════════════════════════════════════════════════════════════"
                echo "Post-Build Actions"
                echo "═════════════════════════════════════════════════════════════"
            }

            // Archive Reports
            archiveArtifacts artifacts: '''
                reports/**/*,
                target/surefire-reports/**/*,
                target/cucumber-reports/**/*,
                target/logs/**/*,
                target/allure-results/**/*
            ''', allowEmptyArchive: true, onlyIfSuccessful: false

            // Publish TestNG Results
            script {
                try {
                    testNG(reportFilenamePattern: 'target/surefire-reports/testng-results.xml')
                    echo "TestNG results published"
                } catch (Exception e) {
                    echo "Note: TestNG results not found or could not be published"
                }
            }

            // Publish Allure Results (requires Allure Jenkins plugin)
            script {
                try {
                    allure includeProperties: false, results: [[path: 'target/allure-results']]
                    echo "Allure results published"
                } catch (Exception e) {
                    echo "Note: Allure plugin not configured or results not available"
                }
            }

            // Create Summary
            script {
                echo """
                    ═════════════════════════════════════════════════════════════
                    BUILD EXECUTION SUMMARY
                    ═════════════════════════════════════════════════════════════
                    Build Result: ${currentBuild.result}
                    Build Number: ${BUILD_NUMBER}
                    Build Duration: ${currentBuild.durationString}
                    Reports Location: ${REPORT_DIR}
                    Log Location: ${LOG_DIR}
                    ═════════════════════════════════════════════════════════════
                """
            }
        }

        failure {
            script {
                echo "═════════════════════════════════════════════════════════════"
                echo "TESTS FAILED"
                echo "═════════════════════════════════════════════════════════════"
                echo "Check archived reports for details:"
                echo "  - Extent Reports: reports/extent-reports/"
                echo "  - TestNG Reports: target/surefire-reports/"
                echo "  - Test Logs: target/logs/"
                echo "═════════════════════════════════════════════════════════════"
            }
        }

        success {
            script {
                echo "═════════════════════════════════════════════════════════════"
                echo "ALL TESTS PASSED ✓"
                echo "═════════════════════════════════════════════════════════════"
            }
        }

        unstable {
            script {
                echo "═════════════════════════════════════════════════════════════"
                echo "BUILD UNSTABLE - Some tests may have failed"
                echo "═════════════════════════════════════════════════════════════"
            }
        }

        cleanup {
            script {
                echo "Cleaning up workspace..."
            }
        }
    }
}

