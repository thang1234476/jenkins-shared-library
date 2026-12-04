// Stage 03: business logic; agent and lifecycle are in Jenkinsfile.
def call() {
    container('gitleaks') {
        sh '''
            gitleaks version

            gitleaks git . \
                --redact=100 \
                --no-banner \
                --exit-code 1

            echo "Secret scanning passed"
        '''
    }
}
