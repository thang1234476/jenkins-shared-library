def call() {
    unstash 'frontend-source'

    container('nodejs') {
        dir(env.FRONTEND_DIR) {
            sh '''
                echo "===== INSTALL DEPENDENCIES ====="

                node --version
                node -e 'const [major,minor]=process.versions.node.split(".").map(Number); if(major!==22 || minor<12) process.exit(1)'
                npm --version

                npm ci \
                    --no-audit \
                    --no-fund \
                    --prefer-offline

                echo "Dependencies installed"
            '''
        }
    }
}
