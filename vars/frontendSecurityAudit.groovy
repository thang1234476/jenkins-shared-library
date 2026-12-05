def call() {
    container('trivy') {
        sh '''
            echo "===== SECURITY AUDIT ====="

            test -s reports/trivy-sca.json

            grep -Eq '"Type"[[:space:]]*:[[:space:]]*"npm"' \
                reports/trivy-sca.json

            grep -Eq '"Packages"[[:space:]]*:[[:space:]]*\\[' \
                reports/trivy-sca.json

            grep -Eq '"Name"[[:space:]]*:' \
                reports/trivy-sca.json

            trivy convert \
                --format table \
                --severity HIGH,CRITICAL \
                --output reports/trivy-sca.txt \
                reports/trivy-sca.json

            cat reports/trivy-sca.txt
        '''

        script {
            def report = readFile(
                'reports/trivy-sca.json'
            )

            if (report.contains('"Severity": "HIGH"') ||
                report.contains('"Severity": "CRITICAL"')) {

                unstable(
                    'Frontend security vulnerabilities detected. Artifact is for internal testing only.'
                )

            } else {
                echo 'No HIGH or CRITICAL vulnerabilities detected'
            }
        }
    }
}
