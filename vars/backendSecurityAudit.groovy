// Stage 09: business logic; agent and lifecycle are in Jenkinsfile.
def call() {
    container('trivy') {
        sh '''
            echo "===== SECURITY AUDIT ====="

            test -s reports/trivy-sca.json

            if ! grep -Eq '"Type"[[:space:]]*:[[:space:]]*"jar"' \
                reports/trivy-sca.json; then

                echo "ERROR: No Java archive scan result"
                exit 1
            fi

            trivy convert \
                --format table \
                --severity HIGH,CRITICAL \
                --output reports/trivy-sca.txt \
                reports/trivy-sca.json

            cat reports/trivy-sca.txt
        '''
    }

    script {
        def report = readFile('reports/trivy-sca.json')

        if (report.contains('"Severity": "HIGH"') ||
            report.contains('"Severity": "CRITICAL"')) {

            unstable(
                'Security audit detected HIGH or CRITICAL vulnerabilities. Artifact is for internal testing only.'
            )

        } else {
            echo 'No HIGH or CRITICAL vulnerabilities detected'
        }
    }
}

def archiveReport() {
    archiveArtifacts(
        artifacts: 'reports/trivy-sca.txt',
        allowEmptyArchive: true
    )
}
