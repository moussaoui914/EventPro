pipeline {
    agent any

    tools {
        // Ces noms doivent correspondre à ce que vous configurerez dans Jenkins
        // (Manage Jenkins > Global Tool Configuration)
        maven 'Maven-3.9'
        jdk 'JDK-17'
    }

    environment {
        // --- Configuration SonarQube ---
        // Le nom 'SonarQube' doit correspondre à la config dans Jenkins (Manage Jenkins > Configure System)
        SONAR_HOST_URL = 'http://localhost:9000'

        // Le credential 'sonar-token' doit être créé dans Jenkins (Secret text)
        SONAR_AUTH_TOKEN = credentials('sonar-token')

        // --- Configuration Docker ---
        // Nom de l'image Docker à construire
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
                // 'clean verify' compile, exécute les tests, et génère les rapports JaCoCo
                sh 'mvn clean verify'
            }
            post {
                always {
                    // Archive les rapports JUnit pour Jenkins
                    echo '📊 Archivage des résultats de tests JUnit...'
                    junit 'target/surefire-reports/*.xml'

                    // Archive le rapport JaCoCo (si généré)
                    echo '📈 Archivage du rapport de couverture JaCoCo...'
                    jacoco execPattern: 'target/jacoco.exec', classPattern: 'target/classes', sourcePattern: 'src/main/java'
                }
            }
        }

        stage('3. Analyse SonarQube') {
            steps {
                echo '🔍 Analyse statique du code avec SonarQube...'
                withSonarQubeEnv('SonarQube') {
                    // On lance l'analyse en pointant vers le rapport JaCoCo généré à l'étape 2
                    sh "mvn sonar:sonar -Dsonar.projectKey=eventpro-api -Dsonar.host.url=${SONAR_HOST_URL} -Dsonar.token=${SONAR_AUTH_TOKEN} -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml"
                }
            }
        }

        stage('4. Quality Gate') {
            steps {
                echo '⏳ Attente du résultat du Quality Gate SonarQube...'
                // Bloque le pipeline si le Quality Gate échoue
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('5. Packaging (JAR)') {
            steps {
                echo '📦 Création de l\'artefact JAR exécutable...'
                // On package sans relancer les tests (déjà faits)
                sh 'mvn package -DskipTests'
            }
            post {
                success {
                    echo '✅ Archivage du JAR...'
                    archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
                }
            }
        }

        //stage('6. Docker Build & Push') {
            //steps {
                //echo '🐳 Construction de l\'image Docker...'
                // Assurez-vous d'avoir un Dockerfile à la racine du projet !
                //script {
                    // Construction de l'image
                    //sh "docker build -t ${DOCKER_IMAGE_NAME}:${DOCKER_IMAGE_TAG} ."
                    // Optionnel : taguer en 'latest'
                    //sh "docker tag ${DOCKER_IMAGE_NAME}:${DOCKER_IMAGE_TAG} ${DOCKER_IMAGE_NAME}:latest"

                    // Si vous avez un registry (Docker Hub, Nexus...), décommentez et configurez :
                    // withDockerRegistry(credentialsId: 'docker-hub-credentials', url: 'https://index.docker.io/v1/') {
                    //     sh "docker push ${DOCKER_IMAGE_NAME}:${DOCKER_IMAGE_TAG}"
                    //     sh "docker push ${DOCKER_IMAGE_NAME}:latest"
                    // }
          //      }
        //    }
      //  }
    //}

    post {
        success {
            echo '🎉 Pipeline terminé avec succès !'
            // Envoi d'email (optionnel, nécessite config SMTP dans Jenkins)
            // emailext (
            //     subject: "✅ SUCCESS: Pipeline EventPro #${env.BUILD_NUMBER}",
            //     body: "Le pipeline a réussi.\nLien: ${env.BUILD_URL}",
            //     to: 'votre-email@example.com'
            // )
        }
        failure {
            echo '❌ Le pipeline a échoué.'
            // emailext (
            //     subject: "❌ FAILED: Pipeline EventPro #${env.BUILD_NUMBER}",
            //     body: "Le pipeline a échoué. Vérifiez la console: ${env.BUILD_URL}console",
            //     to: 'votre-email@example.com'
            // )
        }
    }
}