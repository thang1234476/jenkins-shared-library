def call() {
    container('semgrep') {
        script {
            int scanStatus = sh(
                returnStatus: true,
                script: '''
                    echo "===== SEMGREP SAST ====="

                    semgrep --version

                    mkdir -p reports

                    semgrep scan \
                        --config=p/javascript \
                        --config=p/typescript \
                        --config=p/owasp-top-ten \
                        --metrics=off \
                        --jobs=1 \
                        --strict \
                        --error \
                        --verbose \
                        --json-output=reports/semgrep.json \
                        "$FRONTEND_DIR"
                '''
            )

            if (scanStatus == 0) {
                echo 'SAST scanning passed'

            } else if (scanStatus == 3) {
                unstable(
                    'WARNING: Semgrep parsing errors detected. SAST coverage is incomplete.'
                )

            } else {
                error(
                    "SAST failed with exit code ${scanStatus}"
                )
            }
        }
    }

    stash name: 'frontend-source',
          includes: 'repair-shop-frontend/**',
          excludes: 'repair-shop-frontend/node_modules/**,repair-shop-frontend/dist/**'
}
