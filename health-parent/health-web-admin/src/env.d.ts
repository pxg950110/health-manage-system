/// <reference types="vite/client" />

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}

interface ImportMetaEnv {
  readonly VITE_APP_TITLE: string
  readonly VITE_APP_BASE_API: string
  readonly VITE_APP_WS_URL: string
  readonly VITE_APP_MODE: string
  readonly VITE_APP_UPLOAD_URL: string
  readonly VITE_APP_PAGE_SIZE: string
  readonly VITE_APP_PAGE_SIZES: string
  readonly VITE_APP_TOKEN_KEY: string
  readonly VITE_APP_WS_RECONNECT_INTERVAL: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
