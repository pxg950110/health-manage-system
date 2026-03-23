import { createApp } from 'vue'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import i18n from './locales'
import { useThemeStore } from './stores/theme'
import { initSpecializedComponentsFromRemote } from './components/specialized'

// Import theme styles
import './styles/theme.css'

const pinia = createPinia()
pinia.use(piniaPluginPersistedstate)

const app = createApp(App)

// Register Element Plus icons
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(pinia)
app.use(router)
app.use(ElementPlus)
app.use(i18n)

// Initialize specialized components from remote API (with fallback to local)
initSpecializedComponentsFromRemote()
  .then(() => {
    console.log('[App] 专病组件初始化完成')
  })
  .catch((error) => {
    console.error('[App] 专病组件初始化失败:', error)
  })

// Initialize theme
app.mount('#app')

// After mounting, initialize theme store
const themeStore = useThemeStore()
themeStore.init()
