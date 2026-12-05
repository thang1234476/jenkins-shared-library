def call() {
    container('gitleaks') {
        sh '''
            echo "===== GITLEAKS ====="

            gitleaks version

            gitleaks git . \
                --redact=100 \
                --no-banner \
                --exit-code 1

            echo "Secret scanning passed"
        '''
    }
}
