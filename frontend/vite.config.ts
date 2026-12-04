import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    // Allow Tailscale MagicDNS names (e.g. machine.tailnet.ts.net) when run with --host.
    allowedHosts: ['.ts.net', 'core1'],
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
