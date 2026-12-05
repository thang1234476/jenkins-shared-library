def call() {
    checkout scm
    sh '''
        set -eu
        git log -1 --oneline
        mkdir -p image-metadata
        git rev-parse HEAD > image-metadata/commit.txt
        test -f "$FRONTEND_DIR/Dockerfile.ci"
        test -f "$FRONTEND_DIR/nginx-ci.conf"
    '''
    stash name: 'frontend-image-metadata', includes: 'image-metadata/commit.txt,repair-shop-frontend/Dockerfile.ci,repair-shop-frontend/nginx-ci.conf'
}
