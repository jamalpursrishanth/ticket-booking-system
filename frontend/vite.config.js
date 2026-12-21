import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

if (process.env.VERCEL === '1') {
  const address = new URL(process.env.VITE_API_URL || 'about:blank');
  if (address.protocol !== 'https:' || address.pathname !== '/' || address.search ||
      address.hash || address.username || address.password) {
    throw new Error('Set VITE_API_URL to the HTTPS backend origin without /api');
  }
}

// In dev, /api calls are proxied to Spring Boot, so the browser sees one origin.
export default defineConfig({
  plugins: [react()],
  server: { port: 5173, proxy: { '/api': 'http://localhost:8080' } },
});
