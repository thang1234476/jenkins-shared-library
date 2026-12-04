// Stage 04: business logic; agent and lifecycle are in Jenkinsfile.
def call() {
    container('semgrep') {
        sh '''
            semgrep --version

            semgrep scan \
                --config=p/java \
                --config=p/owasp-top-ten \
                --metrics=off \
                --jobs=1 \
                --strict \
                --error \
                "$BACKEND_DIR"

            echo "SAST scanning passed"
        '''
    }

    stash name: 'backend-source',
          includes: 'repair-shop-backend/**'
}
