import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import router from './router'
import { useModeStore } from './stores/mode'
import './style.css'
import './styles/theme.css'
import './styles/day.css'
import './styles/admin.css'

const app = createApp(App)
const pinia = createPinia()
app.use(pinia)

// 挂载前应用日间 / 夜间模式，避免闪屏
useModeStore(pinia).apply()

app.use(router)
app.mount('#app')
