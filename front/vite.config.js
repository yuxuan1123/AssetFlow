import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import viteCompression from 'vite-plugin-compression';
import path from 'path';

export default defineConfig({
    plugins: [
        vue(),
        viteCompression({
            threshold: 10240,
            ext: '.gz'
        })
    ],
    resolve: {
        alias: {
            '@': path.resolve(__dirname, 'src')
        }
    },
    server: {
        host: '0.0.0.0',
        port: 8080,
        proxy: {
            '/zwz': {
                target: 'http://127.0.0.1:8081',
                changeOrigin: true,
                ws: true
            }
        }
    },
    build: {
        sourcemap: false,
        chunkSizeWarningLimit: 4000
    }
});
