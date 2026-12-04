// Stage 08: business logic; agent and lifecycle are in Jenkinsfile.
def call() {
    unstash 'backend-jar'

    container('trivy') {
        sh '''
            echo "===== TRIVY SCA ====="

            trivy --version

            mkdir -p reports

            ls -lh "$BACKEND_DIR"/target/*.jar

            trivy rootfs \
                --scanners vuln \
                --pkg-types library \
                --severity HIGH,CRITICAL \
                --list-all-pkgs \
                --exit-code 0 \
                --parallel 1 \
                --no-progress \
                --cache-dir /tmp/trivy-cache \
                --timeout 15m \
                --format json \
                --output reports/trivy-sca.json \
                "$BACKEND_DIR/target"

            test -s reports/trivy-sca.json

            echo "Trivy report generated"
        '''
    }
}

def archiveReport() {
    archiveArtifacts(
        artifacts: 'reports/trivy-sca.json',
        allowEmptyArchive: true
    )
}
