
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
                echo 'Building Auth Service using Gradle'
                sh 'chmod +x gradlew'
                sh './gradlew clean build'
            }
        }

        // stage('Test') {
        //     steps {
        //         echo 'Running Unit Tests'
        //         sh './gradlew test'
        //     }
        // }

        stage('Package') {
            steps {
                echo 'Packaging Auth Service'
                sh './gradlew bootJar'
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
