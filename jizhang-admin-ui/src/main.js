import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './style.css'
import App from './App.vue'
import router from './router'
import axios from 'axios'

// 集成部署：相对路径，打包后由 Spring Boot 提供页面与接口，请求同源
axios.defaults.baseURL = '/'

const app = createApp(App)
app.use(router)
app.use(ElementPlus)
app.mount('#app')
