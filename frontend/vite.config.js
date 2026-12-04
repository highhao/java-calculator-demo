import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';

export default defineConfig({
    plugins: [vue()],
    server: { proxy: { '/calculators': process.env.VITE_BACKEND_TARGET || 'http://localhost:8080' } }
});
