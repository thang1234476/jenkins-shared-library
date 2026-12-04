// Stage 02: business logic; agent and lifecycle are in Jenkinsfile.
def call() {
    dir(env.BACKEND_DIR) {
        sh '''
            test -f pom.xml
            test -d src/main

            echo "Backend structure is valid"
        '''
    }
}
