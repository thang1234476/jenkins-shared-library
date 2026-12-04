// Stage 06: business logic; agent and lifecycle are in Jenkinsfile.
def call() {
    dir(env.BACKEND_DIR) {
        sh '''
            if [ -d target/surefire-reports ] &&
               find target/surefire-reports \
                 -name 'TEST-*.xml' |
                 grep -q .; then

                echo "Test reports found"

                find target/surefire-reports \
                  -name 'TEST-*.xml'
            else
                echo "WARNING: No unit test reports found"
                echo "Unit test coverage is not verified"
            fi
        '''
    }
}
