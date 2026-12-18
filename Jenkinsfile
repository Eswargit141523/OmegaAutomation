// Scheduled pipeline: runs the Omega suite daily, publishes the Extent report and e-mails it.
// Jenkins prerequisites: plugins Git, Pipeline, JUnit, HTML Publisher, Email Extension;
// tools "Maven3" and "JDK17" (or newer) configured; SMTP set under Manage Jenkins > System;
// a "Username with password" credential with id 'omega-login' (account number / password).
pipeline {
    agent any

    tools {
        maven 'Maven3'
        jdk 'JDK17'
    }

    parameters {
        choice(name: 'SUITE', choices: ['testng-regression.xml', 'testng-smoke.xml'], description: 'Which suite to run')
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge'], description: 'Browser')
        string(name: 'RECIPIENTS', defaultValue: 'eswarrudrakshula9@gmail.com', description: 'Comma separated e-mail list for the daily report')
    }

    triggers {
        // Every day around 07:00 (H spreads load; Jenkins server time zone)
        cron('H 7 * * *')
    }

    options {
        timestamps()
        timeout(time: 90, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '30'))
        disableConcurrentBuilds()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Run tests') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'omega-login',
                        usernameVariable: 'OMEGA_ACCOUNT', passwordVariable: 'OMEGA_PASSWORD')]) {
                    script {
                        def cmd = "mvn -B clean test -Dsuite=src/test/resources/${params.SUITE} " +
                                  "-Dbrowser=${params.BROWSER} -Dheadless=true -Dmaven.test.failure.ignore=true"
                        if (isUnix()) { sh cmd } else { bat cmd }
                    }
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/TEST-*.xml'
            script {
                // Needs the HTML Publisher plugin; if it is missing, carry on so the e-mail still goes out.
                try {
                    publishHTML(target: [
                            reportName: 'Omega Automation Report',
                            reportDir: 'target/extent-report',
                            reportFiles: 'OmegaAutomationReport.html',
                            keepAll: true,
                            alwaysLinkToLastBuild: true,
                            allowMissing: true
                    ])
                } catch (Throwable t) {
                    echo "publishHTML skipped (install the HTML Publisher plugin): ${t.message}"
                }
            }
            archiveArtifacts artifacts: 'target/extent-report/*.html, target/defects.csv, target/testcase-report.*', allowEmptyArchive: true

            emailext(
                    to: "${params.RECIPIENTS}",
                    subject: "[Omega Automation] ${currentBuild.currentResult}: Build #${env.BUILD_NUMBER} - ${env.JOB_NAME}",
                    mimeType: 'text/html',
                    attachmentsPattern: 'target/extent-report/OmegaAutomationReport.html, target/testcase-report.html, target/testcase-report.csv, target/defects.csv',
                    body: '''
                        <h2>Omega Moulding - Daily Automation Report</h2>
                        <table border="1" cellpadding="6" style="border-collapse:collapse">
                          <tr><td>Status</td><td><b>${BUILD_STATUS}</b></td></tr>
                          <tr><td>Total tests</td><td>${TEST_COUNTS,var="total"}</td></tr>
                          <tr><td>Passed</td><td>${TEST_COUNTS,var="pass"}</td></tr>
                          <tr><td>Failed (defects)</td><td>${TEST_COUNTS,var="fail"}</td></tr>
                          <tr><td>Skipped</td><td>${TEST_COUNTS,var="skip"}</td></tr>
                          <tr><td>Build</td><td><a href="${BUILD_URL}">#${BUILD_NUMBER}</a></td></tr>
                          <tr><td>Full HTML report</td><td><a href="${BUILD_URL}Omega_20Automation_20Report/">Open in Jenkins</a> (also attached)</td></tr>
                        </table>
                        <h3>Failed tests</h3>
                        <pre>${FAILED_TESTS}</pre>
                        <p>Attached: Extent HTML report (screenshots embedded) and defects.csv.</p>
                    '''
            )
        }
    }
}
