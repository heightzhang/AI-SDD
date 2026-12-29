import vue from '@vitejs/plugin-vue'
import { defineConfig, loadEnv } from 'vite'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  const port = Number(env.FRONTEND_PORT ?? '5173')
  if (!Number.isInteger(port) || port < 1 || port > 65535) {
    throw new Error('FRONTEND_PORT must be an integer between 1 and 65535.')
  }
  const target = new URL(env.API_PROXY_TARGET ?? 'http://127.0.0.1:8080')
  if (target.protocol !== 'http:' && target.protocol !== 'https:') {
    throw new Error('API_PROXY_TARGET must use HTTP or HTTPS.')
  }
  const proxy = { '/api': { target: target.toString(), changeOrigin: true } }

  return {
    plugins: [vue()],
    server: { host: '127.0.0.1', port, strictPort: true, proxy },
    preview: { host: '127.0.0.1', strictPort: true, proxy },
  }
})
