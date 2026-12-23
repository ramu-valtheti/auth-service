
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

        stage('Deploy Container') {
            steps {
                echo 'Starting Auth Service container'

                sh '''
                    docker rm -f auth-service || true

                    docker run -d \
                        --name auth-service \
                        -p 8081:8080 \
                        auth-service:latest
                '''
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
