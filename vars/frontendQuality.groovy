def call() {
    container('nodejs') {
        dir(env.FRONTEND_DIR) {

            sh '''
                echo "===== VALIDATE OXLINT ====="

                test -x node_modules/.bin/oxlint
                test -d src
                test -f vite.config.js
                test -f .oxlintrc.json

                ./node_modules/.bin/oxlint --version
            '''

            script {
                int lintStatus = sh(
                    returnStatus: true,
                    script: '''
                        echo "===== FRONTEND CODE QUALITY ====="

                        ./node_modules/.bin/oxlint \
                            --config .oxlintrc.json \
                            src vite.config.js
                    '''
                )

                if (lintStatus != 0) {
                    unstable(
                        'Frontend code quality check did not pass. Review Console Output.'
                    )

                } else {
                    echo 'Code quality check passed'
                }
            }
        }
    }
}
