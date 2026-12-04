// Stage 07: business logic; agent and lifecycle are in Jenkinsfile.
def call() {
    container('maven') {
        dir(env.BACKEND_DIR) {
            sh '''
                set -- target/*.jar

                test "$#" -eq 1
                test -s "$1"

                ls -lh "$1"

                jar tf "$1" > /tmp/jar-content.txt

                grep -q '^BOOT-INF/lib/.*[.]jar$' \
                    /tmp/jar-content.txt

                echo "Spring Boot JAR verified"
            '''
        }
    }

    stash name: 'backend-jar',
          includes: 'repair-shop-backend/target/*.jar'
}
