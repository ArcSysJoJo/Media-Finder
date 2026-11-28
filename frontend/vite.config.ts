import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // During `npm run dev`, forward API calls to Spring Boot.
    proxy: {
      '/api': 'http://localhost:8081',
    },
  },
  build: {
    // `npm run build` drops the app where Spring Boot serves static files.
    outDir: '../src/main/resources/static',
    emptyOutDir: true,
  },
})
