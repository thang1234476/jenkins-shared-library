// Stage 05: business logic; agent and lifecycle are in Jenkinsfile.
def call() {
    unstash 'backend-source'

    container('maven') {
        dir(env.BACKEND_DIR) {
            sh '''
                java -version
                mvn --version

                mvn -B -ntp clean package

                echo "Maven build completed"
            '''
        }
    }
}
