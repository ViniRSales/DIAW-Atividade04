import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    // Encaminha as chamadas /api para o backend Spring Boot em
    // desenvolvimento, evitando CORS e permitindo usar caminhos relativos
    // (VITE_API_URL vazia) no frontend.
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});
