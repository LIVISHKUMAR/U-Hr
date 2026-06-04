import path from 'path';
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      '@uhr/design-system': path.resolve(__dirname, '../design-system/dist/index.mjs'),
    },
  },
  optimizeDeps: {
    exclude: ['@uhr/design-system'],
  },
  server: {
    host: '0.0.0.0',
    port: 3040,
    strictPort: true,
    proxy: {
      // Auth routes go directly to the auth-service (port 8082)
      '/api/v1/auth': {
        target: 'http://auth-service:8082',
        changeOrigin: true,
      },
      '/api/v1/health': {
        target: 'http://auth-service:8082',
        changeOrigin: true,
      },
      // All other /api traffic is routed to the API gateway on port 8080
      '/api': {
        target: 'http://api-gateway:8080',
        changeOrigin: true,
      },
    },
  },
});
