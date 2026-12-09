pipeline {
    agent any

    tools {
        jdk 'jdk21'
        maven 'maven'
    }

    parameters {
        choice(name: 'ENVIRONMENT', choices: ['dev', 'test'], description: 'Выберите окружение')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                bat "mvn clean compile -Dapp.config=config/${params.ENVIRONMENT}.properties"
            }
        }

        stage('Static Analysis') {
            steps {
                bat 'mvn checkstyle:check'
            }
        }

        stage('Test') {
            steps {
                bat "mvn test -Dapp.config=config/${params.ENVIRONMENT}.properties"
            }
        }

        stage('Package') {
            steps {
                bat 'mvn package -DskipTests'
            }
        }

        stage('Check Secret') {
            steps {
                withCredentials([string(credentialsId: 'shop-secret-token', variable: 'APP_SECRET_TOKEN')]) {
                    bat "echo Secret received successfully!"
                }
            }
        }
    }
}