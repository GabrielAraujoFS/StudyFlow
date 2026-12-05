import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// O proxy envia /api para o Spring Boot (porta 8080): mesma origem, sem problemas de CORS/cookies.
export default defineConfig({
  plugins: [react()],
  server: { port: 5173, proxy: { '/api': 'http://localhost:8080' } },
});
