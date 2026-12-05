def call() {
    dir(env.FRONTEND_DIR) {
        sh '''
            echo "===== VALIDATE FRONTEND ====="

            test -f package.json
            test -f package-lock.json
            test -d src

            ls -la

            echo "Frontend structure is valid"
        '''
    }
}
