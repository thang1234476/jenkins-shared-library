def call() {
    unstash 'frontend-image-metadata'
    unstash 'frontend-verified-artifact'
    sh '''
        set -eu
        test "$HARBOR_REGISTRY" = harbor.harbor.svc.cluster.local
        test "$HARBOR_TEST_PROJECT" = repair-shop-dev
        (cd artifacts && sha256sum -c SHA256SUMS)
        mkdir -p image-context
        tar -xzf artifacts/frontend-dist.tar.gz -C image-context
        test -s image-context/dist/index.html
        cp "$FRONTEND_DIR/Dockerfile.ci" image-context/Dockerfile
        cp "$FRONTEND_DIR/nginx-ci.conf" image-context/nginx-ci.conf
        DATE=$(TZ=Asia/Ho_Chi_Minh date +%d%m%Y)
        HASH=$(cut -c1-7 image-metadata/commit.txt)
        REPOSITORY="$HARBOR_REGISTRY/$HARBOR_TEST_PROJECT/repairshop-frontend"
        printf '%s\\n' "$REPOSITORY" > image-metadata/repository.txt
        printf '%s:%s\\n' "$REPOSITORY" "${DATE}_${HASH}_v5.0.${BUILD_NUMBER}" > image-metadata/image.txt
    '''
    container(name: 'kaniko', shell: '/busybox/sh') {
        withCredentials([usernamePassword(credentialsId: 'harbor-dev-cred', usernameVariable: 'REG_USER', passwordVariable: 'REG_PASS')]) {
            sh '''#!/busybox/sh
set -eu
set +x
umask 077
mkdir -p /kaniko/.docker
trap 'rm -f /kaniko/.docker/config.json' EXIT
AUTH=$(printf '%s:%s' "$REG_USER" "$REG_PASS" | /busybox/base64 | /busybox/tr -d '\\n')
printf '{"auths":{"%s":{"auth":"%s"}}}' "$HARBOR_REGISTRY" "$AUTH" > /kaniko/.docker/config.json
unset AUTH REG_USER REG_PASS
umask 022
IMAGE=$(/busybox/cat image-metadata/image.txt)
/kaniko/executor \\
    --context="dir://$WORKSPACE/image-context" \\
    --dockerfile="$WORKSPACE/image-context/Dockerfile" \\
    --destination="$IMAGE" \\
    --insecure-registry="$HARBOR_REGISTRY" \\
    --digest-file="$WORKSPACE/image-metadata/digest.txt" \\
    --cache=false
/busybox/chmod 0644 image-metadata/digest.txt
'''
        }
    }
    sh '''
        set -eu
        DIGEST=$(cat image-metadata/digest.txt)
        printf '%s\\n' "$DIGEST" | grep -Eq '^sha256:[a-f0-9]{64}$'
        REPOSITORY=$(cat image-metadata/repository.txt)
        printf '%s@%s\\n' "$REPOSITORY" "$DIGEST" > image-metadata/image-digest.txt
    '''
    echo 'Internal frontend test image built and pushed (unsigned)'
}
