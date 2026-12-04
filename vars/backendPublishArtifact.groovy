// Stage 10: business logic; agent and lifecycle are in Jenkinsfile.
def call() {
    sh '''
        echo "===== PUBLISH BACKEND ARTIFACT ====="

        cd "$BACKEND_DIR"/target

        sha256sum *.jar > SHA256SUMS

        sha256sum -c SHA256SUMS

        ls -lh *.jar

        cat SHA256SUMS
    '''

    archiveArtifacts(
        artifacts: 'repair-shop-backend/target/*.jar,repair-shop-backend/target/SHA256SUMS',
        fingerprint: true,
        allowEmptyArchive: false
    )

    stash name: 'backend-checksum',
          includes: 'repair-shop-backend/target/SHA256SUMS'

    echo 'Backend artifact published successfully'
}
