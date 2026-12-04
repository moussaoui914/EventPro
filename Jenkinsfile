pipeline {
    agent any

    tools {
        maven 'Maven-3.9'
        jdk 'JDK-17'
    }

    environment {
        DOCKER_IMAGE_NAME = "eventpro-api"
        DOCKER_IMAGE_TAG = "${BUILD_NUMBER}"
    }

    stages {
        stage('1. Checkout') {
            steps {
                echo 'Recuperation du code source...'
                checkout scm
            }
        }

        stage('2. Build & Tests Unitaires') {
            steps {
                echo 'Compilation et execution des tests...'
                sh 'mvn clean verify'
            }
            post {
                always {
                    echo 'Archivage des resultats de tests JUnit...'
                    junit 'target/surefire-reports/*.xml'

                    echo 'Archivage du rapport de couverture JaCoCo...'
                    jacoco execPattern: 'target/jacoco.exec', classPattern: 'target/classes', sourcePattern: 'src/main/java'
                }
            }
        }


        stage('3. Analyse SonarQube') {
            steps {
                echo 'Analyse statique du code avec SonarQube...'
                // On englobe la commande dans withSonarQubeEnv pour capturer le taskId
                withSonarQubeEnv('SonarQube') {
                    withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
                        // Guillemets SIMPLES pour que le shell interprete $SONAR_TOKEN
                        sh 'mvn sonar:sonar -Dsonar.projectKey=eventpro-api -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml -Dsonar.token=$SONAR_TOKEN -Dsonar.host.url=http://host.docker.internal:9000'
                    }
                }
            }
        }

        stage('4. Quality Gate') {
            steps {
                echo 'Attente du resultat du Quality Gate SonarQube...'
                // withSonarQubeEnv permet d'attendre le resultat lie a l'analyse precedente
                withSonarQubeEnv('SonarQube') {
                    timeout(time: 5, unit: 'MINUTES') {
                        waitForQualityGate abortPipeline: true
                    }
                }
            }
        }

        stage('5. Packaging (JAR)') {
            steps {
                echo 'Creation de l artefact JAR executable...'
                sh 'mvn package -DskipTests'
            }
            post {
                success {
                    echo 'Archivage du JAR...'
                    archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
                }
            }
        }

        // =========================================================
        // Etape Docker desactivee temporairement
        // =========================================================
        /*
        stage('6. Docker Build & Push') {
            steps {
                echo 'Construction de l image Docker...'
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
            echo 'Pipeline termine avec succes !'
        }
        failure {
            echo 'Le pipeline a echoue.'
        }
    }
}