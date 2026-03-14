import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { viteSingleFile } from 'vite-plugin-singlefile'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue(), viteSingleFile()],
  // 打包后用相对路径引用资源，避免通过隧道访问时 /assets/ 被误拦
  base: './',
  server: {
    port: 5173,
    // 允许通过隧道域名访问开发服（如 xxx.cpolar.top），否则会提示 Blocked request
    allowedHosts: true,
    // 开发时把 /api、/admin 代理到 Spring Boot，避免请求打到 Vite 返回 index.html
    proxy: {
      '/api': { target: 'http://localhost:8080', changeOrigin: true },
      '/admin': { target: 'http://localhost:8080', changeOrigin: true },
    },
  },
})
