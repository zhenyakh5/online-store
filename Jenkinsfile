pipeline {
    agent any

    tools {
        jdk 'jdk21'
        maven 'maven'
    }

    // Добавляем параметр выбора окружения
    parameters {
        choice(name: 'ENVIRONMENT', choices: ['dev', 'test'], description: 'Выберите окружение для сборки')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                // Передаем параметр app.config в Maven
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
                // Передаем параметр в тесты
                bat "mvn test -Dapp.config=config/${params.ENVIRONMENT}.properties"
            }
        }

        stage('Package') {
            steps {
                bat 'mvn package -DskipTests'
            }
        }

        stage('Run with Secret') {
            steps {
                // Безопасная передача секрета через Jenkins Credentials
                withCredentials([string(credentialsId: 'shop-secret-token', variable: 'APP_SECRET_TOKEN')]) {
                    // Секрет доступен как переменная окружения APP_SECRET_TOKEN
                    // В логах он будет замаскирован звездочками
                    bat "mvn exec:java -Dapp.config=config/${params.ENVIRONMENT}.properties -Dexec.args=\"--secret=\${APP_SECRET_TOKEN}\""
                }
            }
        }
    }
}