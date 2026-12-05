def call() {
    sh '''
        echo "===== PUBLISH FRONTEND ARTIFACT ====="

        test -s "$FRONTEND_DIR/dist/index.html"

        mkdir -p artifacts

        tar -czf artifacts/frontend-dist.tar.gz \
            -C "$FRONTEND_DIR" dist

        cd artifacts

        sha256sum frontend-dist.tar.gz > SHA256SUMS

        sha256sum -c SHA256SUMS

        ls -lh

        cat SHA256SUMS
    '''

    archiveArtifacts(
        artifacts: 'artifacts/frontend-dist.tar.gz,artifacts/SHA256SUMS',
        fingerprint: true,
        allowEmptyArchive: false
    )

    stash name: 'frontend-verified-artifact', includes: 'artifacts/frontend-dist.tar.gz,artifacts/SHA256SUMS'
    echo 'Frontend artifact published successfully'
}
