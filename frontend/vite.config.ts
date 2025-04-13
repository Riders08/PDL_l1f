import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  server: {
    proxy: {
      '^/images': {
        target: 'http://localhost:8181',
        changeOrigin: true,
        secure: false,
      },
      '^/utilisateurs': {
        target: 'http://localhost:8181',
        changeOrigin: true,
        secure: false,
      },
      '^/login': {
        target: 'http://localhost:8181',
        changeOrigin: true,
        secure: false,
      },
      '^/status': {
        target: 'http://localhost:8181',
        changeOrigin: true,
        secure: false,
      }
    },
    watch: {
      usePolling: true
    }
  },
  build: {
    outDir: 'target/dist',
    assetsDir: 'static'
  },  
  plugins: [vue(), vueDevTools({launchEditor: 'code',})],
})
