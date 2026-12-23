
pipeline {
    agent any

    stages {

        stage('Checkout') {
            steps {
                echo 'Source code checked out from GitHub'
            }
        }

        stage('Build') {
            steps {
                echo 'Building Auth Service without tests'
                sh 'chmod +x gradlew'
                sh './gradlew clean assemble'
            }
        }

        stage('Package') {
            steps {
                echo 'Packaging Auth Service'
                sh './gradlew bootJar'
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Creating Docker image'
                sh 'docker build -t auth-service:latest .'
            }
        }
    }

    post {
        success {
            echo 'CI Pipeline Completed Successfully!'
        }

        failure {
            echo 'CI Pipeline Failed!'
        }
    }
}
