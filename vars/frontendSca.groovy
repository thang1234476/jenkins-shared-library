def call() {
    unstash 'frontend-build'

    container('trivy') {
        sh '''
            echo "===== TRIVY FRONTEND SCA ====="

            trivy --version

            mkdir -p reports
            mkdir -p sca-input

            cp "$FRONTEND_DIR/package.json" sca-input/
            cp "$FRONTEND_DIR/package-lock.json" sca-input/

            trivy fs \
                --scanners vuln \
                --pkg-types library \
                --include-dev-deps \
                --severity HIGH,CRITICAL \
                --list-all-pkgs \
                --exit-code 0 \
                --parallel 1 \
                --no-progress \
                --cache-dir /tmp/trivy-cache \
                --timeout 15m \
                --format json \
                --output reports/trivy-sca.json \
                sca-input

            test -s reports/trivy-sca.json

            echo "Trivy report generated"
        '''
    }
}
