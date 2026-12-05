// Stage 11: business logic; agent and lifecycle are in Jenkinsfile.
def call() {
    unstash 'backend-jar'
    unstash 'backend-image-metadata'
    unstash 'backend-checksum'

    sh '''
        set -eu
        # Require a separately approved internal testing project.
        test "$HARBOR_REGISTRY" != CHANGE-ME.invalid
        printf '%s\\n' "$HARBOR_REGISTRY" | grep -Eq '^[a-zA-Z0-9.-]+(:[0-9]+)?$'
        printf '%s\\n' "$HARBOR_TEST_PROJECT" | grep -Eq '^[a-z0-9][a-z0-9_-]*$'
        test "$HARBOR_TEST_PROJECT" != repair_shop_management
        (cd "$BACKEND_DIR/target" && sha256sum -c SHA256SUMS)
        mkdir -p image-context image-metadata
        set -- "$BACKEND_DIR"/target/*.jar
        test "$#" -eq 1
        test -s "$1"
        cp "$1" image-context/app.jar
        cp "$BACKEND_DIR/Dockerfile" image-context/Dockerfile
        DATE=$(TZ=Asia/Ho_Chi_Minh date +%d%m%Y)
        HASH=$(cut -c1-7 image-metadata/commit.txt)
        TAG="${DATE}_${HASH}_v5.0.${BUILD_NUMBER}"
        REPOSITORY="$HARBOR_REGISTRY/$HARBOR_TEST_PROJECT/repairshop-backend"
        printf '%s\\n' "$REPOSITORY" > image-metadata/repository.txt
        printf '%s:%s\\n' "$REPOSITORY" "$TAG" > image-metadata/image.txt
    '''

    container(name: 'kaniko', shell: '/busybox/sh') {
        withCredentials([
            usernamePassword(credentialsId: 'harbor-dev-cred',
                usernameVariable: 'REG_USER', passwordVariable: 'REG_PASS')
        ]) {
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
    --digest-file="$WORKSPACE/image-metadata/digest.txt" \\
    --insecure-registry="$HARBOR_REGISTRY" \\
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

    echo 'Internal test image built and pushed (unsigned)'
}

def archiveReport() {
    archiveArtifacts(
        artifacts: 'image-metadata/commit.txt,image-metadata/image.txt,image-metadata/repository.txt,image-metadata/digest.txt,image-metadata/image-digest.txt',
        fingerprint: true,
        allowEmptyArchive: true
    )
}
