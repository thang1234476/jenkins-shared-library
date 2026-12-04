// Stage 01: business logic; agent and lifecycle are in Jenkinsfile.
def call() {
    checkout scm

    sh '''
        git log -1 --oneline
        git rev-parse HEAD
    '''
    script {
        if (params.PUBLISH_TEST_IMAGE) {
            sh '''
                mkdir -p image-metadata
                git rev-parse HEAD > image-metadata/commit.txt
                test -f "$BACKEND_DIR/Dockerfile"
            '''
            stash name: 'backend-image-metadata',
                includes: 'image-metadata/commit.txt,repair-shop-backend/Dockerfile'
        }
    }
}
