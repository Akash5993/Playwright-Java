// Jenkins pipeline for the Playwright UI suite ("pipeline as code").
pipeline {
    agent any

    // A laptop Jenkins can't receive GitHub webhooks, so it checks for new commits every ~5 minutes
    triggers {
        pollSCM('H/5 * * * *')
    }

    options {
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    stages {
        stage('Run UI tests') {
            steps {
                script {
                    // headless: CI has no screen. test.failure.ignore: failed tests make the build UNSTABLE (yellow)
                    // via the junit step below, instead of a hard FAILURE (red) that hides the test report.
                    // On first run Playwright downloads its browsers automatically.
                    def mvnCommand = 'mvn -B clean test -Dheadless=true -Dmaven.test.failure.ignore=true'
                    if (isUnix()) {
                        sh mvnCommand
                    } else {
                        bat mvnCommand
                    }
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/TEST-*.xml', allowEmptyResults: true
            // One trace per test (open with: mvn exec:java -Dexec.args="show-trace <file>.zip")
            archiveArtifacts artifacts: 'target/traces/*.zip', allowEmptyArchive: true
            // Failure screenshots from ScreenshotListener
            archiveArtifacts artifacts: 'target/screenshots/*.png', allowEmptyArchive: true
        }
    }
}
