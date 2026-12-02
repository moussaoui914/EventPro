pipeline {
    agent any

    tools {
        maven 'Maven-3.9'
        jdk 'JDK-17'
    }

    environment {
        SONAR_HOST_URL = 'http://host.docker.internal:9000'
        SONAR_AUTH_TOKEN = credentials('sonar-token')
        DOCKER_IMAGE_NAME = "eventpro-api"
        DOCKER_IMAGE_TAG = "${BUILD_NUMBER}"
    }

    stages {
        stage('1. Checkout') {
            steps {
                echo '📥 Récupération du code source...'
                checkout scm
            }
        }

        stage('2. Build & Tests Unitaires') {
            steps {
                echo '🔨 Compilation et exécution des tests...'
                sh 'mvn clean verify'
            }
            post {
                always {
                    echo '📊 Archivage des résultats de tests JUnit...'
                    junit 'target/surefire-reports/*.xml'

                    echo '📈 Archivage du rapport de couverture JaCoCo...'
                    jacoco execPattern: 'target/jacoco.exec', classPattern: 'target/classes', sourcePattern: 'src/main/java'
                }
            }
        }

        stage('3. Analyse SonarQube') {
            steps {
                echo '🔍 Analyse statique du code avec SonarQube...'
                withSonarQubeEnv('SonarQube') {
                    sh "mvn sonar:sonar -Dsonar.projectKey=eventpro-api -Dsonar.host.url=${SONAR_HOST_URL} -Dsonar.token=${SONAR_AUTH_TOKEN} -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml"
                }
            }
        }

        stage('4. Quality Gate') {
            steps {
                echo '⏳ Attente du résultat du Quality Gate SonarQube...'
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('5. Packaging (JAR)') {
            steps {
                echo '📦 Création de l\'artefact JAR exécutable...'
                sh 'mvn package -DskipTests'
            }
            post {
                success {
                    echo '✅ Archivage du JAR...'
                    archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
                }
            }
        }

        // =========================================================
        // L'étape Docker est désactivée pour l'instant
        // =========================================================
        /*
        stage('6. Docker Build & Push') {
            steps {
                echo '🐳 Construction de l\'image Docker...'
                script {
                    sh "docker build -t ${DOCKER_IMAGE_NAME}:${DOCKER_IMAGE_TAG} ."
                    sh "docker tag ${DOCKER_IMAGE_NAME}:${DOCKER_IMAGE_TAG} ${DOCKER_IMAGE_NAME}:latest"
                }
            }
        }
        */
    }

    post {
        success {
            echo '🎉 Pipeline terminé avec succès !'
        }
        failure {
            echo '❌ Le pipeline a échoué.'
        }
    }
}