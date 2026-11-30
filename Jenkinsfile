pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Test') {
            steps {
                withCredentials([string(credentialsId: 'petstore-api-key', variable: 'API_KEY')]) {
                    bat 'mvn -B -ntp clean test'
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/TEST-*.xml', allowEmptyResults: true
            archiveArtifacts artifacts: 'target/surefire-reports/**, Reports/Test-Report-*.html',
                    allowEmptyArchive: true
        }
    }
}
