def call() {
    container('nodejs') {
        dir(env.FRONTEND_DIR) {
            sh '''
                echo "===== BUILD FRONTEND ====="

                test -n "$VITE_API_URL"
                test -n "$VITE_WS_URL"
                npm run build

                test -d dist
                test -s dist/index.html

                du -sh dist

                echo "Frontend build completed"
            '''
        }
    }

    stash name: 'frontend-build',
          includes: 'repair-shop-frontend/dist/**,repair-shop-frontend/package.json,repair-shop-frontend/package-lock.json'
}
