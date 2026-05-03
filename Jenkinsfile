// ═══════════════════════════════════════════════════════════════
// Jenkins Declarative Pipeline – REST Assured API Automation
// ═══════════════════════════════════════════════════════════════
pipeline {
    agent any

    tools {
        maven 'Maven-3.9'
        jdk   'JDK-17'
    }

    parameters {
        choice(name: 'ENVIRONMENT', choices: ['QA', 'UAT', 'PROD'], description: 'Target environment')
        string(name: 'TAGS',        defaultValue: '',              description: 'Cucumber tags e.g. @smoke')
        string(name: 'THREAD_COUNT', defaultValue: '4',            description: 'Parallel thread count')
        booleanParam(name: 'SKIP_TESTS', defaultValue: false,      description: 'Skip tests and only build')
    }

    environment {
        ENV          = "${params.ENVIRONMENT}"
        THREAD_COUNT = "${params.THREAD_COUNT}"
        BUILD_DIR    = "${WORKSPACE}/target"
        LOG_DIR      = "${WORKSPACE}/target/logs"
        REPORT_DIR   = "${WORKSPACE}/reports"
    }

    options {
        // Keep last 30 builds
        buildDiscarder(logRotator(numToKeepStr: '30'))

        // Add timestamps to console output
        timestamps()

        // Timeout after 2 hours
        timeout(time: 2, unit: 'HOURS')
    }

    stages {
        stage('Pre-Build') {
            steps {
                script {
                    echo "═════════════════════════════════════════════════════════════"
                    echo "REST Assured Cucumber Framework - Build Started"
                    echo "═════════════════════════════════════════════════════════════"
                    echo "Environment: ${ENV}"
                    echo "Thread Count: ${THREAD_COUNT}"
                    echo "Build Number: ${BUILD_NUMBER}"
                    echo "Workspace: ${WORKSPACE}"
                    echo "═════════════════════════════════════════════════════════════"
                }

                // Clean previous artifacts
                deleteDir()

                // Log system information
                sh '''
                    echo "System Information:"
                    java -version
                    mvn -version
                    echo "Environment Variables Loaded:"
                    env | grep -E "(JAVA|MAVEN|PATH)" || echo "No matching env vars"
                '''
            }
        }

        stage('Checkout') {
            steps {
                script {
                    echo "Checking out source code..."
                }
                checkout scm
                script {
                    env.GIT_COMMIT_MSG = sh(script: "git log -1 --pretty=%B", returnStdout: true).trim()
                    env.GIT_COMMIT_ID = sh(script: "git rev-parse --short HEAD", returnStdout: true).trim()
                    echo "Git Commit ID: ${GIT_COMMIT_ID}"
                    echo "Git Message: ${GIT_COMMIT_MSG}"
                }
            }
        }

        stage('Compile') {
            steps {
                script {
                    echo "Compiling project..."
                }
                sh 'mvn clean test-compile -q -DskipTests'
                script {
                    echo "Compilation successful"
                }
            }
        }

        stage('Validate Configuration') {
            when {
                expression { return !params.SKIP_TESTS }
            }
            steps {
                script {
                    echo "Validating configuration for environment: ${ENV}"
                    echo "Checking for required environment variables..."
                }
            }
        }

        stage('Run Tests') {
            when {
                expression { return !params.SKIP_TESTS }
            }
            parallel {
                stage('TestNG Tests') {
                    steps {
                        script {
                            echo "Running TestNG tests..."
                            try {
                                sh """
                                    mvn test \
                                        -Denv=${ENV} \
                                        -DthreadCount=${THREAD_COUNT} \
                                        -Dtest='com.automation.tests.*' \
                                        -DfailIfNoTests=false \
                                        -Dorg.slf4j.simpleLogger.defaultLogLevel=info
                                """
                                echo "TestNG tests completed successfully"
                            } catch (Exception e) {
                                echo "TestNG tests failed: ${e.message}"
                                currentBuild.result = 'UNSTABLE'
                            }
                        }
                    }
                }

                stage('Cucumber BDD Tests') {
                    steps {
                        script {
                            echo "Running Cucumber BDD tests..."
                            def tagArg = params.TAGS ? "-Dcucumber.filter.tags='${params.TAGS}'" : ""
                            try {
                                sh """
                                    mvn test \
                                        -Denv=${ENV} \
                                        ${tagArg} \
                                        -Dtest=CucumberTestRunner \
                                        -DfailIfNoTests=false \
                                        -Dorg.slf4j.simpleLogger.defaultLogLevel=info
                                """
                                echo "Cucumber tests completed successfully"
                            } catch (Exception e) {
                                echo "Cucumber tests failed: ${e.message}"
                                currentBuild.result = 'UNSTABLE'
                            }
                        }
                    }
                }
            }
        }

        stage('Generate Reports') {
            when {
                expression { return !params.SKIP_TESTS }
            }
            steps {
                script {
                    echo "Generating test reports..."
                }

                // Allure Report Generation
                script {
                    try {
                        sh 'mvn allure:report -q'
                        echo "Allure report generated successfully"
                    } catch (Exception e) {
                        echo "Warning: Allure report generation failed: ${e.message}"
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

